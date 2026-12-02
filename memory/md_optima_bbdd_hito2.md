# Opciones óptimas para Hito 2: Creación BBDD y Configuración
**Alineado exactamente con el PDF del curso** - `autor` es un atributo String en Libro, no clase separada.

---

## 🎯 Enfoque exacto según PDF del curso

El PDF muestra un diseño **plano y directo** para el Hito 2:

- `autor` = **String** (atributo simple en Libro)
- Sin tabla `AUTOR` separada
- Sin relación Many-to-Many
- ENUM directo en tabla `libro` para `tipo`
- ISBN como Primary Key

---

## 1. **Script SQL Inicial (exacto según PDF)**

```sql
CREATE DATABASE IF NOT EXISTS alejandria;
USE alejandria;

-- Tabla USUARIO (clientes y trabajadores)
CREATE TABLE USUARIO (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    NOMBRE_COMPLETO VARCHAR(100) NOT NULL,
    CORREO_ELECTRONICO VARCHAR(100) UNIQUE NOT NULL,
    TELEFONO VARCHAR(20),
    DIRECCION VARCHAR(200),
    CONTRASENA VARCHAR(100) NOT NULL,
    TIPO ENUM('CLIENTE', 'TRABAJADOR') DEFAULT 'CLIENTE',
    FECHA_REGISTRO DATE DEFAULT CURRENT_DATE
);

-- Tabla principal LIBRO - EXACTO SEGÚN PDF
CREATE TABLE LIBRO (
    isbn              VARCHAR(20)    NOT NULL,
    tipo              ENUM('NOVELA','COMIC','MANGA','REVISTA') NOT NULL,
    nombre            VARCHAR(200)   NOT NULL,
    autor             VARCHAR(150)   NOT NULL,    -- ← SOLO STRING, no FK
    editorial         VARCHAR(100)   NOT NULL,
    sinopsis          TEXT,
    precio            DECIMAL(8,2)   NOT NULL,
    stock             INT            NOT NULL DEFAULT 0,
    favorito          BOOLEAN        NOT NULL DEFAULT FALSE,
    portada           VARCHAR(255),
    PRIMARY KEY (isbn)
);

-- Tabla COMPRA (transaccional - núcleo de la tienda)
CREATE TABLE COMPRA (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    USUARIO_ID INT NOT NULL,
    FECHA DATE NOT NULL,
    TOTAL DECIMAL(10,2) NOT NULL DEFAULT 0,
    ESTADO ENUM('PENDIENTE', 'COMPLETADO', 'CANCELADO') DEFAULT 'PENDIENTE',
    FOREIGN KEY (USUARIO_ID) REFERENCES USUARIO(ID)
);

-- Tabla LINEA_COMPRA (detalle de qué libros hay en cada compra)
CREATE TABLE LINEA_COMPRA (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    COMPRA_ID INT NOT NULL,
    LIBRO_ISBN VARCHAR(20) NOT NULL,
    CANTIDAD INT NOT NULL DEFAULT 1,
    PRECIO_UNITARIO DECIMAL(8,2) NOT NULL DEFAULT 0,
    FOREIGN KEY (COMPRA_ID) REFERENCES COMPRA(ID),
    FOREIGN KEY (LIBRO_ISBN) REFERENCES LIBRO(isbn)
);
```

---

## 2. **Entidades Java (simples, sin relaciones complejas)**

### Entidad `Libro.java`:

```java
@Entity
@Table(name = "LIBRO")
public class Libro {
    
    @Id
    @Column(name = "isbn", length = 20, nullable = false, unique = true)
    private String isbn;
    
    @Column(name = "tipo", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private TipoLibro tipo;
    
    @Column(name = "nombre", length = 200, nullable = false)
    private String nombre;
    
    @Column(name = "autor", length = 150, nullable = false)
    private String autor;        // ← SOLO STRING, como en el PDF
    
    @Column(name = "editorial", length = 100, nullable = false)
    private String editorial;
    
    @Column(name = "sinopsis", columnDefinition = "TEXT")
    private String sinopsis;
    
    @Column(name = "precio", nullable = false, precision = 8, scale = 2)
    private double precio;
    
    @Column(name = "stock", nullable = false, columnDefinition = "DEFAULT 0")
    private int stock;
    
    @Column(name = "favorito", nullable = false, columnDefinition = "DEFAULT FALSE")
    private boolean favorito;
    
    @Column(name = "portada", length = 255)
    private String portada;
    
    // Getters, setters, constructores...
    
    public enum TipoLibro {
        NOVELA, COMIC, MANGA, REVISTA
    }
}
```

### Entidad `Usuario.java`:

```java
@Entity
@Table(name = "USUARIO")
public class Usuario {
    
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "NOMBRE_COMPLETO", length = 100, nullable = false)
    private String nombreCompleto;
    
    @Column(name = "CORREO_ELECTRONICO", unique = true, length = 100, nullable = false)
    private String correoElectronico;
    
    @Column(name = "TELEFONO", length = 20)
    private String telefono;
    
    @Column(name = "DIRECCION", length = 200)
    private String direccion;
    
    @Column(name = "CONTRASENA", length = 100, nullable = false)
    private String password;
    
    @Column(name = "TIPO", length = 20, nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoUsuario tipo; // CLIENTE o TRABAJADOR
    
    @Column(name = "FECHA_REGISTRO")
    private Date fechaRegistro;
    
    // Getters, setters...
    
    public enum TipoUsuario {
        CLIENTE, TRABAJADOR
    }
}
```

### Entidad `Compra.java`:

```java
@Entity
@Table(name = "COMPRA")
public class Compra {
    
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne
    @JoinColumn(name = "USUARIO_ID", nullable = false)
    private Usuario usuario;
    
    @Column(name = "FECHA", nullable = false)
    private Date fecha;
    
    @Column(name = "TOTAL", nullable = false, precision = 10, scale = 2)
    private double total;
    
    @Column(name = "ESTADO", length = 20, nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoCompra estado; // PENDIENTE, COMPLETADO, CANCELADO
    
    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL)
    private List<LineaCompra> lineas = new ArrayList<>();
    
    // Getters, setters...
    
    public enum EstadoCompra {
        PENDIENTE, COMPLETADO, CANCELADO
    }
}
```

### Entidad `LineaCompra.java`:

```java
@Entity
@Table(name = "LINEA_COMPRA")
public class LineaCompra {
    
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne
    @JoinColumn(name = "COMPRA_ID", nullable = false)
    private Compra compra;
    
    @ManyToOne
    @JoinColumn(name = "LIBRO_ISBN", nullable = false)
    private Libro libro;
    
    @Column(name = "CANTIDAD", nullable = false)
    private int cantidad;
    
    @Column(name = "PRECIO_UNITARIO", precision = 8, scale = 2, nullable = false)
    private double precioUnitario;
    
    // Getters, setters...
}
```

---

## 3. **Por qué este diseño es el correcto para Hito 2**

| Característica del PDF | Implementación en Hito 2 |
|------------------------|--------------------------|
| `autor` = String | `private String autor;` en Libro |
| `tipo` = ENUM | `@Enumerated(EnumType.STRING) TipoLibro tipo;` |
| `isbn` = PK | `@Id @Column(name="isbn") String isbn;` |
| `precio` = DECIMAL(8,2) | `@Column(precision=8, scale=2) double precio;` |
| Sin tabla autor | No crear entidad Autor ni tabla AUTOR |
| Sin relación libro-autor | No usar @ManyToMany, @JoinTable |

---

## 4. **Resumen: Lo que NO hacer (errores comunes)**

| ❌ Error común | ✅ Lo correcto (según PDF) |
|---------------|--------------------------|
| Crear entidad `Autor` | No existe, es solo String en Libro |
| Tabla `AUTOR` separada | No crear |
| Relación `@ManyToMany` Libro-Autor | No usar |
| Herencia JPA compleja | No necesaria para Hito 2 |
| Tabla `GENERO` separada | No existe en PDF |

---

## 5. **Plan de acción para Hito 2 (versión final PDF)**

1. **📄 Ejecutar script SQL** en MariaDB (crea tablas exactas del PDF)
2. **🐍 Crear 4 entidades Java**: `Usuario`, `Libro`, `Compra`, `LineaCompra`
3. **🔑 Usar `@Enumerated(EnumType.STRING)`** para `tipo`, `usuario.tipo`, `compra.estado`
4. **⚙️ Configurar `hibernate.cfg.xml`** con `hbm2ddl.auto=update`
5. **🧪 Probar** insertando libros con tipos válidos: 'NOVELA', 'COMIC', 'MANGA', 'REVISTA'

---

## 6. **Datos de prueba válidos**

```sql
-- Insertar libros de prueba (usando los ENUMs exactos)
INSERT INTO LIBRO (isbn, tipo, nombre, autor, editorial, precio, stock, favorito) VALUES
('9788497591234', 'NOVELA', 'Cien años de soledad', 'Gabriel García Márquez', 'Debolsillo', 12.95, 50, true),
('9788408123456', 'COMIC', 'Batman: Year One', 'Frank Miller', 'ECC Ediciones', 24.90, 25, false),
('9788467912345', 'MANGA', 'Attack on Titan 1', 'Hajime Isayama', 'Norma Editorial', 8.50, 30, true),
('9788412345678', 'REVISTA', 'National Geographic Enero 2025', 'Varios', 'RBA Revistas', 5.95, 100, false);
```

---

Este diseño **coincide exactamente** con lo que muestra el PDF del curso para el Hito 2. Es simple, directo, y es lo que el profesor espera ver. No hay clases `Autor` ni relaciones complejas - solo 4 entidades principales con `autor` como String en `Libro`.