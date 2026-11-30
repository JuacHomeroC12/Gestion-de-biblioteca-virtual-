package com.bibliotecadigital.exception;

/**
 * Excepción lanzada cuando una operación viola una regla de negocio (RN-01 a RN-05).
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }

    public ReglaNegocioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
