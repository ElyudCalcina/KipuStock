package com.libreria.pos.dominio.inventario;

import java.util.List;

public interface MovimientoStockRepositorio {
    MovimientoStock guardar(MovimientoStock movimiento);
    List<MovimientoStock> listarPorProducto(Long productoId);
}
