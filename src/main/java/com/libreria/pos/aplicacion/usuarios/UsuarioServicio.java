package com.libreria.pos.aplicacion.usuarios;

import com.libreria.pos.dominio.usuarios.Rol;
import com.libreria.pos.dominio.usuarios.Usuario;
import java.util.List;

/** Casos de uso del modulo Usuarios. */
public interface UsuarioServicio {

    /** HF.6.2: Registrar cajeros y personal */
    Usuario registrarUsuario(String nombre, String username, String password, Rol rol);

    /** HF.6.1: Iniciar sesion segun rol */
    Usuario autenticar(String username, String password);

    List<Usuario> listarUsuarios();

    void desactivarUsuario(Long usuarioId);
}
