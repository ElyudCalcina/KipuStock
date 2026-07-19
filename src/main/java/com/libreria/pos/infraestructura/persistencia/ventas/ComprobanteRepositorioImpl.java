package com.libreria.pos.infraestructura.persistencia.ventas;

import com.libreria.pos.dominio.ventas.Comprobante;
import com.libreria.pos.dominio.ventas.ComprobanteRepositorio;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public class ComprobanteRepositorioImpl implements ComprobanteRepositorio {

    private final ComprobanteJpa jpa;

    public ComprobanteRepositorioImpl(ComprobanteJpa jpa) {
        this.jpa = jpa;
    }

    @Override
    public Comprobante guardar(Comprobante comprobante) { return jpa.save(comprobante); }

    @Override
    public Optional<Comprobante> buscarPorVenta(Long ventaId) { return jpa.findByVentaId(ventaId); }

    @Override
    public long contar() { return jpa.count(); }
}
