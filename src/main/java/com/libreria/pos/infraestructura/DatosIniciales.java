package com.libreria.pos.infraestructura;

import com.libreria.pos.aplicacion.inventario.ProductoServicio;
import com.libreria.pos.aplicacion.usuarios.UsuarioServicio;
import com.libreria.pos.dominio.usuarios.Rol;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

/** Carga datos de ejemplo al iniciar (solo para desarrollo/demo). */
@Configuration
public class DatosIniciales {

    @Bean
    CommandLineRunner cargarDatos(UsuarioServicio usuarioServicio,
                                  ProductoServicio productoServicio) {
        return args -> {
            usuarioServicio.registrarUsuario("Carlos Mendez", "carlos", "admin123", Rol.ADMINISTRADOR);
            usuarioServicio.registrarUsuario("Ana Lopez", "ana", "caja123", Rol.CAJERO);
            usuarioServicio.registrarUsuario("Luis Ramirez", "luis", "conta123", Rol.CONTADOR);

            productoServicio.registrarProducto("Cuaderno A4 100 hojas", "CUAD-001",
                    new BigDecimal("8.50"), 50, 10, null);
            productoServicio.registrarProducto("Lapicero azul Pilot", "LAP-001",
                    new BigDecimal("3.00"), 100, 20, null);
            productoServicio.registrarProducto("Libro: Cien anios de soledad", "LIB-001",
                    new BigDecimal("45.00"), 8, 3, null);
        };
    }
}
