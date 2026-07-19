package com.libreria.pos.infraestructura.persistencia.ventas;

import com.libreria.pos.dominio.ventas.Comprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ComprobanteJpa extends JpaRepository<Comprobante, Long> {
    Optional<Comprobante> findByVentaId(Long ventaId);
}
