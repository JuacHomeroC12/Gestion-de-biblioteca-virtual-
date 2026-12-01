package com.bibliotecadigital.repository.jdbc;

import com.bibliotecadigital.config.ConnectionFactory;
import com.bibliotecadigital.exception.AccesoDatosException;
import com.bibliotecadigital.model.Categoria;
import com.bibliotecadigital.repository.CategoriaRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC sobre MySQL para consultar el catálogo maestro de categorías ({@code categories}).
 */
public class JdbcCategoriaRepository implements CategoriaRepository {

    private static final String SQL_FIND_BY_ID =
            "SELECT id, name, description FROM categories WHERE id = ?";
    private static final String SQL_LIST_ALL =
            "SELECT id, name, description FROM categories ORDER BY id ASC";

    public JdbcCategoriaRepository() {
    }

    @Override
    public Optional<Categoria> buscarPorId(int id) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(Mapeadores.mapearCategoria(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar la categoría por id.", e);
        }
    }

    @Override
    public List<Categoria> listar() {
        List<Categoria> categorias = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_LIST_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categorias.add(Mapeadores.mapearCategoria(rs));
            }
            return categorias;
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al listar las categorías.", e);
        }
    }
}
