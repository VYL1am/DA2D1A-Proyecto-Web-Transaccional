# DA2D1A-Proyecto Web Transaccional
Trabajo grupal organizado por Ernesto

TRABAJO ERNESTO IDEA PRINCIPAL

BIBLIOTECA:

## 1. Jerarquía de libros

### Libro *(abstracta)*

| Atributo | Tipo |
|---|---|
| isbn | String |
| nombre | String |
| autor | String |
| editorial | String |
| sinopsis | String |
| precio | int |
| stock | int |
| favorito | boolean |

### Novela *(hereda de Libro)*

| Atributo | Tipo |
|---|---|
| edicion | String |
| idiomaOriginal | String |

### Historieta *(abstracta, hereda de Libro)*

| Atributo | Tipo |
|---|---|
| numeroVolumenes | int |

### Revista *(hereda de Libro)*

| Atributo | Tipo |
|---|---|
| tematica | String |
| periodicidad | Periodicidad |

### Comic *(hereda de Historieta)*

| Atributo | Tipo |
|---|---|
| universo | Universo |

### Manga *(hereda de Historieta)*

| Atributo | Tipo |
|---|---|
| generoManga | GeneroManga |

### Árbol de herencia

```
Libro
├── Novela
├── Historieta
│   ├── Comic
│   └── Manga
└── Revista
```

## 2. Enumeraciones

### Periodicidad

- SEMANAL
- QUINCENAL
- MENSUAL
- ANUAL

### Universo

- MARVEL
- DC
- INDEPENDIENTES

### GeneroManga

- ACCIÓN
- ISEKAI
- MECHA
- TERROR
- ROMANCE

### EstadoReserva

- PENDIENTE
- CANCELADA
- DISPONIBLE
- COMPLETADA
- CADUCADA

## 3. Usuarios

### Cliente

| Atributo | Tipo |
|---|---|
| nombreCompleto | String |
| correoElectronico | String |
| telefono | String |
| contraseña | String |
| direccion | String |

### Empleado

| Atributo | Tipo |
|---|---|
| id | String |
| contraseña | String |
| nombreCompleto | String |

## 4. Carrito

### Carrito

| Atributo | Tipo |
|---|---|
| fecha | Date |
| lineaCarrito | HashMap\<String, LineaCarrito\> |

### LineaCarrito

| Atributo | Tipo |
|---|---|
| libro | Cantidad |
| cantidad | int |

**Relación:** Carrito → LineaCarrito

## 5. Compra

### Compra

| Atributo | Tipo |
|---|---|
| idCompra | String |
| fecha | Date |
| total | double |
| estado | String |

### LineaCompra

| Atributo | Tipo |
|---|---|
| cantidad | int |
| precioUnitario | double |

**Relación:** Compra → LineaCompra

## 6. Reserva

### Reserva

| Atributo | Tipo |
|---|---|
| idReserva | String |
| cliente | Cliente |
| libro | Libro |
| fechaReserva | Date |
| fechaLimite | Date |
| fechaDisponible | Date |
| estado | EstadoReserva |

**Relación:** Reserva → EstadoReserva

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
