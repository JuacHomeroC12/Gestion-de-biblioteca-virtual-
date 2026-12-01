package com.bibliotecadigital.repository;

import com.bibliotecadigital.model.Categoria;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de categorías (catálogo maestro pre-sembrado, RS-05). */
public interface CategoriaRepository {

    /** Busca una categoría por su identificador. */
    Optional<Categoria> buscarPorId(int id);

    /** Lista todas las categorías. */
    List<Categoria> listar();
}
