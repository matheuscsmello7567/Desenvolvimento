# Projetos com Maven + JUnit 5 (Java 21)

Espaço opcional para praticar testes unitários automatizados com **JUnit 5** a partir dos módulos de POO (M08+) e Projetos Finais (M19).

## Como Rodar

Na raiz do repositório:

```bash
mvn -f projetos/pom.xml test
```

Ou dentro da pasta `projetos/`:

```bash
mvn test
```

## Estrutura

- `src/main/java/dev/pratica/`: classes de domínio dos seus projetos (`CalculadoraExemplo.java` como modelo inicial).
- `src/test/java/dev/pratica/`: classes `*Test.java` usando `@Test` e `Assertions` do JUnit Jupiter.
