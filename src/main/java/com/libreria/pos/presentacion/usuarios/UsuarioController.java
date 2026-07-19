package com.libreria.pos.presentacion.usuarios;

import com.libreria.pos.aplicacion.usuarios.UsuarioServicio;
import com.libreria.pos.dominio.usuarios.Rol;
import com.libreria.pos.dominio.usuarios.Usuario;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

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
    public Usuario registrar(@RequestBody Map<String, String> body) {
        return usuarioServicio.registrarUsuario(
                body.get("nombre"),
                body.get("username"),
                body.get("password"),
                Rol.valueOf(body.getOrDefault("rol", "CAJERO")));
    }

    /** HF.6.1: Iniciar sesion segun rol */
    @PostMapping("/login")
    public Usuario login(@RequestBody Map<String, String> body) {
        return usuarioServicio.autenticar(body.get("username"), body.get("password"));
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
