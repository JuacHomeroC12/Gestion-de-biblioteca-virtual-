package com.bibliotecadigital.exception;

/**
 * Excepción lanzada cuando ocurre un fallo de acceso o persistencia en la base de datos
 * (envuelve errores de JDBC como {@code SQLException}).
 */
public class AccesoDatosException extends RuntimeException {

    public AccesoDatosException(String mensaje) {
        super(mensaje);
    }

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
