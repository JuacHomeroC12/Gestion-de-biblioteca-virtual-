package com.bibliotecadigital.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bibliotecadigital.config.ConnectionFactory;
import com.bibliotecadigital.exception.EntidadNoEncontradaException;
import com.bibliotecadigital.exception.ReglaNegocioException;
import com.bibliotecadigital.exception.ValidacionException;
import com.bibliotecadigital.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integracion")
class JdbcUsuarioRepositoryIT {

    private JdbcUsuarioRepository repository;
    private List<String> documentosCreados;

    @BeforeEach
    void setUp() {
        repository = new JdbcUsuarioRepository();
        documentosCreados = new ArrayList<>();
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (documentosCreados.isEmpty()) {
            return;
        }
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE document_number = ?")) {
            for (String documento : documentosCreados) {
                ps.setString(1, documento);
                ps.executeUpdate();
            }
        }
    }

    private String nuevoDocumentoUnico() {
        long n = Math.abs(System.nanoTime() % 1_000_000_000L);
        return "9" + String.format("%09d", n);
    }

    @Test
    void guardarYBuscarPorDocumentoDevuelveElUsuarioPersistido() {
        String doc = nuevoDocumentoUnico();
        documentosCreados.add(doc);
        Usuario nuevo = new Usuario(doc, "Laura Prueba", "3145678901", true);

        Usuario guardado = repository.guardar(nuevo);
        Optional<Usuario> encontrado = repository.buscarPorDocumento(doc);

        assertEquals(doc, guardado.getDocumentoIdentidad());
        assertTrue(encontrado.isPresent());
        assertEquals("Laura Prueba", encontrado.get().getNombre());
        assertEquals("3145678901", encontrado.get().getTelefono());
        assertTrue(encontrado.get().isActivo());
    }

    @Test
    void guardarDocumentoDuplicadoLanzaReglaNegocioException() {
        String doc = nuevoDocumentoUnico();
        documentosCreados.add(doc);
        repository.guardar(new Usuario(doc, "Usuario Uno", "3121112233", true));

        ReglaNegocioException ex = assertThrows(
                ReglaNegocioException.class,
                () -> repository.guardar(new Usuario(doc, "Usuario Dos", "3124445566", true)));

        assertEquals("Este documento ya se encuentra registrado.", ex.getMessage());
    }

    @Test
    void guardarTelefonoInvalidoRechazadoPorCheckLanzaValidacionException() {
        String doc = nuevoDocumentoUnico();

        assertThrows(
                ValidacionException.class,
                () -> repository.guardar(new Usuario(doc, "Usuario Telefono Malo", "31A", true)));
    }

    @Test
    void buscarPorParteDelNombreEncuentraUsuarioSemilla() {
        List<Usuario> resultados = repository.buscar("david");

        assertTrue(resultados.stream().anyMatch(u -> "1075248911".equals(u.getDocumentoIdentidad())));
    }

    @Test
    void buscarPorParteDelDocumentoEncuentraUsuarioSemilla() {
        List<Usuario> resultados = repository.buscar("334812");

        assertTrue(resultados.stream().anyMatch(u -> "1075334812".equals(u.getDocumentoIdentidad())));
    }

    @Test
    void buscarConPorcentajeNoActuaComoComodin() {
        List<Usuario> resultados = repository.buscar("100%");

        assertTrue(resultados.isEmpty());
    }

    @Test
    void actualizarEstadoCambiaDeActivoAInactivoYViceversa() {
        String doc = nuevoDocumentoUnico();
        documentosCreados.add(doc);
        repository.guardar(new Usuario(doc, "Estado Dinamico", "3150001122", true));

        repository.actualizarEstado(doc, false);
        assertFalse(repository.buscarPorDocumento(doc).orElseThrow().isActivo());

        repository.actualizarEstado(doc, true);
        assertTrue(repository.buscarPorDocumento(doc).orElseThrow().isActivo());
    }

    @Test
    void usuarioSemillaCarlosEstaInactivo() {
        Optional<Usuario> usuario = repository.buscarPorDocumento("1075000000");

        assertTrue(usuario.isPresent());
        assertFalse(usuario.get().isActivo());
    }

    @Test
    void actualizarEstadoDeDocumentoInexistenteLanzaEntidadNoEncontradaException() {
        EntidadNoEncontradaException ex = assertThrows(
                EntidadNoEncontradaException.class,
                () -> repository.actualizarEstado("999999999999", false));

        assertEquals("Usuario no encontrado.", ex.getMessage());
    }

    @Test
    void listarIncluyeAlMenosLosCuatroUsuariosSemilla() {
        List<Usuario> usuarios = repository.listar();

        assertTrue(usuarios.size() >= 4);
    }
}
