# 📚 Sistema POS e Inventario para Librerías — `pos-libreria`

> Práctica 8 — Implementación de DDD con MVC y ORM
> **Equipo:** Fernando Gama Llicahua · Elyud Chayña Calcina · Anderson Carpio Chura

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

## 7. Tablero de proyecto

Kanban/Scrum en Trello: https://trello.com/invite/b/6a5c28b52e6005bdb3288cb9/ATTIaca44ed8652abff5b9112e5c863b7c78693A9A5B/kipustock
