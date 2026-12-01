package com.bibliotecadigital.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class ExceptionContractTest {

    @Test
    void domainExceptionsPreserveMessageAndRuntimeHierarchy() {
        EntidadNoEncontradaException notFound = new EntidadNoEncontradaException("Libro no encontrado");
        ReglaNegocioException business = new ReglaNegocioException("Registro ISBN existente");
        ValidacionException validation = new ValidacionException("Campo obligatorio");

        assertInstanceOf(RuntimeException.class, notFound);
        assertInstanceOf(RuntimeException.class, business);
        assertInstanceOf(RuntimeException.class, validation);

        assertEquals("Libro no encontrado", notFound.getMessage());
        assertEquals("Registro ISBN existente", business.getMessage());
        assertEquals("Campo obligatorio", validation.getMessage());
    }
}
