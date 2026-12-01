package com.bibliotecadigital.repository.jdbc;

import com.bibliotecadigital.config.ConnectionFactory;
import com.bibliotecadigital.exception.AccesoDatosException;
import com.bibliotecadigital.exception.EntidadNoEncontradaException;
import com.bibliotecadigital.exception.ReglaNegocioException;
import com.bibliotecadigital.exception.ValidacionException;
import com.bibliotecadigital.model.Usuario;
import com.bibliotecadigital.repository.UsuarioRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC sobre MySQL para el acceso a datos de usuarios prestatarios ({@code users}).
 */
public class JdbcUsuarioRepository implements UsuarioRepository {

    private static final int MYSQL_DUPLICATE_KEY = 1062;
    private static final int MYSQL_CHECK_CONSTRAINT = 3819;

    private static final String SQL_INSERT =
            "INSERT INTO users (document_number, full_name, phone, is_active) VALUES (?, ?, ?, ?)";
    private static final String SQL_FIND_BY_DOC =
            "SELECT document_number, full_name, phone, is_active FROM users WHERE document_number = ?";
    private static final String SQL_SEARCH =
            "SELECT document_number, full_name, phone, is_active FROM users "
                    + "WHERE LOWER(full_name) LIKE ? OR LOWER(document_number) LIKE ? "
                    + "ORDER BY full_name ASC";
    private static final String SQL_LIST_ALL =
            "SELECT document_number, full_name, phone, is_active FROM users ORDER BY full_name ASC";
    private static final String SQL_UPDATE_STATUS =
            "UPDATE users SET is_active = ? WHERE document_number = ?";

    public JdbcUsuarioRepository() {
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setString(1, usuario.getDocumentoIdentidad());
            ps.setString(2, usuario.getNombre());
            ps.setString(3, usuario.getTelefono());
            ps.setBoolean(4, usuario.isActivo());
            ps.executeUpdate();
            return usuario;
        } catch (SQLException e) {
            if (e.getErrorCode() == MYSQL_DUPLICATE_KEY) {
                throw new ReglaNegocioException("Este documento ya se encuentra registrado.", e);
            }
            if (e.getErrorCode() == MYSQL_CHECK_CONSTRAINT) {
                throw new ValidacionException("Dato inválido rechazado por la base de datos.", e);
            }
            throw new AccesoDatosException("Error al guardar el usuario en la base de datos.", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorDocumento(String documento) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_DOC)) {
            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(Mapeadores.mapearUsuario(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar el usuario por documento.", e);
        }
    }

    @Override
    public List<Usuario> buscar(String texto) {
        List<Usuario> usuarios = new ArrayList<>();
        String patron = Mapeadores.patronLike(texto);
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SEARCH)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    usuarios.add(Mapeadores.mapearUsuario(rs));
                }
            }
            return usuarios;
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar usuarios por nombre o documento.", e);
        }
    }

    @Override
    public List<Usuario> listar() {
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_LIST_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(Mapeadores.mapearUsuario(rs));
            }
            return usuarios;
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al listar los usuarios.", e);
        }
    }

    @Override
    public void actualizarEstado(String documento, boolean activo) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATUS)) {
            ps.setBoolean(1, activo);
            ps.setString(2, documento);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new EntidadNoEncontradaException("Usuario no encontrado.");
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al actualizar el estado del usuario.", e);
        }
    }
}
