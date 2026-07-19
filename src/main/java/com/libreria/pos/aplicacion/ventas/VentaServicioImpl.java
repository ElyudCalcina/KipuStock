package com.libreria.pos.aplicacion.ventas;

import com.libreria.pos.dominio.inventario.Producto;
import com.libreria.pos.dominio.inventario.ProductoRepositorio;
import com.libreria.pos.dominio.ventas.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class VentaServicioImpl implements VentaServicio {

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
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("La venta debe tener al menos un item");
        }
        Venta venta = new Venta(cajeroId, metodoPago);
        for (ItemVentaRequest item : items) {
            Producto producto = productoRepositorio.buscarPorId(item.getProductoId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Producto no encontrado: " + item.getProductoId()));
            if (!producto.verificarDisponibilidad(item.getCantidad())) {
                throw new IllegalStateException("Stock insuficiente para: " + producto.getNombre());
            }
            producto.actualizarStock(-item.getCantidad());   // descuenta stock
            productoRepositorio.guardar(producto);
            venta.agregarItem(producto.getId(), producto.getNombre(),
                    item.getCantidad(), producto.getPrecio());
        }
        venta.confirmar();
        return ventaRepositorio.guardar(venta);
    }

    @Override
    @Transactional(readOnly = true)
    public Venta buscarPorId(Long ventaId) {
        return ventaRepositorio.buscarPorId(ventaId)
                .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada: " + ventaId));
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
        Venta venta = buscarPorId(ventaId);
        venta.getItems().forEach(item ->
                productoRepositorio.buscarPorId(item.getProductoId()).ifPresent(p -> {
                    p.actualizarStock(item.getCantidad());   // repone stock
                    productoRepositorio.guardar(p);
                }));
        venta.anular();
        return ventaRepositorio.guardar(venta);
    }

    @Override
    public Comprobante emitirComprobante(Long ventaId, TipoComprobante tipo, String rucCliente) {
        Venta venta = buscarPorId(ventaId);
        if (venta.getEstado() != EstadoVenta.CONFIRMADA) {
            throw new IllegalStateException("Solo se emiten comprobantes de ventas confirmadas");
        }
        String serie = switch (tipo) {
            case BOLETA -> "B001";
            case FACTURA -> "F001";
            default -> "T001";
        };
        long numero = comprobanteRepositorio.contar() + 1;
        return comprobanteRepositorio.guardar(
                new Comprobante(ventaId, tipo, serie, numero, rucCliente));
    }
}
