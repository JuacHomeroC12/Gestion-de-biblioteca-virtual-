package com.bibliotecadigital.repository;

import com.bibliotecadigital.model.Prestamo;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de préstamos. Los préstamos devueltos vienen completos (con su libro y su usuario).
 * Las operaciones que cambian la disponibilidad del libro son atómicas (una sola transacción).
 */
public interface PrestamoRepository {

    /** Registra el préstamo y marca el libro como no disponible, todo en una transacción. */
    Prestamo registrar(Prestamo prestamo);

    /** Busca un préstamo por su id. */
    Optional<Prestamo> buscarPorId(int idPrestamo);

    /** Busca el préstamo con estado {@code ACTIVE} de un libro. */
    Optional<Prestamo> buscarActivoPorLibro(int idLibro);

    /** Lista los préstamos con estado {@code ACTIVE}. */
    List<Prestamo> listarActivos();

    /** Guarda la devolución (fecha y estado) y marca el libro como disponible, todo en una transacción. */
    void registrarDevolucion(Prestamo prestamo);
}
