package com.libreria.pos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicacion.
 * Arquitectura DDD en capas:
 *  - presentacion: controladores (MVC)
 *  - aplicacion:   servicios de aplicacion (casos de uso)
 *  - dominio:      entidades, enums y contratos de repositorio
 *  - infraestructura: repositorios concretos (ORM - JPA/Hibernate)
 */
@SpringBootApplication
public class PosLibreriaApplication {

    public static void main(String[] args) {
        SpringApplication.run(PosLibreriaApplication.class, args);
    }
}
