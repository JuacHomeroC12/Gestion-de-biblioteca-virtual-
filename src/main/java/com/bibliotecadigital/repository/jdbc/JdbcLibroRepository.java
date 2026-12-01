package com.bibliotecadigital.repository.jdbc;

import com.bibliotecadigital.config.ConnectionFactory;
import com.bibliotecadigital.exception.AccesoDatosException;
import com.bibliotecadigital.exception.EntidadNoEncontradaException;
import com.bibliotecadigital.exception.ReglaNegocioException;
import com.bibliotecadigital.exception.ValidacionException;
import com.bibliotecadigital.model.Libro;
import com.bibliotecadigital.repository.LibroRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC sobre MySQL para el acceso a datos de libros ({@code books}).
 */
public class JdbcLibroRepository implements LibroRepository {

    private static final int MYSQL_COLUMN_CANNOT_BE_NULL = 1048;
    private static final int MYSQL_DUPLICATE_KEY = 1062;
    private static final int MYSQL_FOREIGN_KEY_FAIL = 1452;
    private static final int MYSQL_CHECK_CONSTRAINT = 3819;

    static final String SQL_SELECT_BASE =
            "SELECT b.id AS book_id, b.isbn AS book_isbn, b.title AS book_title, "
                    + "b.publication_year AS book_year, b.is_available AS book_available, "
                    + "b.is_deleted AS book_deleted, "
                    + "a.author_code AS author_code, a.name AS author_name, a.nationality AS author_nationality, "
                    + "c.id AS category_id, c.name AS category_name, c.description AS category_description "
                    + "FROM books b "
                    + "JOIN authors a ON a.id = b.author_id "
                    + "JOIN categories c ON c.id = b.category_id";

    private static final String SQL_INSERT =
            "INSERT INTO books (isbn, title, author_id, category_id, publication_year, is_available, is_deleted) "
                    + "VALUES (?, ?, (SELECT id FROM authors WHERE author_code = ?), ?, ?, ?, FALSE)";
    private static final String SQL_FIND_BY_ID = SQL_SELECT_BASE + " WHERE b.id = ?";
    private static final String SQL_FIND_BY_ISBN =
            SQL_SELECT_BASE + " WHERE UPPER(REPLACE(REPLACE(b.isbn, '-', ''), ' ', '')) = ?";
    private static final String SQL_SEARCH =
            SQL_SELECT_BASE + " WHERE b.is_deleted = FALSE "
                    + "AND (LOWER(b.title) LIKE ? OR LOWER(a.name) LIKE ? "
                    + "OR LOWER(REPLACE(REPLACE(b.isbn, '-', ''), ' ', '')) LIKE ?) "
                    + "ORDER BY b.id ASC";
    private static final String SQL_LIST_ACTIVE =
            SQL_SELECT_BASE + " WHERE b.is_deleted = FALSE ORDER BY b.id ASC";
    private static final String SQL_UPDATE =
            "UPDATE books SET title = ?, author_id = (SELECT id FROM authors WHERE author_code = ?), "
                    + "category_id = ? WHERE id = ?";
    private static final String SQL_SOFT_DELETE =
            "UPDATE books SET is_deleted = TRUE WHERE id = ? AND is_deleted = FALSE";

    public JdbcLibroRepository() {
    }

    @Override
    public Libro guardar(Libro libro) {
        if (buscarPorIsbn(libro.getIsbn()).isPresent()) {
            throw new ReglaNegocioException("Registro ISBN existente.");
        }
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, libro.getIsbn());
            ps.setString(2, libro.getTitulo());
            ps.setString(3, libro.getAutor().getIdentificador());
            ps.setInt(4, libro.getCategoria().getId());
            ps.setInt(5, libro.getAnioPublicacion());
            ps.setBoolean(6, libro.isDisponible());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    libro.setId(keys.getInt(1));
                }
            }
            return libro;
        } catch (SQLException e) {
            if (e.getErrorCode() == MYSQL_DUPLICATE_KEY) {
                throw new ReglaNegocioException("Registro ISBN existente.", e);
            }
            if (e.getErrorCode() == MYSQL_COLUMN_CANNOT_BE_NULL) {
                throw new EntidadNoEncontradaException("Autor no encontrado.", e);
            }
            if (e.getErrorCode() == MYSQL_FOREIGN_KEY_FAIL) {
                throw new EntidadNoEncontradaException("Categoría no encontrada.", e);
            }
            if (e.getErrorCode() == MYSQL_CHECK_CONSTRAINT) {
                throw new ValidacionException("Dato inválido rechazado por la base de datos.", e);
            }
            throw new AccesoDatosException("Error al guardar el libro en la base de datos.", e);
        }
    }

    @Override
    public Optional<Libro> buscarPorId(int id) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(Mapeadores.mapearLibro(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar el libro por id.", e);
        }
    }

    @Override
    public Optional<Libro> buscarPorIsbn(String isbn) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ISBN)) {
            ps.setString(1, Mapeadores.normalizarIsbn(isbn));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(Mapeadores.mapearLibro(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar el libro por ISBN.", e);
        }
    }

    @Override
    public List<Libro> buscar(String texto) {
        List<Libro> libros = new ArrayList<>();
        String patronTexto = Mapeadores.patronLike(texto);
        String patronIsbn = Mapeadores.patronLike(Mapeadores.normalizarIsbn(texto));
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SEARCH)) {
            ps.setString(1, patronTexto);
            ps.setString(2, patronTexto);
            ps.setString(3, patronIsbn);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    libros.add(Mapeadores.mapearLibro(rs));
                }
            }
            return libros;
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar libros por título, autor o ISBN.", e);
        }
    }

    @Override
    public List<Libro> listarActivos() {
        List<Libro> libros = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_LIST_ACTIVE);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                libros.add(Mapeadores.mapearLibro(rs));
            }
            return libros;
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al listar los libros activos.", e);
        }
    }

    @Override
    public void actualizar(Libro libro) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor().getIdentificador());
            ps.setInt(3, libro.getCategoria().getId());
            ps.setInt(4, libro.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new EntidadNoEncontradaException("Libro no encontrado.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == MYSQL_COLUMN_CANNOT_BE_NULL) {
                throw new EntidadNoEncontradaException("Autor no encontrado.", e);
            }
            if (e.getErrorCode() == MYSQL_FOREIGN_KEY_FAIL) {
                throw new EntidadNoEncontradaException("Categoría no encontrada.", e);
            }
            if (e.getErrorCode() == MYSQL_CHECK_CONSTRAINT) {
                throw new ValidacionException("Dato inválido rechazado por la base de datos.", e);
            }
            throw new AccesoDatosException("Error al actualizar el libro en la base de datos.", e);
        }
    }

    @Override
    public void marcarEliminado(int id) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SOFT_DELETE)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new EntidadNoEncontradaException("Libro no encontrado.");
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al dar de baja el libro en la base de datos.", e);
        }
    }
}
