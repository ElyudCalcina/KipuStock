package com.libreria.pos.presentacion.usuarios;

import com.libreria.pos.aplicacion.usuarios.LoginRequest;
import com.libreria.pos.aplicacion.usuarios.UsuarioRequest;
import com.libreria.pos.aplicacion.usuarios.UsuarioServicio;
import com.libreria.pos.dominio.usuarios.Rol;
import com.libreria.pos.dominio.usuarios.Usuario;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/** API REST del modulo Usuarios. */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioServicio usuarioServicio;

    public UsuarioController(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    /** HF.6.2: Registrar cajeros y personal */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario registrar(@RequestBody UsuarioRequest request) {
        Rol rol = (request.getRol() != null) ? request.getRol() : Rol.CAJERO;
        return usuarioServicio.registrarUsuario(
                request.getNombre(), request.getUsername(), request.getPassword(), rol);
    }

    /** HF.6.1: Iniciar sesion segun rol */
    @PostMapping("/login")
    public Usuario login(@RequestBody LoginRequest request) {
        return usuarioServicio.autenticar(request.getUsername(), request.getPassword());
    }

    @GetMapping
    public List<Usuario> listar() {
        return usuarioServicio.listarUsuarios();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable Long id) {
        usuarioServicio.desactivarUsuario(id);
    }
}
