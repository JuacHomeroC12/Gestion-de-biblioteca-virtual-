package com.bibliotecadigital.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bibliotecadigital.config.ConnectionFactory;
import com.bibliotecadigital.exception.ReglaNegocioException;
import com.bibliotecadigital.exception.ValidacionException;
import com.bibliotecadigital.model.Autor;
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
class JdbcAutorRepositoryIT {

    private JdbcAutorRepository repository;
    private List<String> codigosCreados;

    @BeforeEach
    void setUp() {
        repository = new JdbcAutorRepository();
        codigosCreados = new ArrayList<>();
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (codigosCreados.isEmpty()) {
            return;
        }
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM authors WHERE author_code = ?")) {
            for (String codigo : codigosCreados) {
                ps.setString(1, codigo);
                ps.executeUpdate();
            }
        }
    }

    private String nuevoCodigoUnico() {
        long n = Math.abs(System.nanoTime() % 100_000_000L);
        String digitos = String.format("%08d", n);
        return "0000-0009-" + digitos.substring(0, 4) + "-" + digitos.substring(4);
    }

    @Test
    void guardarYBuscarPorIdentificadorDevuelveElAutorPersistido() {
        String codigo = nuevoCodigoUnico();
        codigosCreados.add(codigo);
        Autor nuevo = new Autor(codigo, "Isabel Allende Prueba", "Chilena");

        Autor guardado = repository.guardar(nuevo);
        Optional<Autor> encontrado = repository.buscarPorIdentificador(codigo);

        assertEquals(codigo, guardado.getIdentificador());
        assertTrue(encontrado.isPresent());
        assertEquals("Isabel Allende Prueba", encontrado.get().getNombre());
        assertEquals("Chilena", encontrado.get().getNacionalidad());
    }

    @Test
    void guardarIdentificadorDuplicadoLanzaReglaNegocioException() {
        String codigo = nuevoCodigoUnico();
        codigosCreados.add(codigo);
        repository.guardar(new Autor(codigo, "Autor Original", "Colombiana"));

        ReglaNegocioException ex = assertThrows(
                ReglaNegocioException.class,
                () -> repository.guardar(new Autor(codigo, "Autor Duplicado", "Colombiana")));

        assertEquals("Este identificador ya se encuentra registrado para otro autor.", ex.getMessage());
    }

    @Test
    void guardarCodigoInvalidoRechazadoPorCheckLanzaValidacionException() {
        assertThrows(
                ValidacionException.class,
                () -> repository.guardar(new Autor("abc", "Autor Invalido", "Colombiana")));
    }

    @Test
    void buscarPorIdentificadorInexistenteDevuelveVacio() {
        Optional<Autor> encontrado = repository.buscarPorIdentificador("0000-0000-0000-9999");

        assertTrue(encontrado.isEmpty());
    }

    @Test
    void buscarPorNombreParcialEnMinusculasEncuentraDatoSemilla() {
        List<Autor> resultados = repository.buscarPorNombre("garc");

        assertTrue(resultados.stream().anyMatch(a -> "Gabriel García Márquez".equals(a.getNombre())));
    }

    @Test
    void buscarPorNombreConPorcentajeNoActuaComoComodin() {
        List<Autor> resultados = repository.buscarPorNombre("100%");

        assertTrue(resultados.isEmpty());
    }

    @Test
    void listarIncluyeAlMenosLosTresAutoresSemilla() {
        List<Autor> autores = repository.listar();

        assertTrue(autores.size() >= 3);
    }
}
