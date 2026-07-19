package com.libreria.pos.presentacion.inventario;

import com.libreria.pos.aplicacion.inventario.ProductoServicio;
import com.libreria.pos.dominio.inventario.Producto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** API REST del modulo Inventario. */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoServicio productoServicio;

    public ProductoController(ProductoServicio productoServicio) {
        this.productoServicio = productoServicio;
    }

    /** HF.2.1: Registrar producto */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto registrar(@RequestBody Map<String, Object> body) {
        return productoServicio.registrarProducto(
                (String) body.get("nombre"),
                (String) body.get("codigo"),
                new BigDecimal(body.get("precio").toString()),
                Integer.parseInt(body.get("stockInicial").toString()),
                Integer.parseInt(body.get("stockMinimo").toString()),
                body.get("categoriaId") != null ? Long.valueOf(body.get("categoriaId").toString()) : null);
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
    public Producto actualizarStock(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return productoServicio.actualizarStock(id,
                Integer.parseInt(body.get("cantidad").toString()),
                (String) body.getOrDefault("motivo", "Ajuste manual"));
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
