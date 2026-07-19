package com.libreria.pos.dominio.inventario;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia del modulo Inventario (puerto del dominio).
 * La implementacion concreta (ORM) vive en la capa de infraestructura.
 */
public interface ProductoRepositorio {

    Producto guardar(Producto producto);          // Create / Update

    Optional<Producto> buscarPorId(Long id);      // Read

    Optional<Producto> buscarPorCodigo(String codigo);

    List<Producto> listar();

    List<Producto> listarConStockBajo();

    void eliminar(Long id);                       // Delete
}
