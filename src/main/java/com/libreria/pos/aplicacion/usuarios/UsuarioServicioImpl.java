package com.libreria.pos.aplicacion.usuarios;

import com.libreria.pos.dominio.usuarios.Rol;
import com.libreria.pos.dominio.usuarios.Usuario;
import com.libreria.pos.dominio.usuarios.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class UsuarioServicioImpl implements UsuarioServicio {

    private final UsuarioRepositorio usuarioRepositorio;

    public UsuarioServicioImpl(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Override
    public Usuario registrarUsuario(String nombre, String username, String password, Rol rol) {
        usuarioRepositorio.buscarPorUsername(username).ifPresent(u -> {
            throw new IllegalArgumentException("El username ya existe: " + username);
        });
        return usuarioRepositorio.guardar(new Usuario(nombre, username, password, rol));
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario autenticar(String username, String password) {
        Usuario usuario = usuarioRepositorio.buscarPorUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Credenciales invalidas"));
        if (!usuario.verificarCredenciales(password)) {
            throw new IllegalArgumentException("Credenciales invalidas");
        }
        return usuario;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listarUsuarios() {
        return usuarioRepositorio.listar();
    }

    @Override
    public void desactivarUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepositorio.buscarPorId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        usuario.setActivo(false);
        usuarioRepositorio.guardar(usuario);
    }
}
