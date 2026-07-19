package com.libreria.pos.infraestructura.persistencia.inventario;

import com.libreria.pos.dominio.inventario.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaJpa extends JpaRepository<Categoria, Long> {
}
