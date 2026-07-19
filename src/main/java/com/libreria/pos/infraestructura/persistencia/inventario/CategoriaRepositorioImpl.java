package com.libreria.pos.infraestructura.persistencia.inventario;

import com.libreria.pos.dominio.inventario.Categoria;
import com.libreria.pos.dominio.inventario.CategoriaRepositorio;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoriaRepositorioImpl implements CategoriaRepositorio {

    private final CategoriaJpa jpa;

    public CategoriaRepositorioImpl(CategoriaJpa jpa) {
        this.jpa = jpa;
    }

    @Override
    public Categoria guardar(Categoria categoria) { return jpa.save(categoria); }

    @Override
    public Optional<Categoria> buscarPorId(Long id) { return jpa.findById(id); }

    @Override
    public List<Categoria> listar() { return jpa.findAll(); }

    @Override
    public void eliminar(Long id) { jpa.deleteById(id); }
}
