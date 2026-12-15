"""Juiz local e de CI para exercicios Java 21 (compilacao, E/S, qualidade e pulo do gato)."""

from __future__ import annotations

import argparse
import json
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile

COMMENT_BLOCK_RE = re.compile(r"/\*[\s\S]*?\*/")
COMMENT_LINE_RE = re.compile(r"(?<!:)//[^\r\n]*")
STR_EQ_RE = re.compile(r'("[^"]*"\s*[!=]=\s*\w+|\w+\s*[!=]=\s*"[^"]*")')
EMPTY_CATCH_RE = re.compile(r"catch\s*\([^)]+\)\s*\{\s*\}")


def normalize_target(raw: str) -> str:
    """Normaliza '1', 'EX-001' ou 'Ex001' para 'Ex001'."""
    digits = re.sub(r"\D", "", raw.strip())
    if not digits:
        return raw.strip()
    return f"Ex{int(digits):03d}"


def normalize_output(text: str) -> str:
    lines = [
        ln.rstrip() for ln in text.replace("\r\n", "\n").replace("\r", "\n").split("\n")
    ]
    return "\n".join(lines).strip()


def strip_comments(source: str) -> str:
    without_block = COMMENT_BLOCK_RE.sub(" ", source)
    return COMMENT_LINE_RE.sub(" ", without_block)


def discover_java_files(source_dir: pathlib.Path) -> dict[str, pathlib.Path]:
    found: dict[str, pathlib.Path] = {}
    if not source_dir.exists():
        return found
    for path in sorted(source_dir.rglob("Ex*.java")):
        if re.fullmatch(r"Ex\d{3}\.java", path.name):
            found[path.stem] = path
    return found


def general_quality_notes(source: str, clean: str, warnings: str) -> list[str]:
    notes: list[str] = []
    if re.search(r"\bnew\s+Scanner\s*\(", clean):
        closed = re.search(r"\.close\s*\(\s*\)", clean)
        try_res = re.search(r"try\s*\([^)]*\bScanner\b", clean)
        if not closed and not try_res:
            notes.append(
                "[MELHORAR] Scanner possivelmente aberto sem close() "
                "-> Feche com sc.close() ou try-with-resources."
            )
    if STR_EQ_RE.search(clean):
        notes.append(
            "[MELHORAR] Comparacao de String usando == ou != "
            "-> Use .equals(...) para comparar conteudo textual."
        )
    if EMPTY_CATCH_RE.search(clean):
        notes.append(
            "[MELHORAR] Bloco catch vazio detectado "
            "-> Evite engolir excecoes silenciosamente."
        )
    long_lines = sum(1 for ln in source.splitlines() if len(ln) > 100)
    if long_lines > 0:
        notes.append(
            f"[ESTILO] {long_lines} linha(s) com mais de 100 caracteres "
            "-> Quebre linhas longas para legibilidade."
        )
    if warnings.strip():
        notes.append(
            "[MELHORAR] Avisos de javac -Xlint:all presentes "
            "-> Corrija os warnings apontados na compilacao."
        )
    return notes


def evaluate_exercise(
    case: dict,
    java_path: pathlib.Path,
    show_review_on_fail: bool,
) -> tuple[bool, int, int]:
    """Retorna (passou_funcional, qtd_melhorias, pegou_pulo)."""
    cls = case["java_class"]
    ex_id = case["id"]
    print(f"\n=== {ex_id} ({cls}) | {case['title']} ===")
    print(f"Arquivo: {java_path}")

    source = java_path.read_text(encoding="utf-8")
    clean = strip_comments(source)

    tmp_root = pathlib.Path(tempfile.mkdtemp(prefix=f"judge_{cls}_"))
    out_dir = tmp_root / "out"
    run_dir = tmp_root / "run"
    out_dir.mkdir()
    run_dir.mkdir()

    passed_func = False
    warnings_text = ""
    try:
        comp = subprocess.run(
            [
                "javac",
                "-encoding",
                "UTF-8",
                "-Xlint:all",
                "-d",
                str(out_dir),
                str(java_path),
            ],
            check=False,
            capture_output=True,
            text=True,
            encoding="utf-8",
            timeout=30,
        )
        warnings_text = (comp.stdout + "\n" + comp.stderr).strip()
        if comp.returncode != 0:
            print("[ERRO DE COMPILACAO]")
            if warnings_text:
                print(warnings_text)
        else:
            if warnings_text:
                print("[AVISOS javac -Xlint:all]")
                print(warnings_text)
            stdin_data = case["sample_in"] if case["uses_stdin"] else None
            try:
                proc = subprocess.run(
                    [
                        "java",
                        "-Dfile.encoding=UTF-8",
                        "-Dstdout.encoding=UTF-8",
                        "-Dstderr.encoding=UTF-8",
                        "-cp",
                        str(out_dir),
                        cls,
                    ],
                    check=False,
                    input=stdin_data,
                    capture_output=True,
                    text=True,
                    encoding="utf-8",
                    cwd=str(run_dir),
                    timeout=15,
                )
            except subprocess.TimeoutExpired:
                print("[TIMEOUT] Execucao excedeu 15s (verifique lacos infinitos).")
                proc = None

            if proc is not None:
                if proc.returncode != 0 or proc.stderr.strip():
                    print(f"[ERRO EM EXECUCAO] codigo={proc.returncode}")
                    if proc.stderr.strip():
                        print(proc.stderr.strip())
                else:
                    actual = normalize_output(proc.stdout)
                    expected = normalize_output(case["sample_out"])
                    if actual == expected:
                        print("[PASS] Saida funcional exatamente igual ao esperado.")
                        passed_func = True
                    else:
                        print("[DIVERGENCIA DE SAIDA]")
                        print("--- Esperado ---")
                        print(expected)
                        print("--- Obtido ---")
                        print(actual)
    finally:
        shutil.rmtree(tmp_root, ignore_errors=True)

    # Revisao de qualidade
    print("\n-- Revisao de Qualidade --")
    improve_count = 0
    for note in general_quality_notes(source, clean, warnings_text):
        print(f"  {note}")
        improve_count += 1

    for chk in case.get("checks", []):
        matched = re.search(chk["pattern"], clean) is not None
        ok = matched if chk["kind"] == "require" else not matched
        if ok:
            print(f"  [OK] {chk['label']}")
        else:
            print(f"  [FALTA / MELHORAR] {chk['label']} -> {chk['hint']}")
            improve_count += 1

    pulo = case["pulo_do_gato"]
    pegou_pulo = 0
    if passed_func or show_review_on_fail:
        print("\n-- Pulo do Gato --")
        if re.search(pulo["detect_pattern"], clean):
            print(f"  [PEGOU O PULO DO GATO!] {pulo['title']}")
            print(f"    -> {pulo['explanation']}")
            pegou_pulo = 1
        else:
            print(f"  [PULO DO GATO A EXPLORAR] {pulo['title']}")
            print(f"    -> {pulo['explanation']}")
    else:
        print(
            "\n-- Pulo do Gato bloqueado ate passar nos testes (use --review para ver antes) --"
        )

    return passed_func, improve_count, pegou_pulo


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Juiz Java 21 com revisao de qualidade."
    )
    parser.add_argument("target", nargs="?", help="Exercicio (ex.: Ex001, EX-001 ou 1)")
    parser.add_argument(
        "--all", action="store_true", help="Valida todos em --source-dir"
    )
    parser.add_argument(
        "--source-dir", default="JavaUN1", help="Pasta com arquivos ExNNN.java"
    )
    parser.add_argument(
        "--review",
        action="store_true",
        help="Mostra Pulo do Gato mesmo antes de passar na saida",
    )
    args = parser.parse_args()

    repo_root = pathlib.Path(__file__).resolve().parent.parent
    casos_path = repo_root / "tests" / "casos.json"
    data = json.loads(casos_path.read_text(encoding="utf-8"))
    by_class = {c["java_class"]: c for c in data["cases"]}

    source_dir = pathlib.Path(args.source_dir)
    if not source_dir.is_absolute():
        source_dir = repo_root / source_dir

    files = discover_java_files(source_dir)

    if args.all:
        if not files:
            print(
                f"Nenhum exercicio ExNNN.java encontrado em '{args.source_dir}' ainda (0 falhas)."
            )
            return 0
        targets = [(cls, files[cls]) for cls in sorted(files.keys()) if cls in by_class]
    elif args.target:
        cls = normalize_target(args.target)
        if cls not in by_class:
            print(
                f"Exercicio '{args.target}' nao encontrado em tests/casos.json.",
                file=sys.stderr,
            )
            return 1
        if cls not in files:
            print(
                f"Arquivo '{cls}.java' ainda nao foi criado em '{args.source_dir}'.",
                file=sys.stderr,
            )
            return 1
        targets = [(cls, files[cls])]
    else:
        parser.print_help()
        return 1

    total = len(targets)
    passed = 0
    total_notes = 0
    pulos = 0
    for cls, java_path in targets:
        ok, notes, got_pulo = evaluate_exercise(by_class[cls], java_path, args.review)
        if ok:
            passed += 1
        total_notes += notes
        pulos += got_pulo

    print(
        f"\nResumo: {passed}/{total} PASS funcional | "
        f"Pulos do gato aplicados: {pulos}/{total} | "
        f"Apontamentos de melhoria: {total_notes}"
    )
    return 0 if passed == total else 1


if __name__ == "__main__":
    raise SystemExit(main())
