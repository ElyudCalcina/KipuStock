package com.libreria.pos.aplicacion.finanzas;

import com.libreria.pos.dominio.finanzas.CierreCaja;
import java.time.LocalDate;
import java.util.List;

/** Casos de uso del modulo Finanzas. */
public interface CierreCajaServicio {

    /** HF.4.1: Generar/consultar cierre de caja diario automatico */
    CierreCaja generarCierreDiario(LocalDate fecha, Long usuarioId);

    List<CierreCaja> listarCierres();
}
