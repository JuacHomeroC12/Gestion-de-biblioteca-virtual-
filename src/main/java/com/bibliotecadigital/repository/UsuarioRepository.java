package com.bibliotecadigital.repository;

import com.bibliotecadigital.model.Usuario;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de usuarios prestatarios. */
public interface UsuarioRepository {

    /** Guarda un usuario (RN-03); un documento repetido lanza {@code ReglaNegocioException}. */
    Usuario guardar(Usuario usuario);

    /** Busca un usuario por su documento de identidad. */
    Optional<Usuario> buscarPorDocumento(String documento);

    /** Busca por coincidencia parcial en nombre o documento, sin distinguir mayúsculas. */
    List<Usuario> buscar(String texto);

    /** Lista todos los usuarios. */
    List<Usuario> listar();

    /** Habilita o inhabilita al usuario (RN-04). */
    void actualizarEstado(String documento, boolean activo);
}
