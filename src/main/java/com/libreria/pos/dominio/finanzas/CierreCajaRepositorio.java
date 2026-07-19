package com.libreria.pos.dominio.finanzas;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CierreCajaRepositorio {
    CierreCaja guardar(CierreCaja cierre);
    Optional<CierreCaja> buscarPorFecha(LocalDate fecha);
    List<CierreCaja> listar();
}
