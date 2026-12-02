# DA2D1A-Proyecto Web Transaccional
Trabajo grupal organizado por Ernesto

TRABAJO ERNESTO IDEA PRINCIPAL

BIBLIOTECA:

======================================================================
1. JERARQUÍA DE LIBROS
======================================================================

Libro (abstracta)
  - isbn: String
  - nombre: String
  - autor: String
  - editorial: String
  - sinopsis: String
  - precio: int
  - stock: int
  - favorito: boolean

Novela (hereda de Libro)
  - edicion: String
  - idiomaOriginal: String

Historieta (abstracta, hereda de Libro)
  - numeroVolumenes: int

Revista (hereda de Libro)
  - tematica: String
  - periodicidad: Periodicidad

Comic (hereda de Historieta)
  - universo: Universo

Manga (hereda de Historieta)
  - generoManga: GeneroManga

----------------------------------------------------------------------
Árbol de herencia:

  Libro
   |-- Novela
   |-- Historieta
   |     |-- Comic
   |     `-- Manga
   `-- Revista

======================================================================
2. ENUMERACIONES
======================================================================

<<enumeration>> Periodicidad
  - SEMANAL
  - QUINCENAL
  - MENSUAL
  - ANUAL

<<enumeration>> Universo
  - MARVEL
  - DC
  - INDEPENDIENTES

<<enumeration>> GeneroManga
  - ACCIÓN
  - ISEKAI
  - MECHA
  - TERROR
  - ROMANCE

<<enumeration>> EstadoReserva
  - PENDIENTE
  - CANCELADA
  - DISPONIBLE
  - COMPLETADA
  - CADUCADA

======================================================================
3. USUARIOS
======================================================================

Cliente
  - nombreCompleto: String
  - correoElectronico: String
  - telefono: String
  - contraseña: String
  - direccion: String

Empleado
  - id: String
  - contraseña: String
  - nombreCompleto: String

======================================================================
4. CARRITO
======================================================================

Carrito
  - fecha: Date
  - lineaCarrito: HashMap<String, LineaCarrito>

LineaCarrito
  - libro: Cantidad
  - cantidad: int

Relación: Carrito -> LineaCarrito

======================================================================
5. COMPRA
======================================================================

Compra
  - idCompra: String
  - fecha: Date
  - total: double
  - estado: String

LineaCompra
  - cantidad: int
  - precioUnitario: double

Relación: Compra -> LineaCompra

======================================================================
6. RESERVA
======================================================================

Reserva
  - idReserva: String
  - cliente: Cliente
  - libro: Libro
  - fechaReserva: Date
  - fechaLimite: Date
  - fechaDisponible: Date
  - estado: EstadoReserva

Relación: Reserva -> EstadoReserva

===========================================================

FUNCIONALES

CONSULTAR LISTADO DE LIBROS

DETALLES DEL LIBRO

FILTRAR POR CARACTERISTICAS

COMPRAR LIBROS

RESERVAR LIBROS

CREAR USUARIO PARA PODER COMPRAR

USUARIO PUEDE ELIMINAR SU CUENTA

GESTIÓN USUARIOS

LOS CLIENTES PODRÁN MODIFICAR SUS DATOS DE REGISTRO

LOS EMPLEADOS PODRÁN MODIFICAR EL LISTADO DE LIBROS

===========================================================
===========================================================

NO FUNCIONALES

GENERADOR CONTRASEÑAS AUTOMATICAS

CIFRADO DE CONTRASEÑAS CON HASH

TECONLOGIAS   JAVASCRIPT

===========================================================
===========================================================


DESIGNACION DE ROLES

COORDINADOR : ALEJANDRO

FRONTEND : FIORELA

BACKEND : ALEJANDRO

BASE DE DATOS : LIAM
