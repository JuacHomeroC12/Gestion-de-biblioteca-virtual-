package com.bibliotecadigital.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Préstamo de un libro a un usuario. El estado coincide con la columna {@code loans.status}:
 * {@code ACTIVE} (vigente), {@code RETURNED} (devuelto a tiempo) u {@code OVERDUE} (cerrado con retraso).
 */
public class Prestamo {

    public static final String ESTADO_ACTIVO = "ACTIVE";
    public static final String ESTADO_DEVUELTO = "RETURNED";
    public static final String ESTADO_CON_RETRASO = "OVERDUE";

    private int idPrestamo;
    private Usuario usuario;
    private Libro libro;
    private LocalDate fechaPrestamo;
    private LocalDate fechaLimiteDevolucion;
    private LocalDate fechaDevolucion;
    private String estado;

    public Prestamo(int idPrestamo, Usuario usuario, Libro libro,
                    LocalDate fechaPrestamo, LocalDate fechaLimiteDevolucion) {
        this.idPrestamo = idPrestamo;
        this.usuario = usuario;
        this.libro = libro;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaLimiteDevolucion = fechaLimiteDevolucion;
        this.fechaDevolucion = null;
        this.estado = ESTADO_ACTIVO;
    }

    public int getIdPrestamo() {
        return idPrestamo;
    }

    public void setIdPrestamo(int idPrestamo) {
        this.idPrestamo = idPrestamo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Libro getLibro() {
        return libro;
    }

    public void setLibro(Libro libro) {
        this.libro = libro;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public LocalDate getFechaLimiteDevolucion() {
        return fechaLimiteDevolucion;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDate fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Cierra el préstamo: registra la fecha de devolución y fija el estado terminal.
     * Si la fecha es posterior a la fecha límite el estado es {@code OVERDUE}; en otro caso, {@code RETURNED}.
     *
     * @param fecha fecha en que se devolvió el libro (no puede ser nula)
     */
    public void finalizarPrestamo(LocalDate fecha) {
        Objects.requireNonNull(fecha, "La fecha de devolución es obligatoria");
        this.fechaDevolucion = fecha;
        this.estado = fecha.isAfter(fechaLimiteDevolucion) ? ESTADO_CON_RETRASO : ESTADO_DEVUELTO;
    }

    @Override
    public String toString() {
        return "Préstamo #" + idPrestamo + " [" + estado + "] libro=" + (libro == null ? "?" : libro.getId())
                + ", usuario=" + (usuario == null ? "?" : usuario.getDocumentoIdentidad())
                + ", vence=" + fechaLimiteDevolucion;
    }
}
