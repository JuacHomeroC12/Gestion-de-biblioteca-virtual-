package com.bibliotecadigital.service;

import com.bibliotecadigital.exception.EntidadNoEncontradaException;
import com.bibliotecadigital.exception.ReglaNegocioException;
import com.bibliotecadigital.exception.ValidacionException;
import com.bibliotecadigital.model.Autor;
import com.bibliotecadigital.model.Categoria;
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

    private static final int LONGITUD_MINIMA_TEXTO = 3;
    private static final Pattern PATRON_IDENTIFICADOR_AUTOR =
            Pattern.compile("^[0-9]{4}-?[0-9]{4}-?[0-9]{4}-?[0-9]{3}[0-9Xx]$");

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

    private int anioActual() {
        return LocalDate.now(reloj).getYear();
    }
}
