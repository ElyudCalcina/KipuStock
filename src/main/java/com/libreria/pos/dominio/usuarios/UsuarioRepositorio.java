package com.libreria.pos.dominio.usuarios;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepositorio {
    Usuario guardar(Usuario usuario);
    Optional<Usuario> buscarPorId(Long id);
    Optional<Usuario> buscarPorUsername(String username);
    List<Usuario> listar();
    void eliminar(Long id);
}
