package com.bibliotecadigital.model;

/**
 * Usuario prestatario del servicio bibliotecario. Solo los usuarios activos pueden recibir préstamos (RN-04).
 */
public class Usuario {

    private String documentoIdentidad;
    private String nombre;
    private String telefono;
    private boolean activo;

    public Usuario(String documentoIdentidad, String nombre, String telefono, boolean activo) {
        this.documentoIdentidad = documentoIdentidad;
        this.nombre = nombre;
        this.telefono = telefono;
        this.activo = activo;
    }

    public String getDocumentoIdentidad() {
        return documentoIdentidad;
    }

    public void setDocumentoIdentidad(String documentoIdentidad) {
        this.documentoIdentidad = documentoIdentidad;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return nombre + " (" + documentoIdentidad + ", " + (activo ? "ACTIVO" : "INACTIVO") + ")";
    }
}
