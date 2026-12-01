package com.bibliotecadigital.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bibliotecadigital.config.ConnectionFactory;
import com.bibliotecadigital.exception.EntidadNoEncontradaException;
import com.bibliotecadigital.exception.ReglaNegocioException;
import com.bibliotecadigital.model.Autor;
import com.bibliotecadigital.model.Categoria;
import com.bibliotecadigital.model.Libro;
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
class JdbcLibroRepositoryIT {

    private static final Autor AUTOR_SEMILLA =
            new Autor("0000-0001-2141-4109", "Gabriel García Márquez", "Colombiana");
    private static final Autor AUTOR_MARTIN =
            new Autor("0000-0003-4512-9901", "Robert C. Martin", "Estadounidense");
    private static final Categoria CAT_NOVELA = new Categoria(1, "Novela y Ficción", "");
    private static final Categoria CAT_CIENCIA = new Categoria(2, "Ciencia y Tecnología", "");

    private JdbcLibroRepository repository;
    private List<Integer> idsCreados;

    @BeforeEach
    void setUp() {
        repository = new JdbcLibroRepository();
        idsCreados = new ArrayList<>();
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (idsCreados.isEmpty()) {
            return;
        }
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM books WHERE id = ?")) {
            for (Integer id : idsCreados) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        }
    }

    private String nuevoIsbn13Unico() {
        long n = Math.abs(System.nanoTime() % 1_000_000_000L);
        String first12 = "978" + String.format("%09d", n);
        int suma = 0;
        for (int i = 0; i < 12; i++) {
            int d = first12.charAt(i) - '0';
            suma += (i % 2 == 0) ? d : d * 3;
        }
        int digito = (10 - (suma % 10)) % 10;
        return first12 + digito;
    }

    private Libro crearLibroDePrueba(String titulo) {
        Libro libro = new Libro(0, titulo, nuevoIsbn13Unico(), AUTOR_SEMILLA, 2020, CAT_NOVELA, true);
        Libro guardado = repository.guardar(libro);
        idsCreados.add(guardado.getId());
        return guardado;
    }

    @Test
    void guardarYBuscarPorIdDevuelveLibroConAutorYCategoriaCompletos() {
        Libro guardado = crearLibroDePrueba("Relato de un náufrago prueba");

        assertTrue(guardado.getId() > 0);
        Optional<Libro> encontrado = repository.buscarPorId(guardado.getId());
        assertTrue(encontrado.isPresent());
        assertEquals("Relato de un náufrago prueba", encontrado.get().getTitulo());
        assertEquals("0000-0001-2141-4109", encontrado.get().getAutor().getIdentificador());
        assertEquals("Gabriel García Márquez", encontrado.get().getAutor().getNombre());
        assertEquals(1, encontrado.get().getCategoria().getId());
        assertEquals("Novela y Ficción", encontrado.get().getCategoria().getNombre());
        assertTrue(encontrado.get().isDisponible());
        assertFalse(encontrado.get().isEliminado());
    }

    @Test
    void guardarIsbnDuplicadoDeLibroRecienCreadoLanzaReglaNegocioException() {
        Libro primero = crearLibroDePrueba("Libro Uno Prueba");
        Libro duplicado = new Libro(0, "Libro Dos Prueba", primero.getIsbn(), AUTOR_SEMILLA, 2021, CAT_NOVELA, true);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> repository.guardar(duplicado));

        assertEquals("Registro ISBN existente.", ex.getMessage());
    }

    @Test
    void guardarIsbnDuplicadoDeSemillaConGuionesLanzaReglaNegocioException() {
        Libro duplicado = new Libro(0, "Duplicado Con Guiones", "978-0307474728", AUTOR_SEMILLA, 1967, CAT_NOVELA, true);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> repository.guardar(duplicado));

        assertEquals("Registro ISBN existente.", ex.getMessage());
    }

    @Test
    void guardarIsbnDuplicadoDeSemillaSinGuionesLanzaReglaNegocioException() {
        Libro duplicado = new Libro(0, "Duplicado Sin Guiones", "9780307474728", AUTOR_SEMILLA, 1967, CAT_NOVELA, true);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class, () -> repository.guardar(duplicado));

        assertEquals("Registro ISBN existente.", ex.getMessage());
    }

    @Test
    void guardarConAutorInexistenteLanzaEntidadNoEncontradaException() {
        Autor inexistente = new Autor("0000-0000-0000-9999", "Autor Fantasma", "N/A");
        Libro libro = new Libro(0, "Libro Huerfano", nuevoIsbn13Unico(), inexistente, 2020, CAT_NOVELA, true);

        EntidadNoEncontradaException ex = assertThrows(
                EntidadNoEncontradaException.class,
                () -> repository.guardar(libro));

        assertEquals("Autor no encontrado.", ex.getMessage());
    }

    @Test
    void buscarPorIsbnEncuentraSemillaConYSinGuiones() {
        Optional<Libro> conGuiones = repository.buscarPorIsbn("978-0307474728");
        Optional<Libro> sinGuiones = repository.buscarPorIsbn("9780307474728");

        assertTrue(conGuiones.isPresent());
        assertTrue(sinGuiones.isPresent());
        assertEquals(conGuiones.get().getId(), sinGuiones.get().getId());
    }

    @Test
    void buscarPorTituloEncuentraCienAniosDeSoledad() {
        List<Libro> resultados = repository.buscar("soledad");

        assertTrue(resultados.stream().anyMatch(l -> l.getId() == 1));
    }

    @Test
    void buscarPorAutorEncuentraCleanCode() {
        List<Libro> resultados = repository.buscar("martin");

        assertTrue(resultados.stream().anyMatch(l -> l.getId() == 3));
    }

    @Test
    void buscarPorIsbnConYSinGuionesEncuentraCleanCode() {
        List<Libro> parcial = repository.buscar("0132350884");
        List<Libro> conGuion = repository.buscar("978-0132350884");

        assertTrue(parcial.stream().anyMatch(l -> l.getId() == 3));
        assertTrue(conGuion.stream().anyMatch(l -> l.getId() == 3));
    }

    @Test
    void buscarNoDistingueMayusculas() {
        List<Libro> resultados = repository.buscar("SOLEDAD");

        assertTrue(resultados.stream().anyMatch(l -> l.getId() == 1));
    }

    @Test
    void buscarConPorcentajeNoActuaComoComodin() {
        List<Libro> resultados = repository.buscar("100%");

        assertTrue(resultados.isEmpty());
    }

    @Test
    void libroDadoDeBajaNoApareceEnBuscarNiListarActivosPeroSiEnBuscarPorId() {
        Libro creado = crearLibroDePrueba("Libro Temporal Para Baja");

        repository.marcarEliminado(creado.getId());

        assertTrue(repository.buscar("Temporal Para Baja").isEmpty());
        assertTrue(repository.listarActivos().stream().noneMatch(l -> l.getId() == creado.getId()));
        Optional<Libro> porId = repository.buscarPorId(creado.getId());
        assertTrue(porId.isPresent());
        assertTrue(porId.get().isEliminado());
    }

    @Test
    void actualizarCambiaTituloAutorYCategoriaSinCambiarIsbn() {
        Libro creado = crearLibroDePrueba("Titulo Inicial Prueba");
        String isbnOriginal = creado.getIsbn();

        creado.setTitulo("Titulo Actualizado Prueba");
        creado.setAutor(AUTOR_MARTIN);
        creado.setCategoria(CAT_CIENCIA);
        creado.setIsbn("978-0000000002"); // no debe sobrescribir el ISBN en BD
        repository.actualizar(creado);

        Libro recargado = repository.buscarPorId(creado.getId()).orElseThrow();
        assertEquals("Titulo Actualizado Prueba", recargado.getTitulo());
        assertEquals("0000-0003-4512-9901", recargado.getAutor().getIdentificador());
        assertEquals(2, recargado.getCategoria().getId());
        assertEquals(isbnOriginal, recargado.getIsbn());
    }

    @Test
    void actualizarIdInexistenteLanzaEntidadNoEncontradaException() {
        Libro inexistente = new Libro(999999, "Inexistente", nuevoIsbn13Unico(), AUTOR_SEMILLA, 2020, CAT_NOVELA, true);

        assertThrows(EntidadNoEncontradaException.class, () -> repository.actualizar(inexistente));
    }

    @Test
    void marcarEliminadoIdInexistenteLanzaEntidadNoEncontradaException() {
        assertThrows(EntidadNoEncontradaException.class, () -> repository.marcarEliminado(999999));
    }
}
