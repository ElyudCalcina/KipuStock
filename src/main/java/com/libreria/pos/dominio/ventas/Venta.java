package com.libreria.pos.dominio.ventas;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Agregado raiz del modulo Ventas. */
@Entity
@Table(name = "ventas")
public class Venta {

    /** IGV vigente en Peru: 18% */
    public static final BigDecimal TASA_IGV = new BigDecimal("0.18");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoVenta estado;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal igv;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "metodo_pago", nullable = false)
    private String metodoPago;

    /** Referencia por id al cajero (modulo usuarios) para mantener los modulos desacoplados. */
    @Column(name = "cajero_id", nullable = false)
    private Long cajeroId;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemVenta> items = new ArrayList<>();

    protected Venta() { }

    public Venta(Long cajeroId, String metodoPago) {
        this.cajeroId = cajeroId;
        this.metodoPago = metodoPago;
        this.fecha = LocalDateTime.now();
        this.estado = EstadoVenta.PENDIENTE;
        this.subtotal = BigDecimal.ZERO;
        this.igv = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
    }

    // ----- Logica de dominio -----

    public void agregarItem(Long productoId, String nombreProducto,
                            int cantidad, BigDecimal precioUnitario) {
        ItemVenta item = new ItemVenta(this, productoId, nombreProducto, cantidad, precioUnitario);
        this.items.add(item);
        calcularTotales();
    }

    /** El precio incluye IGV: total = suma de items; subtotal = total / 1.18 */
    public void calcularTotales() {
        this.total = items.stream()
                .map(ItemVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.subtotal = total.divide(BigDecimal.ONE.add(TASA_IGV), 2, RoundingMode.HALF_UP);
        this.igv = total.subtract(subtotal);
    }

    public void confirmar() {
        if (items.isEmpty()) {
            throw new IllegalStateException("No se puede confirmar una venta sin items");
        }
        this.estado = EstadoVenta.CONFIRMADA;
    }

    public void anular() {
        this.estado = EstadoVenta.ANULADA;
    }

    // ----- Getters -----
    public Long getId() { return id; }
    public LocalDateTime getFecha() { return fecha; }
    public EstadoVenta getEstado() { return estado; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getIgv() { return igv; }
    public BigDecimal getTotal() { return total; }
    public String getMetodoPago() { return metodoPago; }
    public Long getCajeroId() { return cajeroId; }
    public List<ItemVenta> getItems() { return items; }
}
