package com.libreria.pos.infraestructura.persistencia.usuarios;

import com.libreria.pos.dominio.usuarios.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioJpa extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
}
