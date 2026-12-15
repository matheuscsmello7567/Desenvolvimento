package dev.pratica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CalculadoraExemploTest {

    private final CalculadoraExemplo calc = new CalculadoraExemplo();

    @Test
    void deveSomarInteirosPositivosENegativos() {
        assertEquals(7, calc.somar(3, 4));
        assertEquals(-1, calc.somar(2, -3));
    }

    @Test
    void deveDividirQuandoDivisorValido() {
        assertEquals(5, calc.dividirExato(20, 4));
    }

    @Test
    void deveLancarExcecaoAoDividirPorZero() {
        assertThrows(IllegalArgumentException.class, () -> calc.dividirExato(10, 0));
    }
}
