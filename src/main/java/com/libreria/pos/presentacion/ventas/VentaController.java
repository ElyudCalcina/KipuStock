package com.libreria.pos.presentacion.ventas;

import com.libreria.pos.aplicacion.ventas.ItemVentaRequest;
import com.libreria.pos.aplicacion.ventas.VentaServicio;
import com.libreria.pos.dominio.ventas.Comprobante;
import com.libreria.pos.dominio.ventas.TipoComprobante;
import com.libreria.pos.dominio.ventas.Venta;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** API REST del modulo Ventas (POS). */
@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaServicio ventaServicio;
    private final ObjectMapper mapper = new ObjectMapper();

    public VentaController(VentaServicio ventaServicio) {
        this.ventaServicio = ventaServicio;
    }

    /** HF.1.1: Registrar venta con multiples productos */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Venta registrar(@RequestBody Map<String, Object> body) {
        Long cajeroId = Long.valueOf(body.get("cajeroId").toString());
        String metodoPago = (String) body.getOrDefault("metodoPago", "EFECTIVO");
        List<ItemVentaRequest> items = mapper.convertValue(
                body.get("items"),
                mapper.getTypeFactory().constructCollectionType(List.class, ItemVentaRequest.class));
        return ventaServicio.registrarVenta(cajeroId, items, metodoPago);
    }

    @GetMapping
    public List<Venta> listar(@RequestParam(required = false)
                              @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
                              LocalDate fecha) {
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
    public Comprobante emitirComprobante(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        TipoComprobante tipo = TipoComprobante.valueOf(
                body.getOrDefault("tipo", "TICKET").toString());
        String rucCliente = (String) body.get("rucCliente");
        return ventaServicio.emitirComprobante(id, tipo, rucCliente);
    }
}
