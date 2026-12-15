# JavaUN1 — Novos Exercícios Práticos (EX-001 a EX-107)

Esta pasta está reservada para você implementar na mão os **107 exercícios** descritos em [`../docs/Lista de Exercicios — Java.pdf`](../docs/Lista%20de%20Exercicios%20%E2%80%94%20Java.pdf).

## Convenção de Nomes

- Crie um arquivo por exercício seguindo exatamente o padrão **`ExNNN.java`** com uma classe pública homônima (`public class Ex001`, `public class Ex002`, ..., `public class Ex107`), sem declaração de `package`.
- Você pode salvar diretamente aqui (`JavaUN1/Ex001.java`) ou organizar em subpastas por módulo (ex.: `JavaUN1/modulo-01/Ex001.java`) — o juiz local e o CI encontram recursivamente dentro de `JavaUN1/`.

## Como Testar e Receber Feedback

No PowerShell (na raiz do repositório):

```powershell
# Compilar, testar saída esperada e revisar qualidade + "pulo do gato"
.\scripts\verificar.ps1 Ex001

# Forçar exibição da revisão + "pulo do gato" antes de passar no teste funcional
.\scripts\verificar.ps1 Ex001 -Revisar

# Validar todos os exercícios já implementados em JavaUN1/
.\scripts\verificar.ps1 -All
```

> Arquivos `.class` compilados são ignorados automaticamente pelo `.gitignore`.
