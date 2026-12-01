package com.bibliotecadigital.repository.jdbc;

import com.bibliotecadigital.model.Autor;
import com.bibliotecadigital.model.Categoria;
import com.bibliotecadigital.model.Libro;
import com.bibliotecadigital.model.Usuario;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

/**
 * Utilidades internas para mapear filas de {@link ResultSet} a entidades del modelo
 * y preparar patrones seguros para búsquedas SQL {@code LIKE}.
 */
final class Mapeadores {

    private Mapeadores() {
    }

    static Autor mapearAutor(ResultSet rs) throws SQLException {
        return new Autor(
                rs.getString("author_code"),
                rs.getString("name"),
                rs.getString("nationality"));
    }

    static Categoria mapearCategoria(ResultSet rs) throws SQLException {
        return new Categoria(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"));
    }

    static Libro mapearLibro(ResultSet rs) throws SQLException {
        Autor autor = new Autor(
                rs.getString("author_code"),
                rs.getString("author_name"),
                rs.getString("author_nationality"));
        Categoria categoria = new Categoria(
                rs.getInt("category_id"),
                rs.getString("category_name"),
                rs.getString("category_description"));
        Libro libro = new Libro(
                rs.getInt("book_id"),
                rs.getString("book_title"),
                rs.getString("book_isbn"),
                autor,
                rs.getInt("book_year"),
                categoria,
                rs.getBoolean("book_available"));
        libro.setEliminado(rs.getBoolean("book_deleted"));
        return libro;
    }

    static Usuario mapearUsuario(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getString("document_number"),
                rs.getString("full_name"),
                rs.getString("phone"),
                rs.getBoolean("is_active"));
    }

    /**
     * Normaliza un ISBN quitando guiones y espacios, conservando dígitos y 'X' en mayúscula.
     */
    static String normalizarIsbn(String isbn) {
        if (isbn == null) {
            return "";
        }
        return isbn.replace("-", "").replace(" ", "").trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Escapa los comodines de SQL ({@code \}, {@code %}, {@code _}) y devuelve el patrón
     * en minúsculas envuelto entre {@code %} para consultas {@code LOWER(col) LIKE ?}.
     */
    static String patronLike(String texto) {
        String base = texto == null ? "" : texto.toLowerCase(Locale.ROOT);
        String escapado = base
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escapado + "%";
    }
}
