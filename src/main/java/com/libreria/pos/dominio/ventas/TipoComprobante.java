package com.libreria.pos.dominio.ventas;

/**
 * Tipo de comprobante de pago. Cada tipo conoce su propia serie.
 *
 * Aplicando OCP: para agregar un nuevo tipo de comprobante basta con
 * anadir una constante aqui; el servicio de ventas no necesita modificarse.
 */
public enum TipoComprobante {

    TICKET("T001"),
    BOLETA("B001"),
    FACTURA("F001");

    private final String serie;

    TipoComprobante(String serie) {
        this.serie = serie;
    }

    public String getSerie() {
        return serie;
    }
}