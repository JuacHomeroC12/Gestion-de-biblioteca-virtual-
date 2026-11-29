package com.bibliotecadigital.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PrestamoTest {

    private static final LocalDate FECHA_LIMITE = LocalDate.of(2026, 12, 10);

    private Prestamo prestamo;

    @BeforeEach
    void crearPrestamo() {
        Usuario usuario = new Usuario("1075248911", "Juan David Romero", "3124567890", true);
        Libro libro = new Libro(2, "Don Quijote de la Mancha", "9788424116286", null, 1605, null, false);
        prestamo = new Prestamo(1, usuario, libro, LocalDate.of(2026, 11, 26), FECHA_LIMITE);
    }

    @Test
    void prestamoNuevoQuedaActivoYSinFechaDeDevolucion() {
        assertEquals(Prestamo.ESTADO_ACTIVO, prestamo.getEstado());
        assertNull(prestamo.getFechaDevolucion());
    }

    @Test
    void devolverElMismoDiaDeLaFechaLimiteEsATiempo() {
        prestamo.finalizarPrestamo(FECHA_LIMITE);

        assertEquals(Prestamo.ESTADO_DEVUELTO, prestamo.getEstado());
        assertEquals(FECHA_LIMITE, prestamo.getFechaDevolucion());
    }

    @Test
    void devolverAntesDeLaFechaLimiteEsATiempo() {
        prestamo.finalizarPrestamo(FECHA_LIMITE.minusDays(3));

        assertEquals(Prestamo.ESTADO_DEVUELTO, prestamo.getEstado());
    }

    @Test
    void devolverUnDiaDespuesDeLaFechaLimiteQuedaConRetraso() {
        prestamo.finalizarPrestamo(FECHA_LIMITE.plusDays(1));

        assertEquals(Prestamo.ESTADO_CON_RETRASO, prestamo.getEstado());
        assertEquals(FECHA_LIMITE.plusDays(1), prestamo.getFechaDevolucion());
    }

    @Test
    void finalizarConFechaNulaLanzaExcepcionYNoCambiaElEstado() {
        assertThrows(NullPointerException.class, () -> prestamo.finalizarPrestamo(null));

        assertEquals(Prestamo.ESTADO_ACTIVO, prestamo.getEstado());
        assertNull(prestamo.getFechaDevolucion());
    }
}
