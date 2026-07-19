package com.libreria.pos.infraestructura.persistencia.finanzas;

import com.libreria.pos.dominio.finanzas.CierreCaja;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface CierreCajaJpa extends JpaRepository<CierreCaja, Long> {
    Optional<CierreCaja> findByFecha(LocalDate fecha);
}
