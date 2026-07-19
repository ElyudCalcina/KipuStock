package com.libreria.pos.aplicacion.finanzas;

import com.libreria.pos.dominio.finanzas.CierreCaja;
import com.libreria.pos.dominio.finanzas.CierreCajaRepositorio;
import com.libreria.pos.dominio.ventas.EstadoVenta;
import com.libreria.pos.dominio.ventas.Venta;
import com.libreria.pos.dominio.ventas.VentaRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CierreCajaServicioImpl implements CierreCajaServicio {

    private final CierreCajaRepositorio cierreRepositorio;
    private final VentaRepositorio ventaRepositorio;

    public CierreCajaServicioImpl(CierreCajaRepositorio cierreRepositorio,
                                  VentaRepositorio ventaRepositorio) {
        this.cierreRepositorio = cierreRepositorio;
        this.ventaRepositorio = ventaRepositorio;
    }

    @Override
    public CierreCaja generarCierreDiario(LocalDate fecha, Long usuarioId) {
        return cierreRepositorio.buscarPorFecha(fecha).orElseGet(() -> {
            List<Venta> ventasDelDia = ventaRepositorio.listarPorFecha(fecha).stream()
                    .filter(v -> v.getEstado() == EstadoVenta.CONFIRMADA)
                    .toList();
            BigDecimal montoTotal = ventasDelDia.stream()
                    .map(Venta::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal montoIgv = ventasDelDia.stream()
                    .map(Venta::getIgv).reduce(BigDecimal.ZERO, BigDecimal::add);
            CierreCaja cierre = new CierreCaja(fecha, ventasDelDia.size(),
                    montoTotal, montoIgv, usuarioId);
            cierre.cerrar();
            return cierreRepositorio.guardar(cierre);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<CierreCaja> listarCierres() {
        return cierreRepositorio.listar();
    }
}
