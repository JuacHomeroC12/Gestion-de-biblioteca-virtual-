package com.bibliotecadigital.service;

import com.bibliotecadigital.exception.EntidadNoEncontradaException;
import com.bibliotecadigital.exception.ReglaNegocioException;
import com.bibliotecadigital.exception.ValidacionException;
import com.bibliotecadigital.model.Autor;
import com.bibliotecadigital.model.Categoria;
import com.bibliotecadigital.model.Libro;
import com.bibliotecadigital.repository.AutorRepository;
import com.bibliotecadigital.repository.CategoriaRepository;
import com.bibliotecadigital.repository.LibroRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Reglas de negocio del catálogo: autores, libros y categorías.
 * No imprime ni lee de la consola: lanza las excepciones del paquete {@code exception}
 * y la capa de interfaz muestra su mensaje.
 */
public class CatalogoService {

    static final String MSG_CAMPO_OBLIGATORIO = "Campo obligatorio. Diligencie la información requerida.";
    static final String MSG_AUTOR_DUPLICADO = "Este identificador ya se encuentra registrado para otro autor.";
    static final String MSG_AUTOR_NO_ENCONTRADO = "Autor no encontrado.";
    static final String MSG_CATEGORIA_NO_ENCONTRADA = "Categoría no encontrada.";
    static final String MSG_LIBRO_NO_ENCONTRADO = "Libro no encontrado.";
    static final String MSG_BAJA_CON_PRESTAMO = "No se puede eliminar un libro que tiene un préstamo activo.";
    static final String MSG_ISBN_DUPLICADO = "Registro ISBN existente.";
    static final String MSG_ISBN_INVALIDO = "ISBN inválido: use ISBN-10 o ISBN-13.";

    private static final int LONGITUD_MINIMA_TEXTO = 3;
    private static final int ANIO_MINIMO = 1000;
    private static final Pattern PATRON_IDENTIFICADOR_AUTOR =
            Pattern.compile("^[0-9]{4}-?[0-9]{4}-?[0-9]{4}-?[0-9]{3}[0-9Xx]$");
    private static final Pattern PATRON_ISBN = Pattern.compile("^([0-9]{9}[0-9X]|[0-9]{13})$");

    private final LibroRepository libros;
    private final AutorRepository autores;
    private final CategoriaRepository categorias;
    private final Clock reloj;

    public CatalogoService(LibroRepository libros, AutorRepository autores, CategoriaRepository categorias) {
        this(libros, autores, categorias, Clock.systemDefaultZone());
    }

    /** Constructor con reloj propio, para probar la validación del año sin depender de la fecha real. */
    public CatalogoService(LibroRepository libros, AutorRepository autores,
                           CategoriaRepository categorias, Clock reloj) {
        this.libros = Objects.requireNonNull(libros, "libros");
        this.autores = Objects.requireNonNull(autores, "autores");
        this.categorias = Objects.requireNonNull(categorias, "categorias");
        this.reloj = Objects.requireNonNull(reloj, "reloj");
    }

    // ------------------------------------------------------------------ autores

    /** Registra un autor nuevo (RN-02: el identificador no puede repetirse). */
    public Autor registrarAutor(Autor autor) {
        if (autor == null) {
            throw new ValidacionException(MSG_CAMPO_OBLIGATORIO);
        }
        String identificador = exigirTexto(autor.getIdentificador());
        if (!PATRON_IDENTIFICADOR_AUTOR.matcher(identificador).matches()) {
            throw new ValidacionException(
                    "Identificador de autor inválido: use ISNI u ORCID (16 caracteres; el último puede ser X).");
        }
        String nombre = exigirTextoMinimo(autor.getNombre(), "Nombre del autor");
        String nacionalidad = exigirTexto(autor.getNacionalidad());

        if (autores.buscarPorIdentificador(identificador).isPresent()) {
            throw new ReglaNegocioException(MSG_AUTOR_DUPLICADO);
        }
        try {
            return autores.guardar(new Autor(identificador, nombre, nacionalidad));
        } catch (ReglaNegocioException e) {
            // Otro proceso pudo registrarlo entre la consulta y el guardado.
            throw new ReglaNegocioException(MSG_AUTOR_DUPLICADO, e);
        }
    }

    public List<Autor> listarAutores() {
        return autores.listar();
    }

    public List<Autor> buscarAutores(String texto) {
        return autores.buscarPorNombre(exigirTexto(texto));
    }

    public Autor buscarAutorPorIdentificador(String identificador) {
        return autores.buscarPorIdentificador(exigirTexto(identificador))
                .orElseThrow(() -> new EntidadNoEncontradaException(MSG_AUTOR_NO_ENCONTRADO));
    }

    // ------------------------------------------------------------------- libros

    /**
     * Registra un libro nuevo. Valida título, ISBN y año; exige que el autor y la categoría
     * ya existan y que el ISBN no esté repetido (RN-01). El libro nace disponible y no eliminado.
     */
    public Libro registrarLibro(Libro libro) {
        if (libro == null) {
            throw new ValidacionException(MSG_CAMPO_OBLIGATORIO);
        }
        String titulo = exigirTextoMinimo(libro.getTitulo(), "Título");
        String isbn = normalizarIsbn(libro.getIsbn());
        int anio = validarAnio(libro.getAnioPublicacion());
        Autor autor = buscarAutorExistente(libro.getAutor());
        Categoria categoria = buscarCategoriaExistente(libro.getCategoria());

        if (libros.buscarPorIsbn(isbn).isPresent()) {
            throw new ReglaNegocioException(MSG_ISBN_DUPLICADO);
        }
        try {
            return libros.guardar(new Libro(0, titulo, isbn, autor, anio, categoria, true));
        } catch (ReglaNegocioException e) {
            // Otro proceso pudo registrar el mismo ISBN entre la consulta y el guardado.
            throw new ReglaNegocioException(MSG_ISBN_DUPLICADO, e);
        }
    }

    /** Busca un libro activo por su id; si no existe o está dado de baja, lanza no encontrado. */
    public Libro buscarPorId(int id) {
        return libros.buscarPorId(id)
                .filter(libro -> !libro.isEliminado())
                .orElseThrow(() -> new EntidadNoEncontradaException(MSG_LIBRO_NO_ENCONTRADO));
    }

    /** Busca por ISBN con o sin guiones: {@code 978-0307474728} y {@code 9780307474728} son el mismo. */
    public Libro buscarPorIsbn(String isbn) {
        return libros.buscarPorIsbn(limpiarIsbn(isbn))
                .filter(libro -> !libro.isEliminado())
                .orElseThrow(() -> new EntidadNoEncontradaException(MSG_LIBRO_NO_ENCONTRADO));
    }

    /** Busca por título, nombre de autor o ISBN. El texto vacío no se acepta. */
    public List<Libro> buscar(String texto) {
        return libros.buscar(exigirTexto(texto));
    }

    /**
     * Cambia título, autor y/o categoría de un libro. Un valor {@code null} significa "no cambiar".
     * El id, el ISBN, el año y la disponibilidad nunca se modifican por esta vía.
     */
    public Libro modificarLibro(int id, String nuevoTitulo, Autor nuevoAutor, Categoria nuevaCategoria) {
        Libro actual = buscarPorId(id);
        String titulo = nuevoTitulo == null ? actual.getTitulo() : exigirTextoMinimo(nuevoTitulo, "Título");
        Autor autor = nuevoAutor == null ? actual.getAutor() : buscarAutorExistente(nuevoAutor);
        Categoria categoria = nuevaCategoria == null
                ? actual.getCategoria() : buscarCategoriaExistente(nuevaCategoria);

        Libro actualizado = new Libro(actual.getId(), titulo, actual.getIsbn(), autor,
                actual.getAnioPublicacion(), categoria, actual.isDisponible());
        libros.actualizar(actualizado);
        return actualizado;
    }

    /** Baja lógica (RN-05): solo se permite si el libro está disponible, es decir, sin préstamo activo. */
    public void eliminarLibro(int id) {
        Libro libro = buscarPorId(id);
        if (!libro.isDisponible()) {
            throw new ReglaNegocioException(MSG_BAJA_CON_PRESTAMO);
        }
        libros.marcarEliminado(libro.getId());
    }

    public boolean consultarDisponibilidad(int id) {
        return buscarPorId(id).isDisponible();
    }

    /** Todos los libros activos (no dados de baja), estén prestados o no. */
    public List<Libro> obtenerListadoGeneral() {
        return libros.listarActivos();
    }

    public List<Libro> obtenerLibrosDisponibles() {
        return libros.listarActivos().stream().filter(Libro::isDisponible).toList();
    }

    public List<Libro> obtenerLibrosPrestados() {
        return libros.listarActivos().stream().filter(libro -> !libro.isDisponible()).toList();
    }

    // --------------------------------------------------------------- categorías

    public List<Categoria> listarCategorias() {
        return categorias.listar();
    }

    public Categoria buscarCategoria(int id) {
        return categorias.buscarPorId(id)
                .orElseThrow(() -> new EntidadNoEncontradaException(MSG_CATEGORIA_NO_ENCONTRADA));
    }

    // ---------------------------------------------------------------- utilidades

    /** Quita espacios sobrantes; si queda vacío lanza "Campo obligatorio". */
    private static String exigirTexto(String valor) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            throw new ValidacionException(MSG_CAMPO_OBLIGATORIO);
        }
        return limpio;
    }

    /** Igual que {@link #exigirTexto} y además exige el mínimo de caracteres de la regla 3.5. */
    private static String exigirTextoMinimo(String valor, String etiqueta) {
        String limpio = exigirTexto(valor);
        if (limpio.length() < LONGITUD_MINIMA_TEXTO) {
            throw new ValidacionException(
                    etiqueta + " inválido: debe tener al menos " + LONGITUD_MINIMA_TEXTO + " caracteres.");
        }
        return limpio;
    }

    /**
     * Quita guiones y espacios del ISBN, lo pasa a mayúsculas y comprueba el formato
     * (ISBN-10 o ISBN-13). El libro se guarda con este valor normalizado.
     */
    private static String normalizarIsbn(String isbn) {
        String normalizado = limpiarIsbn(isbn);
        if (!PATRON_ISBN.matcher(normalizado).matches()) {
            throw new ValidacionException(MSG_ISBN_INVALIDO);
        }
        return normalizado;
    }

    /** Quita guiones y espacios y pasa a mayúsculas, sin comprobar el formato (sirve para buscar). */
    private static String limpiarIsbn(String isbn) {
        return exigirTexto(isbn).replaceAll("[-\\s]", "").toUpperCase();
    }

    private int validarAnio(int anio) {
        int actual = LocalDate.now(reloj).getYear();
        if (anio < ANIO_MINIMO || anio > actual) {
            throw new ValidacionException(
                    "Año de publicación inválido: debe estar entre " + ANIO_MINIMO + " y " + actual + ".");
        }
        return anio;
    }

    /** Devuelve el autor guardado que corresponde al indicado; si no existe, lanza no encontrado. */
    private Autor buscarAutorExistente(Autor autor) {
        if (autor == null) {
            throw new ValidacionException(MSG_CAMPO_OBLIGATORIO);
        }
        return buscarAutorPorIdentificador(autor.getIdentificador());
    }

    private Categoria buscarCategoriaExistente(Categoria categoria) {
        if (categoria == null) {
            throw new ValidacionException(MSG_CAMPO_OBLIGATORIO);
        }
        return buscarCategoria(categoria.getId());
    }
}
