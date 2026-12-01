package com.bibliotecadigital.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bibliotecadigital.model.Categoria;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("integracion")
class JdbcCategoriaRepositoryIT {

    private JdbcCategoriaRepository repository;

    @BeforeEach
    void setUp() {
        repository = new JdbcCategoriaRepository();
    }

    @Test
    void listarDevuelveAlMenosLasTresCategoriasSemilla() {
        List<Categoria> categorias = repository.listar();

        assertTrue(categorias.size() >= 3);
    }

    @Test
    void buscarPorIdExistenteDevuelveNovelaYFiccion() {
        Optional<Categoria> categoria = repository.buscarPorId(1);

        assertTrue(categoria.isPresent());
        assertEquals(1, categoria.get().getId());
        assertEquals("Novela y Ficción", categoria.get().getNombre());
    }

    @Test
    void buscarPorIdInexistenteDevuelveVacio() {
        Optional<Categoria> categoria = repository.buscarPorId(9999);

        assertTrue(categoria.isEmpty());
    }
}
