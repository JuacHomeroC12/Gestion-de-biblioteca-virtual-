package com.bibliotecadigital.exception;

/**
 * Excepción lanzada cuando los datos ingresados por el operador incumplen
 * validaciones de obligatoriedad, longitud o formato (ISBN, ISNI/ORCID, documento, teléfono).
 */
public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }

    public ValidacionException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
