\documentclass[12pt,a4paper]{article}

% Paquetes esenciales
\usepackage[utf8]{inputenc}
\usepackage[spanish]{babel}
\usepackage{geometry}
\geometry{a4paper, margin=2.5cm}
\usepackage{hyperref}
\usepackage{graphicx}
\usepackage{booktabs}
\usepackage{xcolor}
\usepackage{titlesec}
\usepackage{enumitem}
\usepackage{tabularx}
\usepackage{float}
\usepackage{listings}

% Configuración de colores para el código
\definecolor{codegreen}{rgb}{0,0.6,0}
\definecolor{codegray}{rgb}{0.5,0.5,0.5}
\definecolor{codepurple}{rgb}{0.58,0,0.82}
\definecolor{backcolour}{rgb}{0.95,0.95,0.92}

% Configuración del paquete listings para Java y propiedades
\lstdefinestyle{mystyle}{
    backgroundcolor=\color{backcolour},   
    commentstyle=\color{codegreen},
    keywordstyle=\color{magenta},
    numberstyle=\tiny\color{codegray},
    stringstyle=\color{codepurple},
    basicstyle=\ttfamily\footnotesize,
    breakatwhitespace=false,         
    breaklines=true,                 
    captionpos=b,                    
    keepspaces=true,                 
    numbers=left,                    
    numbersep=5pt,                  
    showspaces=false,                
    showstringspaces=false,
    showtabs=false,                  
    tabsize=2
}
\lstset{style=mystyle}

% Configuración de hipervínculos
\hypersetup{
    colorlinks=true,
    linkcolor=blue,
    filecolor=magenta,      
    urlcolor=blue,
    pdftitle={KipuStock - Informe Técnico de Software},
}

\begin{document}

% ================= PORTADA =================
\begin{titlepage}
    \centering
    \vspace*{1cm}
    
    {\scshape\Large Universidad Nacional de San Agustín \par}
    \vspace{0.5cm}
    {\scshape\large Escuela Profesional de Ciencia de la Computación\par}
    \vspace{2cm}
    
    {\huge\bfseries Proyecto: KipuStock\par}
    \vspace{0.5cm}
    {\Large\itshape Sistema POS e Inventario para Librerías\par}
    \vspace{2cm}
    
    {\Large \textbf{Informe Técnico de Arquitectura y Calidad de Código}\par}
    \vspace{0.5cm}
    {\large Integración de los Laboratorios 09 al 12\par}
    \vspace{2cm}
    
    \begin{flushleft} \large
        \emph{Asignatura:}\\
        Ingeniería de Software\\[0.5cm]
        \emph{Alumno:}\\
        Elyud Edgar Chayña Calcina
    \end{flushleft}
    
    \vfill
    
    {\large Repositorio GitHub:\par}
    \url{https://github.com/ElyudCalcina/KipuStock}\par
    
    \vspace{1cm}
    {\large \today \par}
\end{titlepage}

\tableofcontents
\newpage

% ================= SECCIÓN 1 =================
\section{Introducción y Propósito del Sistema}
El proyecto \textbf{KipuStock} es una aplicación web diseñada para mejorar el control del inventario y la organización administrativa de una pequeña librería que, en su estado inicial, manejaba sus ventas, stock y cuentas de forma manual. 

El sistema digitaliza estos procesos y está orientado a tres actores principales:
\begin{itemize}
    \item \textbf{Dueño / Administrador:} Encargado de registrar productos, actualizar stock, consultar alertas de stock bajo y registrar usuarios.
    \item \textbf{Cajera:} Encargada del flujo operativo, registrando ventas (calculando IGV), emitiendo comprobantes y anulando ventas si es necesario.
    \item \textbf{Contador:} Encargado de generar el cierre de caja diario.
\end{itemize}

% ================= SECCIÓN 2 =================
\section{Funcionalidades y Especificación de la API}
El sistema interactúa mediante una API REST que expone los casos de uso (Historias de Usuario) del sistema.

\begin{table}[H]
\centering
\resizebox{\textwidth}{!}{
\begin{tabular}{lllc}
\toprule
\textbf{Historia} & \textbf{Descripción} & \textbf{Endpoint (REST)} & \textbf{Método} \\
\midrule
HF.6.1 & Iniciar sesión según rol & \texttt{/api/usuarios/login} & POST \\
HF.6.2 & Registrar cajeros y personal & \texttt{/api/usuarios} & POST \\
HF.2.1 & Registrar producto & \texttt{/api/productos} & POST \\
HF.1.2 & Buscar producto por código & \texttt{/api/productos/codigo/\{codigo\}} & GET \\
HF.2.2 & Actualizar stock & \texttt{/api/productos/\{id\}/stock} & PATCH \\
HF.2.3.1 & Alertas de stock bajo & \texttt{/api/productos/stock-bajo} & GET \\
HF.1.1 & Registrar venta (descuenta stock, IGV 18\%) & \texttt{/api/ventas} & POST \\
HF.1.4 & Anular venta (repone stock) & \texttt{/api/ventas/\{id\}/anular} & POST \\
HF.3.1 & Emitir comprobante (ticket/boleta/factura) & \texttt{/api/ventas/\{id\}/comprobante} & POST \\
HF.4.1 & Cierre de caja diario automático & \texttt{/api/cierres} & POST \\
\bottomrule
\end{tabular}
}
\caption{Endpoints implementados en KipuStock}
\end{table}

% ================= SECCIÓN 3 =================
\section{Arquitectura y Modelo de Dominio}
La arquitectura del sistema sigue los principios de \textbf{Domain-Driven Design (DDD)} y está dividida en cuatro \textit{Bounded Contexts}: Inventario, Ventas, Usuarios y Finanzas.

\subsection{Estructura de Capas}
Se implementó una arquitectura limpia con las siguientes capas:
\begin{itemize}
    \item \textbf{Presentación (\texttt{com.libreria.pos.presentacion}):} Controladores REST de Spring MVC.
    \item \textbf{Aplicación (\texttt{com.libreria.pos.aplicacion}):} Servicios de aplicación que implementan los casos de uso.
    \item \textbf{Dominio (\texttt{com.libreria.pos.dominio}):} Entidades puras y contratos de repositorios, independientes de frameworks.
    \item \textbf{Infraestructura (\texttt{com.libreria.pos.infraestructura}):} Implementaciones de los contratos mediante Spring Data JPA e Hibernate, además de los scripts de inicialización.
\end{itemize}

% ================= SECCIÓN 4 =================
\section{Laboratorio 09: Convenciones de Codificación}
Se instaló la extensión SonarQube for IDE (SonarLint) en Visual Studio Code para realizar el análisis estático. Tras el análisis inicial, se corrigieron tres hallazgos críticos.

\subsection{Correcciones Guiadas por SonarLint}

\textbf{1. Contraste de texto (css:S7924):}
El texto principal carecía del contraste mínimo requerido.
\begin{lstlisting}[language=html, caption=Corrección CSS]
/* Antes */
body { color: #2c3e50; }

/* Despues */
body { color: #ffffff; } 
.card { color: #2c3e50; }
\end{lstlisting}

\textbf{2. Zona horaria explícita (java:S8688):}
Se corrigió el uso de \texttt{LocalDate.now()} para evitar problemas de fechas en diferentes regiones de despliegue.
\begin{lstlisting}[language=Java, caption=Corrección de zona horaria]
// Antes
LocalDate fecha = LocalDate.now();

// Despues
LocalDate fecha = LocalDate.now(ZoneId.of("America/Lima"));
\end{lstlisting}

\textbf{3. Credenciales en código (secrets:S6703):}
Se extrajo la contraseña de la base de datos a variables de entorno.
\begin{lstlisting}[language=bash, caption=Corrección de secretos]
# Antes
spring.datasource.password=tu_password

# Despues
spring.datasource.password=${DB_PASSWORD}
\end{lstlisting}

\subsection{Convenciones de Java Aplicadas}
\begin{itemize}
    \item \textbf{PascalCase:} Nombres de clases (\texttt{Producto}, \texttt{VentaServicioImpl}).
    \item \textbf{camelCase:} Métodos y atributos (\texttt{actualizarStock()}, \texttt{stockActual}).
    \item \textbf{MAYÚSCULAS:} Constantes (\texttt{TASA\_IGV}, \texttt{METODO\_PAGO\_POR\_DEFECTO}).
    \item \textbf{Sin prefijo "I":} Las interfaces del dominio no usan la letra "I" (\texttt{ProductoRepositorio}).
    \item \textbf{Imports explícitos:} Se evitaron los comodines (\texttt{*}).
\end{itemize}

% ================= SECCIÓN 5 =================
\section{Laboratorio 10: Estilos de Programación}
Basado en \textit{Exercises in Programming Style} (Lopes, 2020), se aplicaron 5 estilos para favorecer diversas propiedades del sistema.

\subsection{Estilo Things (Orientado a Objetos)}
El estado de la entidad es privado y las validaciones de negocio pertenecen a la propia entidad.
\begin{lstlisting}[language=Java, caption=Estilo Things en la entidad Producto]
public void actualizarStock(int cantidad) { 
    int nuevoStock = this.stockActual + cantidad; 
    if (nuevoStock < 0) { 
        throw new IllegalArgumentException(
            "Stock insuficiente para el producto: " + nombre); 
    } 
    this.stockActual = nuevoStock; 
} 

public boolean estaEnStockBajo() { 
    return this.stockActual <= this.stockMinimo; 
}
\end{lstlisting}

\subsection{Estilo Pipeline}
El cómputo se expresa como transformaciones encadenadas usando Streams.
\begin{lstlisting}[language=Java, caption=Estilo Pipeline para reportes]
public List<ProductoVendido> productosMasVendidos(int limite) { 
    return ventaRepositorio.listar().stream() 
        .filter(venta -> venta.getEstado() == EstadoVenta.CONFIRMADA) 
        .flatMap(venta -> venta.getItems().stream()) 
        .collect(Collectors.groupingBy( 
            ItemVenta::getNombreProducto, 
            Collectors.summingInt(ItemVenta::getCantidad))) 
        .entrySet().stream() 
        .map(e -> new ProductoVendido(e.getKey(), e.getValue())) 
        .sorted(Comparator.comparingInt(ProductoVendido::unidades).reversed()) 
        .limit(limite) 
        .toList(); 
}
\end{lstlisting}

\subsection{Estilos Persistent Tables, RESTful y Manejo de Errores}
\begin{itemize}
    \item \textbf{Persistent Tables:} Uso de JPA Repositories con consultas HQL declarativas.
    \item \textbf{Error/Exception Handling:} Uso de \texttt{@RestControllerAdvice} para interceptar excepciones (\texttt{IllegalArgumentException}) y retornar respuestas estructuradas HTTP 400 (Bad Request).
    \item \textbf{RESTful:} Uso de \texttt{@PostMapping}, \texttt{@GetMapping}, \texttt{@PatchMapping} sobre la colección \texttt{/api/productos}.
\end{itemize}

% ================= SECCIÓN 6 =================
\section{Laboratorio 11: Clean Code}
Se aplicaron las prácticas propuestas por Robert C. Martin (2009) refactorizando principalmente el módulo de ventas (\texttt{VentaServicioImpl}).

\subsection{Funciones Cortas de Una Sola Responsabilidad}
El método original mezclaba validación, búsqueda, control de stock y persistencia. Se refactorizó extrayendo la lógica a submétodos privados descriptivos.

\begin{lstlisting}[language=Java, caption=Método registrarVenta refactorizado (Después)]
public Venta registrarVenta(Long cajeroId, List<ItemVentaRequest> items, String metodoPago) { 
    validarItemsNoVacios(items); 
    Venta venta = new Venta(cajeroId, metodoPago); 
    items.forEach(item -> agregarItemAVenta(venta, item)); 
    venta.confirmar(); 
    return ventaRepositorio.guardar(venta); 
}
\end{lstlisting}

\subsection{Reemplazo de Comentarios por Código Expresivo y Encapsulación}
En lugar de comentar un descuento matemático, se creó el método \texttt{descontarStock(producto, cantidad)}, encapsulando la invocación a la entidad y al repositorio, respetando el ocultamiento de información.

Adicionalmente, se corrigió la regla \texttt{java:S1192} de SonarLint centralizando las cadenas mágicas duplicadas, como el mensaje \texttt{"Venta no encontrada: "}.

% ================= SECCIÓN 7 =================
\section{Laboratorio 12: Principios SOLID}
Se aplicaron los principios SOLID, los cuales complementan la arquitectura DDD previamente definida.

\subsection{O - Open/Closed Principle}
El cálculo de la serie del comprobante utilizaba una condicional rígida (\texttt{switch}). Se delegó esta responsabilidad al propio \texttt{enum}, dejando el sistema abierto a extensión (nuevos comprobantes) pero cerrado a la modificación de los servicios.

\begin{lstlisting}[language=Java, caption=Refactorización OCP usando Enums]
// En la definicion del Enum
public enum TipoComprobante { 
    TICKET("T001"), BOLETA("B001"), FACTURA("F001"); 
    
    private final String serie; 
    TipoComprobante(String serie) { this.serie = serie; } 
    public String getSerie() { return serie; } 
}

// En el servicio de aplicacion (no cambia nunca mas)
String serie = tipo.getSerie();
\end{lstlisting}

\subsection{D - Dependency Inversion y I - Interface Segregation}
\begin{itemize}
    \item \textbf{DIP:} El servicio de aplicación inyecta \texttt{ProductoRepositorio} (abstracción pura del dominio), mientras que \texttt{ProductoRepositorioImpl} es quien interactúa con la infraestructura de JPA.
    \item \textbf{ISP:} Los contratos de repositorios están altamente segregados. Un caso de uso de finanzas solo consume \texttt{CierreCajaRepositorio} sin acoplarse a los métodos de ventas o inventario.
\end{itemize}

% ================= SECCIÓN 8 =================
\section{Tecnologías y Despliegue}
El sistema está construido sobre el ecosistema Java 17 y Spring Boot 3.3. 

Para su despliegue local (rama \textit{desarrollo}), el aplicativo se configura con una base de datos en memoria H2 (\texttt{jdbc:h2:mem:posdb}), permitiendo ejecución sin configuraciones externas mediante:
\begin{lstlisting}[language=bash]
./mvnw spring-boot:run
\end{lstlisting}

\vspace{0.5cm}
\textbf{Usuarios de prueba configurados:}
\begin{itemize}
    \item Administrador: \texttt{carlos} / \texttt{admin123}
    \item Cajero: \texttt{ana} / \texttt{caja123}
    \item Contador: \texttt{luis} / \texttt{conta123}
\end{itemize}

\end{document}
