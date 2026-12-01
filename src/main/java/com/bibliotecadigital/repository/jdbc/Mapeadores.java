package com.bibliotecadigital.repository.jdbc;

import com.bibliotecadigital.model.Autor;
import com.bibliotecadigital.model.Categoria;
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
