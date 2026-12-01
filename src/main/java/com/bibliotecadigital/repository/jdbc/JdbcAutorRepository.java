package com.bibliotecadigital.repository.jdbc;

import com.bibliotecadigital.config.ConnectionFactory;
import com.bibliotecadigital.exception.AccesoDatosException;
import com.bibliotecadigital.exception.ReglaNegocioException;
import com.bibliotecadigital.exception.ValidacionException;
import com.bibliotecadigital.model.Autor;
import com.bibliotecadigital.repository.AutorRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC sobre MySQL para el acceso a datos de autores ({@code authors}).
 */
public class JdbcAutorRepository implements AutorRepository {

    private static final int MYSQL_DUPLICATE_KEY = 1062;
    private static final int MYSQL_CHECK_CONSTRAINT = 3819;

    private static final String SQL_INSERT =
            "INSERT INTO authors (author_code, name, nationality) VALUES (?, ?, ?)";
    private static final String SQL_FIND_BY_CODE =
            "SELECT author_code, name, nationality FROM authors WHERE author_code = ?";
    private static final String SQL_SEARCH_BY_NAME =
            "SELECT author_code, name, nationality FROM authors WHERE LOWER(name) LIKE ? ORDER BY name ASC";
    private static final String SQL_LIST_ALL =
            "SELECT author_code, name, nationality FROM authors ORDER BY name ASC";

    public JdbcAutorRepository() {
    }

    @Override
    public Autor guardar(Autor autor) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, autor.getIdentificador());
            ps.setString(2, autor.getNombre());
            ps.setString(3, autor.getNacionalidad());
            ps.executeUpdate();
            return autor;
        } catch (SQLException e) {
            if (e.getErrorCode() == MYSQL_DUPLICATE_KEY) {
                throw new ReglaNegocioException("Este identificador ya se encuentra registrado para otro autor.", e);
            }
            if (e.getErrorCode() == MYSQL_CHECK_CONSTRAINT) {
                throw new ValidacionException("Dato inválido rechazado por la base de datos.", e);
            }
            throw new AccesoDatosException("Error al guardar el autor en la base de datos.", e);
        }
    }

    @Override
    public Optional<Autor> buscarPorIdentificador(String identificador) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_CODE)) {
            ps.setString(1, identificador);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(Mapeadores.mapearAutor(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar el autor por identificador.", e);
        }
    }

    @Override
    public List<Autor> buscarPorNombre(String texto) {
        List<Autor> autores = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SEARCH_BY_NAME)) {
            ps.setString(1, Mapeadores.patronLike(texto));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    autores.add(Mapeadores.mapearAutor(rs));
                }
            }
            return autores;
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar autores por nombre.", e);
        }
    }

    @Override
    public List<Autor> listar() {
        List<Autor> autores = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_LIST_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                autores.add(Mapeadores.mapearAutor(rs));
            }
            return autores;
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al listar los autores.", e);
        }
    }
}
