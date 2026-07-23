package com.libreria.pos.presentacion.inventario;

import com.libreria.pos.aplicacion.inventario.ProductoRequest;
import com.libreria.pos.aplicacion.inventario.ProductoServicio;
import com.libreria.pos.aplicacion.inventario.StockRequest;
import com.libreria.pos.dominio.inventario.Producto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/** API REST del modulo Inventario. */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private static final String MOTIVO_POR_DEFECTO = "Ajuste manual";

    private final ProductoServicio productoServicio;

    public ProductoController(ProductoServicio productoServicio) {
        this.productoServicio = productoServicio;
    }

    /** HF.2.1: Registrar producto */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto registrar(@RequestBody ProductoRequest request) {
        return productoServicio.registrarProducto(
                request.getNombre(),
                request.getCodigo(),
                request.getPrecio(),
                request.getStockInicial(),
                request.getStockMinimo(),
                request.getCategoriaId());
    }

    @GetMapping
    public List<Producto> listar() {
        return productoServicio.listarProductos();
    }

    /** HF.1.2: Buscar producto por codigo */
    @GetMapping("/codigo/{codigo}")
    public Producto buscarPorCodigo(@PathVariable String codigo) {
        return productoServicio.buscarPorCodigo(codigo);
    }

    /** HF.2.2: Actualizar stock */
    @PatchMapping("/{id}/stock")
    public Producto actualizarStock(@PathVariable Long id, @RequestBody StockRequest request) {
        String motivo = (request.getMotivo() != null) ? request.getMotivo() : MOTIVO_POR_DEFECTO;
        return productoServicio.actualizarStock(id, request.getCantidad(), motivo);
    }

    /** HF.2.3.1: Alertas de stock bajo */
    @GetMapping("/stock-bajo")
    public List<Producto> listarStockBajo() {
        return productoServicio.listarProductosConStockBajo();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        productoServicio.eliminarProducto(id);
    }
}
