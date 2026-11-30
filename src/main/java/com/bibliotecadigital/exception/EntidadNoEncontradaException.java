package com.bibliotecadigital.exception;

/**
 * Excepción lanzada cuando una entidad solicitada (libro, autor, usuario o préstamo)
 * no existe o se encuentra dada de baja lógica.
 */
public class EntidadNoEncontradaException extends RuntimeException {

    public EntidadNoEncontradaException(String mensaje) {
        super(mensaje);
    }

    public EntidadNoEncontradaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
