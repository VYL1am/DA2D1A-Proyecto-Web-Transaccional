# Opciones óptimas para Hito 2: Creación BBDD y Configuración
Ajustado al diseño del PDF del curso (ENUM directamente en la tabla libro).

---

## 🎯 Enfoque alineado con el PDF del curso

El PDF del curso muestra un diseño más sencillo con **ENUM directamente en la tabla `libo`**, sin tablas separadas de género o herencia JPA compleja. Este es el enfoque **"clásico"** que el profesor espera ver en el Hito 2.

---

## 1. **Script SQL Inicial (según diseño PDF)**

Este es el script exacto que elPDF muestra, adaptado a la base MariaDB:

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

-- Tabla principal LIBRO - CON ENUM PARA TIPO (según PDF)
CREATE TABLE LIBRO (
    isbn              VARCHAR(20)    NOT NULL,
    tipo              ENUM('NOVELA','COMIC','MANGA','REVISTA') NOT NULL,
    nombre            VARCHAR(200)   NOT NULL,
    autor             VARCHAR(150)   NOT NULL,
    editorial         VARCHAR(100)   NOT NULL,
    sinopsis          TEXT,
    precio            DECIMAL(8,2)   NOT NULL,
    stock             INT            NOT NULL DEFAULT 0,
    favorito          BOOLEAN        NOT NULL DEFAULT FALSE,
    portada           VARCHAR(255),
    PRIMARY KEY (isbn)
);

-- Tabla AUTOR (para relación Many-to-Many)
CREATE TABLE AUTOR (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    NOMBRE VARCHAR(150) NOT NULL
);

-- Tabla intermedia LIBRO_AUTOR (Muchos a Muchos)
CREATE TABLE LIBRO_AUTOR (
    LIBRO_ISBN VARCHAR(20),
    AUTOR_ID   INT,
    PRIMARY KEY (LIBRO_ISBN, AUTOR_ID),
    FOREIGN KEY (LIBRO_ISBN) REFERENCES LIBRO(isbn),
    FOREIGN KEY (AUTOR_ID) REFERENCES AUTOR(ID)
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

## 2. **Características de este diseño**

### Ventajas (por qué el PDF lo usa):

| Característica | Beneficio |
|----------------|------------|
| **ENUM `tipo` en la tabla `libro`** | Sencillo, directo, fácil de entender para un hito introductorio |
| **ISBN como Primary Key** | Identificador natural para libros, muy usado en librerías |
| **Sin herencia JPA compleja** | Más fácil de mapear al principio, se centra en los conceptos básicos |
| **ENUM en `usuario.tipo`** | Tipos de usuario claros (CLIENTE/TRABAJADOR) |
| **Decimals para precios** | `DECIMAL(8,2)` es el tipo correcto para dinero en BD |

### Desventajas (limitaciones para proyectos futuros):

- Los ENUMs son **diffíciles de cambiar** después (hay que alterar la tabla)
- No hay normalización de géneros (todos los strings repetidos)
- No se pueden añadir nuevos tipos sin `ALTER TABLE`
- El modelo no escala tan bien como el enfoque con tablas separadas

---

## 3. **Entidades Java correspondientes**

Como el SQL usa ENUMs directamente, las entidades Java son más simples:

### Entidad `Libro.java`:

```java
@Entity
@Table(name = "LIBRO")
@NamedNativeQuery(
    name = "Libro.findAllOrderByType",
    query = "SELECT * FROM LIBRO ORDER BY FIELD(tipo, 'NOVELA', 'COMIC', 'MANGA', 'REVISTA')",
    resultClass = Libro.class
)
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
    private String autor;
    
    @Column(name = "editorial", length = 100, nullable = false)
    private String editorial;
    
    @Column(name = "sinopis", columnDefinition = "TEXT")
    private String sinonis;
    
    @Column(name = "precio", nullable = false, precision = 8, scale = 2)
    private double precio;
    
    @Column(name = "stock", nullable = false, columnDefinition = "DEFAULT 0")
    private int stock;
    
    @Column(name = "favorito", nullable = false, columnDefinition = "DEFAULT FALSE")
    private boolean favorito;
    
    @Column(name = "portada", length = 255)
    private String portada;
    
    // Getters, setters, constructores...
    
    // Enum anidado o importado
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

### Entidad `Autor.java`:

```java
@Entity
@Table(name = "AUTOR")
public class Autor {
    
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "NOMBRE", length = 150, nullable = false, unique = true)
    private String nombre;
    
    // Getters, setters, constructores...
    
    @ManyToMany(mappedBy = "autores")
    private Set<Libro> libros = new HashSet<>();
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

## 4. **Resumen comparativo**

| Enfoque | Cuándo usarlo |
|---------|---------------|
| **ENUM directo en tabla** (PDF/Hito 2) | **Primer hito, proyectos sencillos, profesorado que espera este patrón.** Fácil de implementar, entiende el profesor. |
| **Tabla de géneros separada + @ManyToMany** | Proyectos más grandes, se necesita normalizar géneros, se van a añadir muchos géneros nuevos. |
| **Herencia JPA (SINGLE_TABLE/JOINED)** | Cuando el modelo de dominio tiene sub-tipos con comportamientos diferentes (lo que veríamos en Hito 3 o 4). |

---

## 5. **Plan de acción actualizado para Hito 2**

1. **📄 Ejecutar script SQL** anterior en MariaDB (crea BD con ENUMs directos)
2. **🐍 Crear entidades Java** con `@Enumerated(EnumType.STRING)` para los ENUMs
3. **⚙️ Configurar hibernate.cfg.xml** con `hbm2ddl.auto=update`
4. **🔑 Insertar datos de prueba** con los valores de ENUM válidos:
   - `tipo`: 'NOVELA', 'COMIC', 'MANGA', 'REVISTA'
   - `usuario.tipo`: 'CLIENTE', 'TRABAJADOR'
   - `compra.estado`: 'PENDIENTE', 'COMPLETADO', 'CANCELADO'
5. **🧪 Probar la aplicación** insertando libros con diferentes tipos

Este enfoque **alinea perfectamente** con lo que el PDF del curso muestra y será lo que el profesor espera ver en el Hito 2. Es el camino más corto para tener un proyecto funcional y aprobado.

¿Necesitas que te ayude a crear el archivo `hibernate.cfg.xml` con la configuración exacta para que reconozca los ENUMs, o tienes todo bajo control?