package com.bibliotecadigital.repository;

import com.bibliotecadigital.model.Autor;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de autores. Las listas devueltas nunca son {@code null}. */
public interface AutorRepository {

    /** Guarda un autor (RN-02); si el identificador ya existe lanza {@code ReglaNegocioException}. */
    Autor guardar(Autor autor);

    /** Busca un autor por su identificador ISNI/ORCID. */
    Optional<Autor> buscarPorIdentificador(String identificador);

    /** Busca autores cuyo nombre contenga el texto, sin distinguir mayúsculas. */
    List<Autor> buscarPorNombre(String texto);

    /** Lista todos los autores. */
    List<Autor> listar();
}
