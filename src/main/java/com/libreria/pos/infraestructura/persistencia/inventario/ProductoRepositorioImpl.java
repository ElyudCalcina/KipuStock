package com.libreria.pos.infraestructura.persistencia.inventario;

import com.libreria.pos.dominio.inventario.Producto;
import com.libreria.pos.dominio.inventario.ProductoRepositorio;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/** Repositorio concreto: adapta el contrato del dominio al ORM (JPA/Hibernate). */
@Repository
public class ProductoRepositorioImpl implements ProductoRepositorio {

    private final ProductoJpa jpa;

    public ProductoRepositorioImpl(ProductoJpa jpa) {
        this.jpa = jpa;
    }

    @Override
    public Producto guardar(Producto producto) { return jpa.save(producto); }

    @Override
    public Optional<Producto> buscarPorId(Long id) { return jpa.findById(id); }

    @Override
    public Optional<Producto> buscarPorCodigo(String codigo) { return jpa.findByCodigo(codigo); }

    @Override
    public List<Producto> listar() { return jpa.findAll(); }

    @Override
    public List<Producto> listarConStockBajo() { return jpa.findConStockBajo(); }

    @Override
    public void eliminar(Long id) { jpa.deleteById(id); }
}
