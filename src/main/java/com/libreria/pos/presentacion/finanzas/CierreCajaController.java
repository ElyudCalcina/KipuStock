package com.libreria.pos.presentacion.finanzas;

import com.libreria.pos.aplicacion.finanzas.CierreCajaServicio;
import com.libreria.pos.dominio.finanzas.CierreCaja;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** API REST del modulo Finanzas. */
@RestController
@RequestMapping("/api/cierres")
public class CierreCajaController {

    private final CierreCajaServicio cierreServicio;

    public CierreCajaController(CierreCajaServicio cierreServicio) {
        this.cierreServicio = cierreServicio;
    }

    /** HF.4.1: Generar cierre de caja diario */
    @PostMapping
    public CierreCaja generar(@RequestBody Map<String, String> body) {
        LocalDate fecha = body.containsKey("fecha")
                ? LocalDate.parse(body.get("fecha"))
                : LocalDate.now();
        Long usuarioId = Long.valueOf(body.getOrDefault("usuarioId", "1"));
        return cierreServicio.generarCierreDiario(fecha, usuarioId);
    }

    @GetMapping
    public List<CierreCaja> listar() {
        return cierreServicio.listarCierres();
    }
}
