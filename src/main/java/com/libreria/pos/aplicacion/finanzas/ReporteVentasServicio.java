package com.libreria.pos.aplicacion.finanzas;

import com.libreria.pos.dominio.ventas.EstadoVenta;
import com.libreria.pos.dominio.ventas.ItemVenta;
import com.libreria.pos.dominio.ventas.Venta;
import com.libreria.pos.dominio.ventas.VentaRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * HF.5.2: Ver productos mas vendidos.
 * Estilo Pipeline: el dato atraviesa una secuencia de transformaciones.
 */
@Service
public class ReporteVentasServicio {

    private final VentaRepositorio ventaRepositorio;

    public ReporteVentasServicio(VentaRepositorio ventaRepositorio) {
        this.ventaRepositorio = ventaRepositorio;
    }

    @Transactional(readOnly = true)
    public List<ProductoVendido> productosMasVendidos(int limite) {
        return ventaRepositorio.listar().stream()
                .filter(venta -> venta.getEstado() == EstadoVenta.CONFIRMADA)
                .flatMap(venta -> venta.getItems().stream())
                .collect(Collectors.groupingBy(
                        ItemVenta::getNombreProducto,
                        Collectors.summingInt(ItemVenta::getCantidad)))
                .entrySet().stream()
                .map(entrada -> new ProductoVendido(entrada.getKey(), entrada.getValue()))
                .sorted(Comparator.comparingInt(ProductoVendido::unidades).reversed())
                .limit(limite)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Integer> unidadesPorMetodoPago() {
        return ventaRepositorio.listar().stream()
                .filter(venta -> venta.getEstado() == EstadoVenta.CONFIRMADA)
                .collect(Collectors.groupingBy(
                        Venta::getMetodoPago,
                        Collectors.summingInt(venta -> venta.getItems().stream()
                                .mapToInt(ItemVenta::getCantidad)
                                .sum())));
    }

    public record ProductoVendido(String nombre, int unidades) {
    }
}
