package com.libreria.pos.aplicacion.ventas;

/** DTO de entrada: item que la cajera agrega al carrito. */
public class ItemVentaRequest {

    private Long productoId;
    private int cantidad;

    public ItemVentaRequest() { }

    public ItemVentaRequest(Long productoId, int cantidad) {
        this.productoId = productoId;
        this.cantidad = cantidad;
    }

    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
