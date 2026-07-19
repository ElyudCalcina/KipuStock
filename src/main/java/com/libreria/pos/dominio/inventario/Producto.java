package com.libreria.pos.dominio.inventario;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** Entidad raiz del modulo Inventario. */
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "stock_actual", nullable = false)
    private int stockActual;

    @Column(name = "stock_minimo", nullable = false)
    private int stockMinimo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    protected Producto() { } // requerido por JPA

    public Producto(String nombre, String codigo, BigDecimal precio,
                    int stockActual, int stockMinimo, Categoria categoria) {
        this.nombre = nombre;
        this.codigo = codigo;
        this.precio = precio;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
        this.categoria = categoria;
    }

    // ----- Logica de dominio -----

    /** Suma (entrada) o resta (salida, cantidad negativa) unidades del stock. */
    public void actualizarStock(int cantidad) {
        int nuevoStock = this.stockActual + cantidad;
        if (nuevoStock < 0) {
            throw new IllegalArgumentException(
                "Stock insuficiente para el producto: " + nombre);
        }
        this.stockActual = nuevoStock;
    }

    public boolean verificarDisponibilidad(int cantidad) {
        return this.stockActual >= cantidad;
    }

    public boolean estaEnStockBajo() {
        return this.stockActual <= this.stockMinimo;
    }

    // ----- Getters / Setters -----
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public int getStockActual() { return stockActual; }
    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
}
