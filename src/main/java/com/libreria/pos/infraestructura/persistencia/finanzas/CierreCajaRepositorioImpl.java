package com.libreria.pos.infraestructura.persistencia.finanzas;

import com.libreria.pos.dominio.finanzas.CierreCaja;
import com.libreria.pos.dominio.finanzas.CierreCajaRepositorio;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class CierreCajaRepositorioImpl implements CierreCajaRepositorio {

    private final CierreCajaJpa jpa;

    public CierreCajaRepositorioImpl(CierreCajaJpa jpa) {
        this.jpa = jpa;
    }

    @Override
    public CierreCaja guardar(CierreCaja cierre) { return jpa.save(cierre); }

    @Override
    public Optional<CierreCaja> buscarPorFecha(LocalDate fecha) { return jpa.findByFecha(fecha); }

    @Override
    public List<CierreCaja> listar() { return jpa.findAll(); }
}
