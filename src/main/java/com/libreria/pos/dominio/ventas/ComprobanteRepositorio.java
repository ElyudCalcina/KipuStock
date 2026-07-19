package com.libreria.pos.dominio.ventas;

import java.util.Optional;

public interface ComprobanteRepositorio {
    Comprobante guardar(Comprobante comprobante);
    Optional<Comprobante> buscarPorVenta(Long ventaId);
    long contar();
}
