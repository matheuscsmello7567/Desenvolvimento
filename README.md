# Desenvolvimento — Java 21 LTS

[![CI](https://github.com/matheuscsmello7567/Desenvolvimento/actions/workflows/ci.yml/badge.svg)](https://github.com/matheuscsmello7567/Desenvolvimento/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

> **Trilha prática de programação em Java 21 LTS (19 módulos, 107 exercícios), equipada com juiz local de E/S, revisão estática de qualidade, dica técnica (*pulo do gato*), testes unitários em JUnit 5 e CI.**

## Material de referência

- **Lista de exercícios (Objetivo + Guia + E/S):** [`docs/Lista de Exercicios — Java.pdf`](docs/Lista%20de%20Exercicios%20%E2%80%94%20Java.pdf)
- **Gabarito comentado em código compilado:** [`docs/Gabarito — Lista de Exercicios Java.pdf`](docs/Gabarito%20%E2%80%94%20Lista%20de%20Exercicios%20Java.pdf)
- **Painel de progresso e notas:** [`PROGRESSO.md`](PROGRESSO.md)

## Estrutura do repositório

```text
Desenvolvimento/
├── docs/                  # PDFs oficiais (Lista de Exercícios e Gabarito)
├── JavaUN1/               # Pasta limpa para você implementar Ex001.java .. Ex107.java
├── JavaOld/               # Histórico anterior preservado sem .class ou configs de IDE
├── projetos/              # Módulo opcional Maven + JUnit 5 (POO e Projetos Finais)
├── scripts/
│   ├── verificar.ps1      # Juiz local Windows (PowerShell nativo, E/S + revisão + pulo do gato)
│   └── verificar.py       # Juiz portável Python stdlib (usado também no CI Ubuntu)
├── tests/
│   └── casos.json         # Casos de E/S + regras de qualidade dos 107 exercícios (sem soluções)
├── PROGRESSO.md           # Checklist dos 19 módulos / EX-001..EX-107
└── .github/workflows/ci.yml
```

## Stack

- **Java 21 LTS (OpenJDK 21 / Temurin)** — linguagem alvo da trilha, com compilação estrita (`javac -encoding UTF-8 -Xlint:all`)
- **Juiz local (`scripts/verificar.ps1` e `scripts/verificar.py`)** — valida saída exata, aponta melhorias de código e verifica se o *pulo do gato* da questão foi aplicado
- **Maven + JUnit 5 (`projetos/`)** — módulo opcional para praticar testes unitários automatizados
- **GitHub Actions + pre-commit + Dependabot** — higiene de repositório e execução automática em Java 21

## Run

```powershell
.\scripts\verificar.ps1 Ex001
```

Pré-requisitos: **OpenJDK 21+** (`javac` e `java` no `PATH`). Crie `JavaUN1\Ex001.java` (classe pública `Ex001`, sem `package`) antes de rodar. Use `-Revisar` se quiser ver a revisão completa mesmo antes de acertar a saída esperada.

## Test

```powershell
# Validar todos os exercícios implementados em JavaUN1/
.\scripts\verificar.ps1 -All

# Alternativa multiplataforma (Python 3)
python3 scripts/verificar.py --all

# Módulo opcional Maven + JUnit 5
mvn -f projetos/pom.xml test
```

## Fluxo recomendado de estudo

1. Abra [`docs/Lista de Exercicios — Java.pdf`](docs/Lista%20de%20Exercicios%20%E2%80%94%20Java.pdf) e implemente `JavaUN1\ExNNN.java` na mão usando apenas o **Objetivo** e o **Guia de implementação**.
2. Rode `.\scripts\verificar.ps1 ExNNN`:
   - Confira compilação sem avisos (`-Xlint:all`) e a saída exata contra `tests/casos.json`.
   - Leia a seção **Revisão de Qualidade** (boas práticas gerais + requisitos da questão) e o **Pulo do Gato**.
3. Só depois compare sua abordagem com [`docs/Gabarito — Lista de Exercicios Java.pdf`](docs/Gabarito%20%E2%80%94%20Lista%20de%20Exercicios%20Java.pdf).
4. Marque o exercício em [`PROGRESSO.md`](PROGRESSO.md) anotando o erro ou conceito que mais pesou.

## Technical decisions

- **Juiz sem código-fonte do gabarito no JSON** — `tests/casos.json` guarda apenas entradas/saídas esperadas, regex de revisão e explicações conceituais, evitando acoplamento e mantendo o código-fonte de referência somente no PDF de gabarito.
- **Execução forçada em UTF-8 (`-Dfile.encoding=UTF-8`) e `Locale.US`** — evita divergências entre Windows (`cp1252`, separador `,`) e Linux (`UTF-8`, separador `.`) tanto localmente quanto no runner `ubuntu-latest` do CI.
- **Legado isolado em `JavaOld/` sem binários** — remove arquivos `.class` e metadados de IDE (`.idea/`, `.vscode/`, `.iml`) mantendo todo o código antigo intacto no histórico git.

## License

[MIT](LICENSE)
