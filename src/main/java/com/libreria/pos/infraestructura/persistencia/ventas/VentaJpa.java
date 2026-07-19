package com.libreria.pos.infraestructura.persistencia.ventas;

import com.libreria.pos.dominio.ventas.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface VentaJpa extends JpaRepository<Venta, Long> {
    List<Venta> findByFechaBetween(LocalDateTime inicio, LocalDateTime fin);
}
