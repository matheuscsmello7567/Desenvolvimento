param(
    [string]$Alvo = "",
    [string]$SourceDir = "JavaUN1",
    [switch]$All,
    [switch]$Revisar
)

$ErrorActionPreference = "Stop"
if ($PSVersionTable.PSVersion.Major -ge 6) {
    [Console]::OutputEncoding = [System.Text.Encoding]::UTF8
    [Console]::InputEncoding = [System.Text.Encoding]::UTF8
}

$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$CasosPath = Join-Path $RepoRoot "tests\casos.json"
$Data = Get-Content -Path $CasosPath -Raw -Encoding UTF8 | ConvertFrom-Json

$ByClass = @{}
foreach ($c in $Data.cases) {
    $ByClass[$c.java_class] = $c
}

$ResolvedSrc = if ([System.IO.Path]::IsPathRooted($SourceDir)) {
    $SourceDir
} else {
    Join-Path $RepoRoot $SourceDir
}

$Files = @{}
if (Test-Path $ResolvedSrc) {
    Get-ChildItem -Path $ResolvedSrc -Recurse -Filter "Ex*.java" -File | Sort-Object FullName | ForEach-Object {
        if ($_.BaseName -cmatch "^Ex\d{3}$") {
            $Files[$_.BaseName] = $_.FullName
        }
    }
}

function Normalize-Target([string]$Raw) {
    $digits = [regex]::Replace($Raw.Trim(), "\D", "")
    if (-not $digits) { return $Raw.Trim() }
    return ("Ex{0:D3}" -f [int]$digits)
}

function Normalize-Output([string]$Text) {
    if ($null -eq $Text) { return "" }
    $norm = ($Text -replace "`r`n", "`n" -replace "`r", "`n") -split "`n" | ForEach-Object { $_.TrimEnd() }
    return (($norm -join "`n").Trim())
}

function Strip-Comments([string]$Code) {
    $noBlock = [regex]::Replace($Code, "/\*[\s\S]*?\*/", " ")
    return [regex]::Replace($noBlock, "(?<!:)//[^\r\n]*", " ")
}

$Targets = @()
if ($All) {
    if ($Files.Count -eq 0) {
        Write-Host "Nenhum exercicio ExNNN.java encontrado em '$SourceDir' ainda (0 falhas)." -ForegroundColor Yellow
        exit 0
    }
    foreach ($k in ($Files.Keys | Sort-Object)) {
        if ($ByClass.ContainsKey($k)) {
            $Targets += ,@($ByClass[$k], $Files[$k])
        }
    }
} elseif ($Alvo) {
    $cls = Normalize-Target $Alvo
    if (-not $ByClass.ContainsKey($cls)) {
        Write-Host "Exercicio '$Alvo' nao encontrado em tests/casos.json." -ForegroundColor Red
        exit 1
    }
    if (-not $Files.ContainsKey($cls)) {
        Write-Host "Arquivo '$cls.java' ainda nao foi criado em '$SourceDir'." -ForegroundColor Red
        exit 1
    }
    $Targets += ,@($ByClass[$cls], $Files[$cls])
} else {
    Write-Host "Uso: .\scripts\verificar.ps1 Ex001 [-Revisar] [-SourceDir JavaUN1]  ou  .\scripts\verificar.ps1 -All"
    exit 1
}

$Passed = 0
$TotalNotes = 0
$Pulos = 0

foreach ($pair in $Targets) {
    $case = $pair[0]
    $javaPath = $pair[1]
    $cls = $case.java_class

    Write-Host "`n=== $($case.id) ($cls) | $($case.title) ===" -ForegroundColor Cyan
    Write-Host "Arquivo: $javaPath"

    $source = Get-Content -Path $javaPath -Raw -Encoding UTF8
    $clean = Strip-Comments $source

    $tmpRoot = Join-Path ([System.IO.Path]::GetTempPath()) ("judge_${cls}_" + [System.Guid]::NewGuid().ToString("N").Substring(0, 8))
    $outDir = Join-Path $tmpRoot "out"
    $runDir = Join-Path $tmpRoot "run"
    New-Item -ItemType Directory -Force -Path $outDir, $runDir | Out-Null

    $passedFunc = $false
    $warningsText = ""

    try {
        $psiComp = New-Object System.Diagnostics.ProcessStartInfo
        $psiComp.FileName = "javac"
        $psiComp.Arguments = "-encoding UTF-8 -Xlint:all -d `"$outDir`" `"$javaPath`""
        $psiComp.RedirectStandardOutput = $true
        $psiComp.RedirectStandardError = $true
        $psiComp.UseShellExecute = $false
        $psiComp.StandardOutputEncoding = [System.Text.Encoding]::UTF8
        $psiComp.StandardErrorEncoding = [System.Text.Encoding]::UTF8
        $pComp = [System.Diagnostics.Process]::Start($psiComp)
        $compOut = $pComp.StandardOutput.ReadToEnd()
        $compErr = $pComp.StandardError.ReadToEnd()
        $pComp.WaitForExit()

        $warningsText = ($compOut + "`n" + $compErr).Trim()
        if ($pComp.ExitCode -ne 0) {
            Write-Host "[ERRO DE COMPILACAO]" -ForegroundColor Red
            if ($warningsText) { Write-Host $warningsText -ForegroundColor Red }
        } else {
            if ($warningsText) {
                Write-Host "[AVISOS javac -Xlint:all]" -ForegroundColor Yellow
                Write-Host $warningsText -ForegroundColor Yellow
            }

            $psiRun = New-Object System.Diagnostics.ProcessStartInfo
            $psiRun.FileName = "java"
            $psiRun.Arguments = "-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp `"$outDir`" $cls"
            $psiRun.WorkingDirectory = $runDir
            $psiRun.RedirectStandardInput = $true
            $psiRun.RedirectStandardOutput = $true
            $psiRun.RedirectStandardError = $true
            $psiRun.UseShellExecute = $false
            $psiRun.StandardOutputEncoding = [System.Text.Encoding]::UTF8
            $psiRun.StandardErrorEncoding = [System.Text.Encoding]::UTF8

            $pRun = [System.Diagnostics.Process]::Start($psiRun)
            if ($case.uses_stdin) {
                $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
                $sw = New-Object System.IO.StreamWriter($pRun.StandardInput.BaseStream, $utf8NoBom)
                $sw.Write($case.sample_in)
                $sw.Flush()
                $sw.Close()
            } else {
                $pRun.StandardInput.Close()
            }

            $outTask = $pRun.StandardOutput.ReadToEndAsync()
            $errTask = $pRun.StandardError.ReadToEndAsync()
            if (-not $pRun.WaitForExit(15000)) {
                try { $pRun.Kill() } catch {}
                Write-Host "[TIMEOUT] Execucao excedeu 15s." -ForegroundColor Red
            } else {
                $runOut = $outTask.Result
                $runErr = $errTask.Result.Trim()
                if ($pRun.ExitCode -ne 0 -or $runErr) {
                    Write-Host "[ERRO EM EXECUCAO] codigo=$($pRun.ExitCode)" -ForegroundColor Red
                    if ($runErr) { Write-Host $runErr -ForegroundColor Red }
                } else {
                    $actual = Normalize-Output $runOut
                    $expected = Normalize-Output $case.sample_out
                    if ($actual -ceq $expected) {
                        Write-Host "[PASS] Saida funcional exatamente igual ao esperado." -ForegroundColor Green
                        $passedFunc = $true
                    } else {
                        Write-Host "[DIVERGENCIA DE SAIDA]" -ForegroundColor Red
                        Write-Host "--- Esperado ---" -ForegroundColor Yellow
                        Write-Host $expected
                        Write-Host "--- Obtido ---" -ForegroundColor Yellow
                        Write-Host $actual
                    }
                }
            }
        }
    } finally {
        if (Test-Path $tmpRoot) {
            Remove-Item -Recurse -Force $tmpRoot -ErrorAction SilentlyContinue
        }
    }

    Write-Host "`n-- Revisao de Qualidade --" -ForegroundColor Cyan
    if ($clean -cmatch "\bnew\s+Scanner\s*\(") {
        $closed = $clean -cmatch "\.close\s*\(\s*\)"
        $tryRes = $clean -cmatch "try\s*\([^)]*\bScanner\b"
        if (-not $closed -and -not $tryRes) {
            Write-Host "  [MELHORAR] Scanner possivelmente aberto sem close() -> Feche com sc.close() ou try-with-resources." -ForegroundColor Yellow
            $TotalNotes++
        }
    }
    if ($clean -cmatch '("[^"]*"\s*[!=]=\s*\w+|\w+\s*[!=]=\s*"[^"]*")') {
        Write-Host "  [MELHORAR] Comparacao de String usando == ou != -> Use .equals(...) para comparar conteudo textual." -ForegroundColor Yellow
        $TotalNotes++
    }
    if ($clean -cmatch "catch\s*\([^)]+\)\s*\{\s*\}") {
        Write-Host "  [MELHORAR] Bloco catch vazio detectado -> Evite engolir excecoes silenciosamente." -ForegroundColor Yellow
        $TotalNotes++
    }
    $longLines = ($source -split "`r?`n" | Where-Object { $_.Length -gt 100 }).Count
    if ($longLines -gt 0) {
        Write-Host "  [ESTILO] $longLines linha(s) com mais de 100 caracteres -> Quebre linhas longas para legibilidade." -ForegroundColor Yellow
        $TotalNotes++
    }
    if ($warningsText) {
        Write-Host "  [MELHORAR] Avisos de javac -Xlint:all presentes -> Corrija os warnings apontados." -ForegroundColor Yellow
        $TotalNotes++
    }

    foreach ($chk in $case.checks) {
        $matched = $clean -cmatch $chk.pattern
        $ok = if ($chk.kind -eq "require") { $matched } else { -not $matched }
        if ($ok) {
            Write-Host "  [OK] $($chk.label)" -ForegroundColor Green
        } else {
            Write-Host "  [FALTA / MELHORAR] $($chk.label) -> $($chk.hint)" -ForegroundColor Yellow
            $TotalNotes++
        }
    }

    if ($passedFunc -or $Revisar) {
        Write-Host "`n-- Pulo do Gato --" -ForegroundColor Cyan
        if ($clean -cmatch $case.pulo_do_gato.detect_pattern) {
            Write-Host "  [PEGOU O PULO DO GATO!] $($case.pulo_do_gato.title)" -ForegroundColor Green
            Write-Host "    -> $($case.pulo_do_gato.explanation)"
            $Pulos++
        } else {
            Write-Host "  [PULO DO GATO A EXPLORAR] $($case.pulo_do_gato.title)" -ForegroundColor Yellow
            Write-Host "    -> $($case.pulo_do_gato.explanation)"
        }
    } else {
        Write-Host "`n-- Pulo do Gato bloqueado ate passar nos testes (use -Revisar para ver antes) --" -ForegroundColor DarkGray
    }

    if ($passedFunc) { $Passed++ }
}

Write-Host "`nResumo: $Passed/$($Targets.Count) PASS funcional | Pulos do gato aplicados: $Pulos/$($Targets.Count) | Apontamentos de melhoria: $TotalNotes"
if ($Passed -eq $Targets.Count) { exit 0 } else { exit 1 }
