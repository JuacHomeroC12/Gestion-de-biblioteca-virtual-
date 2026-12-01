package com.bibliotecadigital.model;

/**
 * Autor de uno o más libros, identificado por un código normalizado ISNI u ORCID (RN-02).
 */
public class Autor {

    private String identificador;
    private String nombre;
    private String nacionalidad;

    public Autor(String identificador, String nombre, String nacionalidad) {
        this.identificador = identificador;
        this.nombre = nombre;
        this.nacionalidad = nacionalidad;
    }

    public String getIdentificador() {
        return identificador;
    }

    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public void setNacionalidad(String nacionalidad) {
        this.nacionalidad = nacionalidad;
    }

    @Override
    public String toString() {
        return nombre + " (" + identificador + ", " + nacionalidad + ")";
    }
}
