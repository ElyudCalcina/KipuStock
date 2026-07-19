package com.libreria.pos.infraestructura.persistencia.inventario;

import com.libreria.pos.dominio.inventario.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

/** Interfaz Spring Data JPA: Hibernate genera las consultas automaticamente. */
public interface ProductoJpa extends JpaRepository<Producto, Long> {

    Optional<Producto> findByCodigo(String codigo);

    @Query("SELECT p FROM Producto p WHERE p.stockActual <= p.stockMinimo")
    List<Producto> findConStockBajo();
}
