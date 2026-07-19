package com.libreria.pos.infraestructura.persistencia.ventas;

import com.libreria.pos.dominio.ventas.Venta;
import com.libreria.pos.dominio.ventas.VentaRepositorio;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class VentaRepositorioImpl implements VentaRepositorio {

    private final VentaJpa jpa;

    public VentaRepositorioImpl(VentaJpa jpa) {
        this.jpa = jpa;
    }

    @Override
    public Venta guardar(Venta venta) { return jpa.save(venta); }

    @Override
    public Optional<Venta> buscarPorId(Long id) { return jpa.findById(id); }

    @Override
    public List<Venta> listar() { return jpa.findAll(); }

    @Override
    public List<Venta> listarPorFecha(LocalDate fecha) {
        return jpa.findByFechaBetween(fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay());
    }
}
