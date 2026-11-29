package com.bibliotecadigital.model;

/**
 * Libro del catálogo. Un registro representa un único ejemplar físico (RS-04).
 * La baja es lógica: {@code eliminado = true} conserva el historial de préstamos (RN-05).
 */
public class Libro {

    private int id;
    private String titulo;
    private String isbn;
    private Autor autor;
    private int anioPublicacion;
    private Categoria categoria;
    private boolean disponible;
    private boolean eliminado;

    public Libro(int id, String titulo, String isbn, Autor autor, int anioPublicacion,
                 Categoria categoria, boolean disponible) {
        this.id = id;
        this.titulo = titulo;
        this.isbn = isbn;
        this.autor = autor;
        this.anioPublicacion = anioPublicacion;
        this.categoria = categoria;
        this.disponible = disponible;
        this.eliminado = false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Autor getAutor() {
        return autor;
    }

    public void setAutor(Autor autor) {
        this.autor = autor;
    }

    public int getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(int anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public boolean isEliminado() {
        return eliminado;
    }

    public void setEliminado(boolean eliminado) {
        this.eliminado = eliminado;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + titulo + " - " + (autor == null ? "?" : autor.getNombre())
                + " (ISBN " + isbn + ", " + (disponible ? "Disponible" : "Prestado") + ")";
    }
}
