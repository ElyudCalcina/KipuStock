# 📚 Sistema POS e Inventario para Librerías — `pos-libreria`

> Práctica 8 — Implementación de DDD con MVC y ORM
> **Equipo:** Elyud Chayña Calcina 

## 1. Propósito

Mejorar el control del inventario y la organización administrativa de una pequeña librería que actualmente maneja sus ventas, stock y cuentas de forma manual, mediante una aplicación web que permite registrar productos, ventas, stock disponible y movimientos financieros de forma digital. El sistema ayuda al **dueño**, la **cajera** y el **contador** a reducir errores operativos, optimizar el tiempo de trabajo y tomar decisiones basadas en información confiable.

## 2. Funcionalidades

### Funcionalidades de alto nivel (casos de uso)

```mermaid
flowchart LR
    Dueno([Dueño / Administrador])
    Cajera([Cajera])
    Contador([Contador])

    subgraph Sistema POS Librería
        UC1(Registrar producto)
        UC2(Actualizar stock)
        UC3(Consultar alertas de stock bajo)
        UC4(Registrar venta con IGV)
        UC5(Emitir comprobante)
        UC6(Anular venta)
        UC7(Generar cierre de caja diario)
        UC8(Iniciar sesión según rol)
        UC9(Registrar usuarios)
    end

    Dueno --> UC1 & UC2 & UC3 & UC9
    Cajera --> UC4 & UC5 & UC6
    Contador --> UC7
    Dueno & Cajera & Contador --> UC8
```

### Historias de usuario implementadas (API REST)

| Historia | Endpoint | Método |
|---|---|---|
| HF.6.1 Iniciar sesión según rol | `/api/usuarios/login` | POST |
| HF.6.2 Registrar cajeros y personal | `/api/usuarios` | POST |
| HF.2.1 Registrar producto | `/api/productos` | POST |
| HF.1.2 Buscar producto por código | `/api/productos/codigo/{codigo}` | GET |
| HF.2.2 Actualizar stock | `/api/productos/{id}/stock` | PATCH |
| HF.2.3.1 Alertas de stock bajo | `/api/productos/stock-bajo` | GET |
| HF.1.1 Registrar venta (descuenta stock, calcula IGV 18%) | `/api/ventas` | POST |
| HF.1.4 Anular venta (repone stock) | `/api/ventas/{id}/anular` | POST |
| HF.3.1 Emitir comprobante (ticket/boleta/factura) | `/api/ventas/{id}/comprobante` | POST |
| HF.4.1 Cierre de caja diario automático | `/api/cierres` | POST |

**Página de bienvenida:** `http://localhost:8080/` (versión inicial).

## 3. Modelo de Dominio

Organizado en 4 módulos (bounded contexts):

```mermaid
classDiagram
    direction LR

    class Producto {
        -Long id
        -String nombre
        -String codigo
        -BigDecimal precio
        -int stockActual
        -int stockMinimo
        +actualizarStock(cantidad)
        +verificarDisponibilidad(cantidad)
        +estaEnStockBajo()
    }
    class Categoria { -String nombre }
    class MovimientoStock { -TipoMovimiento tipo -int cantidad -LocalDateTime fecha }

    class Venta {
        -LocalDateTime fecha
        -EstadoVenta estado
        -BigDecimal subtotal
        -BigDecimal igv
        -BigDecimal total
        -Long cajeroId
        +agregarItem(...)
        +calcularTotales()
        +confirmar()
        +anular()
    }
    class ItemVenta { -Long productoId -int cantidad -BigDecimal precioUnitario -BigDecimal subtotal }
    class Comprobante { -TipoComprobante tipo -String serie -Long numero -String rucCliente }

    class Usuario {
        -String nombre
        -String username
        -Rol rol
        +verificarCredenciales(pw)
    }

    class CierreCaja {
        -LocalDate fecha
        -int totalVentas
        -BigDecimal montoTotal
        -BigDecimal montoIgv
        +cerrar()
    }

    Producto --> Categoria
    MovimientoStock --> Producto
    Venta "1" *-- "1..*" ItemVenta
    Comprobante ..> Venta : ventaId
    Venta ..> Usuario : cajeroId
    CierreCaja ..> Venta : consolida
```

## 4. Vista General de Arquitectura

Arquitectura en capas siguiendo **DDD**, con **Spring MVC** (presentación) y **JPA/Hibernate** (ORM en infraestructura):

```mermaid
flowchart TB
    subgraph presentacion["📦 presentacion (MVC - Controladores REST)"]
        PC[ProductoController]
        VC[VentaController]
        UC[UsuarioController]
        CC[CierreCajaController]
    end
    subgraph aplicacion["📦 aplicacion (Servicios de aplicación / casos de uso)"]
        PS[ProductoServicio + Impl]
        VS[VentaServicio + Impl]
        US[UsuarioServicio + Impl]
        CS[CierreCajaServicio + Impl]
    end
    subgraph dominio["📦 dominio (Entidades + contratos de repositorio)"]
        DI[inventario: Producto, Categoria, MovimientoStock, ProductoRepositorio]
        DV[ventas: Venta, ItemVenta, Comprobante, VentaRepositorio]
        DU[usuarios: Usuario, Rol, UsuarioRepositorio]
        DF[finanzas: CierreCaja, CierreCajaRepositorio]
    end
    subgraph infraestructura["📦 infraestructura (ORM - JPA/Hibernate + MySQL)"]
        RI[ProductoRepositorioImpl + ProductoJpa]
        RV[VentaRepositorioImpl + VentaJpa]
        RU[UsuarioRepositorioImpl + UsuarioJpa]
        RF[CierreCajaRepositorioImpl + CierreCajaJpa]
    end

    presentacion --> aplicacion --> dominio
    infraestructura -. implementa contratos .-> dominio
```

### Estructura de paquetes

```
src/main/java/com/libreria/pos/
├── PosLibreriaApplication.java
├── presentacion/            # Controladores (Spring MVC / REST)
│   ├── inventario/  ├── ventas/  ├── usuarios/  └── finanzas/
├── aplicacion/              # Servicios de aplicación (interfaces + impl)
│   ├── inventario/  ├── ventas/  ├── usuarios/  └── finanzas/
├── dominio/                 # Entidades JPA + contratos de repositorio
│   ├── inventario/  ├── ventas/  ├── usuarios/  └── finanzas/
└── infraestructura/
    ├── persistencia/        # Repositorios concretos (Spring Data JPA)
    └── DatosIniciales.java  # Datos demo
```

## 5. Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Framework MVC | Spring Boot 3.3 (Spring Web MVC) |
| Framework ORM | Spring Data JPA / Hibernate |
| Base de datos | MySQL 8 (desarrollo: H2 en memoria) |
| Build | Maven |

## 6. Cómo ejecutar

```bash
# Clonar el repositorio (rama desarrollo)
git clone -b desarrollo https://github.com/<equipo>/pos-libreria.git
cd pos-libreria

# Ejecutar (usa H2 en memoria por defecto, no requiere MySQL)
./mvnw spring-boot:run
```

Abrir `http://localhost:8080/` — página de bienvenida.
Consola H2: `http://localhost:8080/h2` (JDBC URL: `jdbc:h2:mem:posdb`).

**Para usar MySQL:** editar `src/main/resources/application.properties`, comentar el bloque H2 y descomentar el bloque MySQL con tus credenciales.

### Usuarios de prueba (datos demo)

| Usuario | Contraseña | Rol |
|---|---|---|
| carlos | admin123 | ADMINISTRADOR |
| ana | caja123 | CAJERO |
| luis | conta123 | CONTADOR |

### Ejemplo: registrar una venta

```bash
curl -X POST http://localhost:8080/api/ventas \
  -H "Content-Type: application/json" \
  -d '{"cajeroId": 2, "metodoPago": "EFECTIVO", "items": [{"productoId": 1, "cantidad": 2}, {"productoId": 3, "cantidad": 1}]}'
```

# 8. Laboratorio N.° 09 – Convenciones de Codificación

En este laboratorio se aplicaron las convenciones de codificación de Java y se utilizó **SonarQube for IDE (SonarLint)** para realizar el análisis estático del código del proyecto.

## Instalación de SonarLint

Se instaló la extensión **SonarQube for IDE (SonarLint)** en Visual Studio Code para detectar errores de calidad, seguridad y mantenibilidad durante el desarrollo.

## Análisis inicial

En el primer análisis SonarLint detectó tres problemas:

* **css:S7924:** contraste insuficiente entre el texto y el fondo en `index.html`.
* **java:S8688:** uso de `LocalDate.now()` sin especificar la zona horaria.
* **secrets:S6703:** contraseña de la base de datos escrita directamente en `application.properties`.

## Correcciones realizadas

### Contraste de texto

Se cambió el color del texto principal a blanco y el color oscuro pasó a la tarjeta interna para cumplir con los requisitos de accesibilidad.

### Zona horaria explícita

Se reemplazó:

```java
LocalDate.now()
```

por:

```java
LocalDate.now(ZoneId.of("America/Lima"))
```

garantizando que la fecha corresponda a la zona horaria del Perú.

### Protección de credenciales

La contraseña de la base de datos dejó de almacenarse en el código fuente y pasó a obtenerse mediante una variable de entorno.

Antes:

```properties
spring.datasource.password=tu_password
```

Después:

```properties
spring.datasource.password=${DB_PASSWORD}
```

## Convenciones de codificación aplicadas

Durante el desarrollo se siguieron las convenciones estándar de Java:

* Clases en **PascalCase**.
* Métodos y atributos en **camelCase**.
* Constantes en **MAYÚSCULAS**.
* Interfaces sin el prefijo **I**.
* Imports explícitos.
* Documentación mediante **Javadoc**.

## Resultado

Después de aplicar las correcciones, SonarLint no reportó problemas **Blocker** ni **Critical**, mejorando la calidad y seguridad del proyecto.

---

# 9. Laboratorio N.° 10 – Estilos de Programación

Siguiendo el libro **Exercises in Programming Style** de Crista Lopes, se aplicaron cinco estilos de programación en diferentes módulos del proyecto.

## Things

Las entidades del dominio encapsulan tanto sus datos como su comportamiento.

Por ejemplo, la clase **Producto** controla internamente la actualización del stock y evita que existan cantidades negativas, manteniendo la consistencia del dominio.

## Pipeline

Se utilizaron **Streams de Java** para expresar el procesamiento de datos como una cadena de transformaciones.

Este estilo se aplicó al reporte de **productos más vendidos**, donde primero se filtran las ventas confirmadas, luego se agrupan los productos vendidos, se ordenan por cantidad y finalmente se muestran los más vendidos.

## Persistent Tables

La persistencia se implementó mediante **Spring Data JPA** y **Hibernate**.

El dominio únicamente conoce las interfaces de repositorio, mientras que las implementaciones concretas se encuentran en la capa de infraestructura.

## Error / Exception Handling

Las reglas de negocio generan excepciones cuando ocurre un error y un **@RestControllerAdvice** centraliza la conversión de dichas excepciones en respuestas HTTP, evitando duplicación de código.

## RESTful

Los controladores siguen la arquitectura REST utilizando correctamente los verbos HTTP:

* **POST** para crear.
* **GET** para consultar.
* **PATCH** para actualizar parcialmente.
* **DELETE** para eliminar.

## Resultado

La aplicación de estos estilos permitió obtener un código más organizado, legible y alineado con buenas prácticas de diseño.

---

# 10. Laboratorio N.° 11 – Clean Code

En este laboratorio se aplicaron las prácticas propuestas por **Robert C. Martin** para mejorar la legibilidad y mantenibilidad del código.

## Funciones con una sola responsabilidad

El método `registrarVenta()` fue refactorizado dividiendo sus responsabilidades en métodos más pequeños como:

* validarItemsNoVacios()
* obtenerProductoDisponible()
* descontarStock()
* agregarItemAVenta()

Con ello el método principal quedó más corto y fácil de comprender.

## Nombres descriptivos

Se reemplazaron nombres genéricos por nombres que describen claramente la intención del método, reduciendo la necesidad de comentarios.

## Eliminación de comentarios innecesarios

Los comentarios explicativos fueron sustituidos por métodos con nombres expresivos, haciendo que el propio código sea autoexplicativo.

## Uso de constantes

Los valores literales repetidos fueron reemplazados por constantes, evitando duplicación y facilitando futuros cambios.

## Encapsulación

Las operaciones relacionadas con el manejo del stock fueron encapsuladas en métodos privados, ocultando detalles internos de implementación.

## Manejo de errores

Las operaciones lanzan excepciones descriptivas en lugar de devolver valores nulos, facilitando la identificación de problemas.

## Corrección mediante SonarLint

SonarLint detectó la repetición del texto **"Venta no encontrada"**, el cual fue reemplazado por una constante para eliminar duplicación.

## Resultado

Después de la refactorización el código resultó más legible, cohesionado, reutilizable y libre de hallazgos críticos.

---

# 11. Laboratorio N.° 12 – Principios SOLID

En este laboratorio se aplicaron cuatro principios SOLID sobre la arquitectura del proyecto.

## Single Responsibility Principle (SRP)

Cada clase posee una única responsabilidad.

Los controladores únicamente reciben las peticiones HTTP, los servicios implementan la lógica del negocio y los repositorios gestionan la persistencia.

## Open/Closed Principle (OCP)

Inicialmente la serie del comprobante se obtenía mediante un `switch`.

Posteriormente cada valor del enum **TipoComprobante** pasó a almacenar su propia serie, permitiendo agregar nuevos tipos de comprobante sin modificar el servicio.

## Dependency Inversion Principle (DIP)

Los servicios dependen de las interfaces de repositorio definidas en el dominio y no de implementaciones concretas.

Gracias a ello la lógica del negocio permanece desacoplada de JPA y Hibernate.

## Interface Segregation Principle (ISP)

Cada módulo define interfaces pequeñas y específicas, como:

* ProductoRepositorio
* VentaRepositorio
* UsuarioRepositorio
* CierreCajaRepositorio

De esta forma cada servicio depende únicamente de los métodos que realmente necesita.

## Resultado

La aplicación de los principios SOLID permitió obtener una arquitectura más flexible, desacoplada y preparada para futuras ampliaciones sin afectar el código existente.

Todos los cambios fueron verificados nuevamente mediante SonarLint y posteriormente integrados al repositorio utilizando GitHub mediante Pull Requests.

