package com.libreria.pos.aplicacion.ventas;

import com.libreria.pos.dominio.ventas.Comprobante;
import com.libreria.pos.dominio.ventas.TipoComprobante;
import com.libreria.pos.dominio.ventas.Venta;
import java.time.LocalDate;
import java.util.List;

/** Casos de uso del modulo Ventas (POS). */
public interface VentaServicio {

    /** HF.1.1: Registrar venta con multiples productos (descuenta stock) */
    Venta registrarVenta(Long cajeroId, List<ItemVentaRequest> items, String metodoPago);

    Venta buscarPorId(Long ventaId);

    List<Venta> listarVentas();

    List<Venta> listarVentasPorFecha(LocalDate fecha);

    /** HF.1.4: Anular venta (repone stock) */
    Venta anularVenta(Long ventaId);

    /** HF.3.1: Emitir boleta o ticket con IGV */
    Comprobante emitirComprobante(Long ventaId, TipoComprobante tipo, String rucCliente);
}
