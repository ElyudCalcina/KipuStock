package com.libreria.pos.aplicacion.finanzas;

import java.time.LocalDate;

/** DTO de entrada para generar el cierre de caja (HF.4.1). */
public class CierreRequest {

    private LocalDate fecha;
    private Long usuarioId;

    public CierreRequest() {
        // Constructor vacio requerido por Jackson
    }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
}
