package com.bibliotecadigital.service;

import com.bibliotecadigital.exception.EntidadNoEncontradaException;
import com.bibliotecadigital.exception.ReglaNegocioException;
import com.bibliotecadigital.exception.ValidacionException;
import com.bibliotecadigital.model.Libro;
import com.bibliotecadigital.model.Prestamo;
import com.bibliotecadigital.model.Usuario;
import com.bibliotecadigital.repository.LibroRepository;
import com.bibliotecadigital.repository.PrestamoRepository;
import com.bibliotecadigital.repository.UsuarioRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Reglas de negocio de préstamos y devoluciones.
 * La fecha de hoy sale del {@link Clock} inyectado para poder probar plazos y retrasos sin esperar días reales.
 */
public class PrestamoService {

    /** Máximo de días que puede durar un préstamo (la interfaz sugiere 14). */
    public static final int MAX_DIAS_PRESTAMO = 30;

    static final String MSG_CAMPO_OBLIGATORIO = "Campo obligatorio. Diligencie la información requerida.";
    static final String MSG_PLAZO_INVALIDO = "Plazo inválido: ingrese entre 1 y " + MAX_DIAS_PRESTAMO + " días.";
    static final String MSG_USUARIO_NO_ENCONTRADO = "Usuario no encontrado.";
    static final String MSG_USUARIO_INACTIVO = "Usuario no habilitado para préstamos. Estado actual: INACTIVO.";
    static final String MSG_LIBRO_NO_ENCONTRADO = "Libro no encontrado.";
    static final String MSG_SIN_PRESTAMO_ACTIVO = "No existe un préstamo activo para este libro.";
    static final String MSG_LIBRO_PRESTADO =
            "El libro seleccionado no cuenta con existencias disponibles para préstamo.";

    private static final int DIAS_MINIMOS_PRESTAMO = 1;

    private final PrestamoRepository prestamos;
    private final LibroRepository libros;
    private final UsuarioRepository usuarios;
    private final Clock reloj;

    public PrestamoService(PrestamoRepository prestamos, LibroRepository libros,
                           UsuarioRepository usuarios, Clock reloj) {
        this.prestamos = Objects.requireNonNull(prestamos, "prestamos");
        this.libros = Objects.requireNonNull(libros, "libros");
        this.usuarios = Objects.requireNonNull(usuarios, "usuarios");
        this.reloj = Objects.requireNonNull(reloj, "reloj");
    }

    /**
     * Presta un libro a un usuario. Las validaciones se hacen en este orden:
     * plazo, usuario existente, usuario activo (RN-04), libro existente y no eliminado, libro disponible.
     * Que el préstamo y el cambio de disponibilidad ocurran juntos lo garantiza el repositorio.
     */
    public Prestamo realizarPrestamo(int idLibro, String documentoUsuario, int dias) {
        validarDias(dias);
        Usuario usuario = buscarUsuarioHabilitado(documentoUsuario);
        Libro libro = buscarLibroDisponible(idLibro);

        LocalDate hoy = LocalDate.now(reloj);
        Prestamo nuevo = new Prestamo(0, usuario, libro, hoy, hoy.plusDays(dias));
        return prestamos.registrar(nuevo);
    }

    /**
     * Cierra un préstamo activo por su id. Devuelve el préstamo ya cerrado: la interfaz mira su
     * {@code estado} ({@code RETURNED} o {@code OVERDUE}) para decir si fue a tiempo o con retraso.
     */
    public Prestamo registrarDevolucion(int idPrestamo) {
        Prestamo prestamo = prestamos.buscarPorId(idPrestamo)
                .filter(encontrado -> Prestamo.ESTADO_ACTIVO.equals(encontrado.getEstado()))
                .orElseThrow(() -> new EntidadNoEncontradaException(MSG_SIN_PRESTAMO_ACTIVO));
        return cerrar(prestamo);
    }

    /** Igual que {@link #registrarDevolucion(int)}, pero buscando el préstamo activo por el id del libro (HU-06). */
    public Prestamo registrarDevolucionPorLibro(int idLibro) {
        Prestamo prestamo = prestamos.buscarActivoPorLibro(idLibro)
                .orElseThrow(() -> new EntidadNoEncontradaException(MSG_SIN_PRESTAMO_ACTIVO));
        return cerrar(prestamo);
    }

    public Optional<Prestamo> buscarPrestamoActivoPorLibro(int idLibro) {
        return prestamos.buscarActivoPorLibro(idLibro);
    }

    public List<Prestamo> obtenerPrestamosActivos() {
        return prestamos.listarActivos();
    }

    /** Préstamos activos cuya fecha límite ya pasó. No se guardan en la BD: se calculan al consultar. */
    public List<Prestamo> obtenerPrestamosVencidos() {
        return prestamos.listarActivos().stream().filter(this::estaVencido).toList();
    }

    /** Un préstamo está vencido si sigue activo y su fecha límite es anterior a hoy. */
    public boolean estaVencido(Prestamo prestamo) {
        Objects.requireNonNull(prestamo, "prestamo");
        return Prestamo.ESTADO_ACTIVO.equals(prestamo.getEstado())
                && prestamo.getFechaLimiteDevolucion().isBefore(LocalDate.now(reloj));
    }

    // ---------------------------------------------------------------- utilidades

    /** Fija la fecha de devolución de hoy, calcula el estado final y deja que el repositorio lo guarde junto. */
    private Prestamo cerrar(Prestamo prestamo) {
        prestamo.finalizarPrestamo(LocalDate.now(reloj));
        prestamos.registrarDevolucion(prestamo);
        return prestamo;
    }

    private static void validarDias(int dias) {
        if (dias < DIAS_MINIMOS_PRESTAMO || dias > MAX_DIAS_PRESTAMO) {
            throw new ValidacionException(MSG_PLAZO_INVALIDO);
        }
    }

    private Usuario buscarUsuarioHabilitado(String documento) {
        String limpio = documento == null ? "" : documento.trim();
        if (limpio.isEmpty()) {
            throw new ValidacionException(MSG_CAMPO_OBLIGATORIO);
        }
        Usuario usuario = usuarios.buscarPorDocumento(limpio)
                .orElseThrow(() -> new EntidadNoEncontradaException(MSG_USUARIO_NO_ENCONTRADO));
        if (!usuario.isActivo()) {
            throw new ReglaNegocioException(MSG_USUARIO_INACTIVO);
        }
        return usuario;
    }

    private Libro buscarLibroDisponible(int idLibro) {
        Libro libro = libros.buscarPorId(idLibro)
                .filter(encontrado -> !encontrado.isEliminado())
                .orElseThrow(() -> new EntidadNoEncontradaException(MSG_LIBRO_NO_ENCONTRADO));
        if (!libro.isDisponible()) {
            throw new ReglaNegocioException(MSG_LIBRO_PRESTADO);
        }
        return libro;
    }
}
