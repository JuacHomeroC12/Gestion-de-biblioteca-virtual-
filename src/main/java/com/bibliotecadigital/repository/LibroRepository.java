package com.bibliotecadigital.repository;

import com.bibliotecadigital.model.Libro;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de libros. Los libros devueltos vienen completos (con su autor y su categoría).
 * La disponibilidad solo cambia mediante {@link PrestamoRepository}.
 */
public interface LibroRepository {

    /** Guarda un libro nuevo (RN-01) y lo devuelve con su id; un ISBN repetido lanza {@code ReglaNegocioException}. */
    Libro guardar(Libro libro);

    /** Busca por id, incluyendo los dados de baja (el servicio decide qué hacer con ellos). */
    Optional<Libro> buscarPorId(int id);

    /** Busca por ISBN ignorando guiones y espacios. */
    Optional<Libro> buscarPorIsbn(String isbn);

    /** Busca por coincidencia parcial en título, nombre del autor o ISBN; excluye los dados de baja. */
    List<Libro> buscar(String texto);

    /** Lista los libros que no están dados de baja. */
    List<Libro> listarActivos();

    /** Actualiza título, autor y categoría; el ISBN y el id no cambian. */
    void actualizar(Libro libro);

    /** Baja lógica del libro (RN-05); conserva el historial de préstamos. */
    void marcarEliminado(int id);
}
