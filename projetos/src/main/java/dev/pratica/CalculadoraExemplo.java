package dev.pratica;

/** Exemplo minimo para demonstrar organizacao Maven + testes JUnit 5. */
public final class CalculadoraExemplo {

    public int somar(int a, int b) {
        return a + b;
    }

    public int dividirExato(int dividendo, int divisor) {
        if (divisor == 0) {
            throw new IllegalArgumentException("Divisor nao pode ser zero");
        }
        return dividendo / divisor;
    }
}
