package com.libreria.pos.dominio.ventas;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VentaRepositorio {
    Venta guardar(Venta venta);
    Optional<Venta> buscarPorId(Long id);
    List<Venta> listar();
    List<Venta> listarPorFecha(LocalDate fecha);
}
