package com.libreria.pos.dominio.ventas;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Comprobante de pago emitido a partir de una venta confirmada. */
@Entity
@Table(name = "comprobantes")
public class Comprobante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "venta_id", nullable = false, unique = true)
    private Long ventaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoComprobante tipo;

    @Column(nullable = false)
    private String serie;

    @Column(nullable = false)
    private Long numero;

    @Column(name = "ruc_cliente")
    private String rucCliente;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision;

    protected Comprobante() { }

    public Comprobante(Long ventaId, TipoComprobante tipo, String serie,
                       Long numero, String rucCliente) {
        this.ventaId = ventaId;
        this.tipo = tipo;
        this.serie = serie;
        this.numero = numero;
        this.rucCliente = rucCliente;
        this.fechaEmision = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getVentaId() { return ventaId; }
    public TipoComprobante getTipo() { return tipo; }
    public String getSerie() { return serie; }
    public Long getNumero() { return numero; }
    public String getRucCliente() { return rucCliente; }
    public LocalDateTime getFechaEmision() { return fechaEmision; }
}
