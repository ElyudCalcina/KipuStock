package com.libreria.pos.infraestructura.persistencia.inventario;

import com.libreria.pos.dominio.inventario.MovimientoStock;
import com.libreria.pos.dominio.inventario.MovimientoStockRepositorio;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class MovimientoStockRepositorioImpl implements MovimientoStockRepositorio {

    private final MovimientoStockJpa jpa;

    public MovimientoStockRepositorioImpl(MovimientoStockJpa jpa) {
        this.jpa = jpa;
    }

    @Override
    public MovimientoStock guardar(MovimientoStock movimiento) { return jpa.save(movimiento); }

    @Override
    public List<MovimientoStock> listarPorProducto(Long productoId) {
        return jpa.findByProductoId(productoId);
    }
}
