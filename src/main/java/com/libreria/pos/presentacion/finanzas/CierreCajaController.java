package com.libreria.pos.presentacion.finanzas;

import com.libreria.pos.aplicacion.finanzas.CierreCajaServicio;
import com.libreria.pos.aplicacion.finanzas.CierreRequest;
import com.libreria.pos.aplicacion.finanzas.ReporteVentasServicio;
import com.libreria.pos.dominio.finanzas.CierreCaja;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

/** API REST del modulo Finanzas. */
@RestController
@RequestMapping("/api/cierres")
public class CierreCajaController {

    private static final long USUARIO_POR_DEFECTO = 1L;

    private final CierreCajaServicio cierreServicio;
    private final ReporteVentasServicio reporteServicio;

    public CierreCajaController(CierreCajaServicio cierreServicio,
                                ReporteVentasServicio reporteServicio) {
        this.cierreServicio = cierreServicio;
        this.reporteServicio = reporteServicio;
    }

    /** HF.4.1: Generar cierre de caja diario */
    @PostMapping
    public CierreCaja generar(@RequestBody CierreRequest request) {
        LocalDate fecha = (request.getFecha() != null)
                ? request.getFecha()
                : LocalDate.now(ZoneId.of("America/Lima"));
        Long usuarioId = (request.getUsuarioId() != null)
                ? request.getUsuarioId()
                : USUARIO_POR_DEFECTO;
        return cierreServicio.generarCierreDiario(fecha, usuarioId);
    }

    @GetMapping
    public List<CierreCaja> listar() {
        return cierreServicio.listarCierres();
    }

    /** HF.5.2: Ver productos mas vendidos */
    @GetMapping("/productos-mas-vendidos")
    public List<ReporteVentasServicio.ProductoVendido> productosMasVendidos(
            @RequestParam(defaultValue = "5") int limite) {
        return reporteServicio.productosMasVendidos(limite);
    }

    /** HF.5.3: Unidades vendidas por metodo de pago */
    @GetMapping("/por-metodo-pago")
    public Map<String, Integer> porMetodoPago() {
        return reporteServicio.unidadesPorMetodoPago();
    }
}