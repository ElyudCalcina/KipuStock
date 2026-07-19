package com.libreria.pos.aplicacion.inventario;

import com.libreria.pos.dominio.inventario.Producto;
import java.math.BigDecimal;
import java.util.List;

/** Casos de uso del modulo Inventario expuestos al usuario final. */
public interface ProductoServicio {

    /** HF.2.1: Registrar producto con codigo, precio y stock */
    Producto registrarProducto(String nombre, String codigo, BigDecimal precio,
                               int stockInicial, int stockMinimo, Long categoriaId);

    /** HF.1.2: Buscar producto por nombre o codigo */
    Producto buscarPorCodigo(String codigo);

    List<Producto> listarProductos();

    /** HF.2.2: Actualizar stock (entradas y salidas) */
    Producto actualizarStock(Long productoId, int cantidad, String motivo);

    /** HF.2.3.1: Alerta de stock bajo */
    List<Producto> listarProductosConStockBajo();

    void eliminarProducto(Long productoId);
}
