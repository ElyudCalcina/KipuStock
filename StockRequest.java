package com.libreria.pos.presentacion.ventas;

import com.libreria.pos.aplicacion.ventas.ComprobanteRequest;
import com.libreria.pos.aplicacion.ventas.VentaRequest;
import com.libreria.pos.aplicacion.ventas.VentaServicio;
import com.libreria.pos.dominio.ventas.Comprobante;
import com.libreria.pos.dominio.ventas.Venta;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
import java.util.List;

/** API REST del modulo Ventas (POS). */
@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaServicio ventaServicio;

    public VentaController(VentaServicio ventaServicio) {
        this.ventaServicio = ventaServicio;
    }

    /** HF.1.1: Registrar venta con multiples productos */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Venta registrar(@RequestBody VentaRequest request) {
        return ventaServicio.registrarVenta(
                request.getCajeroId(), request.getItems(), request.getMetodoPago());
    }

    @GetMapping
    public List<Venta> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return (fecha != null) ? ventaServicio.listarVentasPorFecha(fecha)
                               : ventaServicio.listarVentas();
    }

    @GetMapping("/{id}")
    public Venta buscar(@PathVariable Long id) {
        return ventaServicio.buscarPorId(id);
    }

    /** HF.1.4: Anular venta */
    @PostMapping("/{id}/anular")
    public Venta anular(@PathVariable Long id) {
        return ventaServicio.anularVenta(id);
    }

    /** HF.3.1: Emitir comprobante con IGV */
    @PostMapping("/{id}/comprobante")
    @ResponseStatus(HttpStatus.CREATED)
    public Comprobante emitirComprobante(@PathVariable Long id,
                                         @RequestBody ComprobanteRequest request) {
        return ventaServicio.emitirComprobante(id, request.getTipo(), request.getRucCliente());
    }
}
