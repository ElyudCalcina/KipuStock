package com.libreria.pos.aplicacion.ventas;

import com.libreria.pos.dominio.inventario.Producto;
import com.libreria.pos.dominio.inventario.ProductoRepositorio;
import com.libreria.pos.dominio.ventas.Comprobante;
import com.libreria.pos.dominio.ventas.ComprobanteRepositorio;
import com.libreria.pos.dominio.ventas.EstadoVenta;
import com.libreria.pos.dominio.ventas.ItemVenta;
import com.libreria.pos.dominio.ventas.TipoComprobante;
import com.libreria.pos.dominio.ventas.Venta;
import com.libreria.pos.dominio.ventas.VentaRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class VentaServicioImpl implements VentaServicio {

    private static final String SERIE_BOLETA = "B001";
    private static final String SERIE_FACTURA = "F001";
    private static final String SERIE_TICKET = "T001";
    private static final String VENTA_NO_ENCONTRADA = "Venta no encontrada: ";

    private final VentaRepositorio ventaRepositorio;
    private final ComprobanteRepositorio comprobanteRepositorio;
    private final ProductoRepositorio productoRepositorio;

    public VentaServicioImpl(VentaRepositorio ventaRepositorio,
                             ComprobanteRepositorio comprobanteRepositorio,
                             ProductoRepositorio productoRepositorio) {
        this.ventaRepositorio = ventaRepositorio;
        this.comprobanteRepositorio = comprobanteRepositorio;
        this.productoRepositorio = productoRepositorio;
    }

    @Override
    public Venta registrarVenta(Long cajeroId, List<ItemVentaRequest> items, String metodoPago) {
        validarItemsNoVacios(items);
        Venta venta = new Venta(cajeroId, metodoPago);
        items.forEach(item -> agregarItemAVenta(venta, item));
        venta.confirmar();
        return ventaRepositorio.guardar(venta);
    }

    private void validarItemsNoVacios(List<ItemVentaRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("La venta debe tener al menos un item");
        }
    }

    private void agregarItemAVenta(Venta venta, ItemVentaRequest item) {
        Producto producto = obtenerProductoDisponible(item.getProductoId(), item.getCantidad());
        descontarStock(producto, item.getCantidad());
        venta.agregarItem(producto.getId(), producto.getNombre(),
                item.getCantidad(), producto.getPrecio());
    }

    private Producto obtenerProductoDisponible(Long productoId, int cantidad) {
        Producto producto = productoRepositorio.buscarPorId(productoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Producto no encontrado: " + productoId));
        if (!producto.verificarDisponibilidad(cantidad)) {
            throw new IllegalStateException("Stock insuficiente para: " + producto.getNombre());
        }
        return producto;
    }

    private void descontarStock(Producto producto, int cantidad) {
        producto.actualizarStock(-cantidad);
        productoRepositorio.guardar(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public Venta buscarPorId(Long ventaId) {
        return ventaRepositorio.buscarPorId(ventaId)
                .orElseThrow(() -> new IllegalArgumentException(VENTA_NO_ENCONTRADA + ventaId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Venta> listarVentas() {
        return ventaRepositorio.listar();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Venta> listarVentasPorFecha(LocalDate fecha) {
        return ventaRepositorio.listarPorFecha(fecha);
    }

    @Override
    public Venta anularVenta(Long ventaId) {
        Venta venta = ventaRepositorio.buscarPorId(ventaId)
                .orElseThrow(() -> new IllegalArgumentException(VENTA_NO_ENCONTRADA + ventaId));
        venta.getItems().forEach(this::reponerStockDeItem);
        venta.anular();
        return ventaRepositorio.guardar(venta);
    }

    private void reponerStockDeItem(ItemVenta item) {
        productoRepositorio.buscarPorId(item.getProductoId()).ifPresent(producto -> {
            producto.actualizarStock(item.getCantidad());
            productoRepositorio.guardar(producto);
        });
    }

    @Override
    public Comprobante emitirComprobante(Long ventaId, TipoComprobante tipo, String rucCliente) {
        Venta venta = ventaRepositorio.buscarPorId(ventaId)
                .orElseThrow(() -> new IllegalArgumentException(VENTA_NO_ENCONTRADA + ventaId));
        validarVentaConfirmada(venta);
        String serie = obtenerSerie(tipo);
        long numero = comprobanteRepositorio.contar() + 1;
        return comprobanteRepositorio.guardar(
                new Comprobante(ventaId, tipo, serie, numero, rucCliente));
    }

    private void validarVentaConfirmada(Venta venta) {
        if (venta.getEstado() != EstadoVenta.CONFIRMADA) {
            throw new IllegalStateException("Solo se emiten comprobantes de ventas confirmadas");
        }
    }

    private String obtenerSerie(TipoComprobante tipo) {
        return switch (tipo) {
            case BOLETA -> SERIE_BOLETA;
            case FACTURA -> SERIE_FACTURA;
            default -> SERIE_TICKET;
        };
    }
}