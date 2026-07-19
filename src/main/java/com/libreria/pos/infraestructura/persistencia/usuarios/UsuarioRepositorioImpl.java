package com.libreria.pos.infraestructura.persistencia.usuarios;

import com.libreria.pos.dominio.usuarios.Usuario;
import com.libreria.pos.dominio.usuarios.UsuarioRepositorio;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioRepositorioImpl implements UsuarioRepositorio {

    private final UsuarioJpa jpa;

    public UsuarioRepositorioImpl(UsuarioJpa jpa) {
        this.jpa = jpa;
    }

    @Override
    public Usuario guardar(Usuario usuario) { return jpa.save(usuario); }

    @Override
    public Optional<Usuario> buscarPorId(Long id) { return jpa.findById(id); }

    @Override
    public Optional<Usuario> buscarPorUsername(String username) { return jpa.findByUsername(username); }

    @Override
    public List<Usuario> listar() { return jpa.findAll(); }

    @Override
    public void eliminar(Long id) { jpa.deleteById(id); }
}
