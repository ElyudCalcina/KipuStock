package com.libreria.pos.aplicacion.inventario;

import com.libreria.pos.dominio.inventario.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ProductoServicioImpl implements ProductoServicio {

    private final ProductoRepositorio productoRepositorio;
    private final CategoriaRepositorio categoriaRepositorio;
    private final MovimientoStockRepositorio movimientoRepositorio;

    public ProductoServicioImpl(ProductoRepositorio productoRepositorio,
                                CategoriaRepositorio categoriaRepositorio,
                                MovimientoStockRepositorio movimientoRepositorio) {
        this.productoRepositorio = productoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
        this.movimientoRepositorio = movimientoRepositorio;
    }

    @Override
    public Producto registrarProducto(String nombre, String codigo, BigDecimal precio,
                                      int stockInicial, int stockMinimo, Long categoriaId) {
        productoRepositorio.buscarPorCodigo(codigo).ifPresent(p -> {
            throw new IllegalArgumentException("Ya existe un producto con el codigo: " + codigo);
        });
        Categoria categoria = (categoriaId != null)
                ? categoriaRepositorio.buscarPorId(categoriaId).orElse(null)
                : null;
        Producto producto = new Producto(nombre, codigo, precio, stockInicial, stockMinimo, categoria);
        producto = productoRepositorio.guardar(producto);
        if (stockInicial > 0) {
            movimientoRepositorio.guardar(new MovimientoStock(
                    producto, TipoMovimiento.ENTRADA, stockInicial, "Stock inicial"));
        }
        return producto;
    }

    @Override
    @Transactional(readOnly = true)
    public Producto buscarPorCodigo(String codigo) {
        return productoRepositorio.buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + codigo));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> listarProductos() {
        return productoRepositorio.listar();
    }

    @Override
    public Producto actualizarStock(Long productoId, int cantidad, String motivo) {
        Producto producto = productoRepositorio.buscarPorId(productoId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + productoId));
        producto.actualizarStock(cantidad);
        TipoMovimiento tipo = (cantidad >= 0) ? TipoMovimiento.ENTRADA : TipoMovimiento.SALIDA;
        movimientoRepositorio.guardar(new MovimientoStock(producto, tipo, Math.abs(cantidad), motivo));
        return productoRepositorio.guardar(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> listarProductosConStockBajo() {
        return productoRepositorio.listarConStockBajo();
    }

    @Override
    public void eliminarProducto(Long productoId) {
        productoRepositorio.eliminar(productoId);
    }
}
