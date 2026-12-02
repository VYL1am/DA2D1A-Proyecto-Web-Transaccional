# DA2D1A-Proyecto Web Transaccional
Trabajo grupal organizado por Ernesto

E-COMMERCE LIBRERÍA EN LÍNEA

TRABAJO ERNESTO IDEA PRINCIPAL

---

## 1. Jerarquía de libros

### Libro *(abstracta)*

| Atributo | Tipo | Descripción |
|---|---|---|
| isbn | String | Identificador único |
| nombre | String | Título del libro |
| autor | String | Autor |
| editorial | String | Editorial |
| sinopsis | String | Descripción |
| precio | double | Precio de venta |
| stock | int | Stock disponible |
| favorito | boolean | ¿Libro favorito? |

### Sub-tipos de libro

| Sub-clase | Atributos adicionales |
|---|---|
| **Novela** | edicion, idiomaOriginal |
| **Historieta** (abstracta) | numeroVolumenes |
| **Comic** | universo (MARVEL, DC, INDEPENDIENTES) |
| **Manga** | generoManga (ACCIÓN, ISEKAI, MECHA, TERROR, ROMANCE) |
| **Revista** | tematica, periodicidad (SEMANAL, QUINCENAL, MENSUAL, ANUAL) |

### Árbol de herencia

```
Libro
├── Novela
├── Historieta
│   ├── Comic
│   └── Manga
└── Revista
```

---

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

---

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

---

## 4. Carrito

### Carrito

| Atributo | Tipo |
|---|---|
| fecha | Date |
| lineaCarrito | HashMap<String, LineaCarrito> |

### LineaCarrito

| Atributo | Tipo |
|---|---|
| libro | Libro |
| cantidad | int |

**Relación:** Carrito → LineaCarrito

---

## 5. Compra

### Compra

| Atributo | Tipo |
|---|---|
| idCompra | String |
| fecha | Date |
| total | double |
| estado | String (PENDIENTE, COMPLETADO, CANCELADO) |

### LineaCompra

| Atributo | Tipo |
|---|---|
| cantidad | int |
| precioUnitario | double |

**Relación:** Compra → LineaCompra

---

## 6. Reserva *(opcional / futuro)*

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

---

## FUNCIONALIDADES

- CONSULTAR LISTADO DE LIBROS
- DETALLES DEL LIBRO
- FILTRAR POR CARACTERÍSTICAS
- COMPRAR LIBROS
- RESERVAR LIBROS
- CREAR USUARIO PARA PODER COMPRAR
- USUARIO PUEDE ELIMINAR SU CUENTA
- GESTIÓN USUARIOS
- LOS CLIENTES PODRÁN MODIFICAR SUS DATOS DE REGISTRO
- LOS EMPLEADOS PODRÁN MODIFICAR EL LISTADO DE LIBROS

---

## NO FUNCIONALIDADES

- GENERADOR CONTRASEÑAS AUTOMÁTICAS
- CIFRADO DE CONTRASEÑAS CON HASH

TECNOLOGÍAS: JAVASCRIPT

---

## DESIGNACION DE ROLES

- COORDINADOR : ALEJANDRO
- FRONTEND : FIORELA
- BACKEND : ALEJANDRO
- BASE DE DATOS : LIAM