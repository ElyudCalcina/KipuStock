package com.libreria.pos.dominio.finanzas;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Consolidado diario de ingresos: elimina el cuadre manual de caja. */
@Entity
@Table(name = "cierres_caja")
public class CierreCaja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate fecha;

    @Column(name = "total_ventas", nullable = false)
    private int totalVentas;

    @Column(name = "monto_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoTotal;

    @Column(name = "monto_igv", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoIgv;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCierre estado;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    protected CierreCaja() { }

    public CierreCaja(LocalDate fecha, int totalVentas, BigDecimal montoTotal,
                      BigDecimal montoIgv, Long usuarioId) {
        this.fecha = fecha;
        this.totalVentas = totalVentas;
        this.montoTotal = montoTotal;
        this.montoIgv = montoIgv;
        this.usuarioId = usuarioId;
        this.estado = EstadoCierre.ABIERTO;
    }

    public void cerrar() {
        this.estado = EstadoCierre.CERRADO;
    }

    public Long getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public int getTotalVentas() { return totalVentas; }
    public BigDecimal getMontoTotal() { return montoTotal; }
    public BigDecimal getMontoIgv() { return montoIgv; }
    public EstadoCierre getEstado() { return estado; }
    public Long getUsuarioId() { return usuarioId; }
}
