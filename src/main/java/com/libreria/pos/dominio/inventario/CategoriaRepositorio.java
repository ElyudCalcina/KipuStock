package com.libreria.pos.dominio.inventario;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepositorio {
    Categoria guardar(Categoria categoria);
    Optional<Categoria> buscarPorId(Long id);
    List<Categoria> listar();
    void eliminar(Long id);
}
