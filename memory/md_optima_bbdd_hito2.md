# Opciones óptimas para Hito 2: Creación BBDD y Configuración

Basado en el proyecto actualizado (e-commerce librería en línea, sin préstamos/biblioteca).

---

## 🎯 Enfoque recomendado: JPA Full + SQL Script + Inheritance Mapping

Para un proyecto de tienda online de libros, el aprendizaje máximo viene de combinar mapeo objeto-relacional tradicional con scripts SQL manuales.

---

### 1. Entidades con Herencia JPA (Nuevo enfoque tienda)

El dominio ahora es:

```
USUARIO (CLIENTE / TRABAJADOR)
    └── COMPRA (1:1 USUARIO)

LIBRO (abstracto)
├── NOVELA
├── HISTORIETA
│   ├── COMIC
│   └── MANGA
└── REVISTA
```

**Estrategia recomendada: `SINGLE_TABLE`** (más sencilla para e-commerce)
- Una sola tabla `LIBRO` con columna `TIPO`
- Más fácil de consultar y recorrer
- Ideal para catálogo de tienda

```java
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING)
public abstract class Libro {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Integer id;
    private String isbn;
    private String nombre;
    private String sinonis;
    private double precio;
    private int stock;
    private boolean favorito;
    private String tipo; // Novela, Comic, Manga, Revista
    // DiscriminatorValue se pone en cada sub-clase
}
```

---

### 2. Script SQL inicial (adaptado a tienda)

```sql
CREATE DATABASE IF NOT EXISTS alejandria;
USE alejandria;

-- Géneros/catálogos
CREATE TABLE GENERO (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    NOMBRE VARCHAR(50) NOT NULL UNIQUE
);

INSERT INTO GENERO (NOMBRE) VALUES ('Fantasía'), ('Ciencia Ficción'), 
    ('Infantil'), ('Terror'), ('Romance'), ('Manga');

-- Usuarios
CREATE TABLE USUARIO (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    NOMBRE COMPLETO VARCHAR(100) NOT NULL,
    CORREO ELECTRONICO VARCHAR(100) UNIQUE NOT NULL,
    TELEFONO VARCHAR(20),
    DIRECCION VARCHAR(200),
    CONTRASENA VARCHAR(100) NOT NULL,
    TIPO ENUM('CLIENTE', 'TRABAJADOR') DEFAULT 'CLIENTE',
    FECHA_REGISTRO DATE DEFAULT CURRENT_DATE
);

-- Carrito (por sesión)
-- Se suele manejar en la aplicación Java, no en BD permanente

-- Compras
CREATE TABLE COMPRA (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    USUARIO_ID INT,
    FECHA DATE NOT NULL,
    TOTAL DOUBLE NOT NULL,
    ESTADO ENUM('PENDIENTE', 'COMPLETADO', 'CANCELADO') DEFAULT 'PENDIENTE',
    FOREIGN KEY (USUARIO_ID) REFERENCES USUARIO(ID)
);

-- Línea de compra (detalle)
CREATE TABLE LINEA_COMPRA (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    COMPRA_ID INT,
    LIBRO_ID INT,
    CANTIDAD INT NOT NULL,
    PRECIO_UNITARIO DOUBLE NOT NULL,
    FOREIGN KEY (COMPRA_ID) REFERENCES COMPRA(ID),
    FOREIGN KEY (LIBRO_ID) REFERENCES LIBRO(ID)
);

-- Libro (con herencia SINGLE_TABLE)
CREATE TABLE LIBRO (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    ISBN VARCHAR(20) UNIQUE,
    NOMBRE VARCHAR(100) NOT NULL,
    SINOPIS TEXT,
    EDITORIAL VARCHAR(100),
    PRECIO DOUBLE NOT NULL,
    STOCK INT DEFAULT 0,
    FAVORITO BOOLEAN DEFAULT FALSE,
    TIPO VARCHAR(20) NOT NULL, -- 'NOVELA', 'COMIC', 'MANGA', 'REVISTA'
    GENERO_ID INT,
    UNIVERSO VARCHAR(50),     -- Para Comic
    GENERO_MANGA VARCHAR(50), -- Para Manga
    EDICION VARCHAR(20),      -- Para Novela
    FOREIGN KEY (GENERO_ID) REFERENCES GENERO(ID)
);

-- Relación Libro-Autor (Muchos a Muchos)
CREATE TABLE LIBRO_AUTOR (
    LIBRO_ID INT,
    AUTOR_ID INT,
    PRIMARY KEY (LIBRO_ID, AUTOR_ID),
    FOREIGN KEY (LIBRO_ID) REFERENCES LIBRO(ID),
    FOREIGN KEY (AUTOR_ID) REFERENCES AUTOR(ID)
);

CREATE TABLE AUTOR (
    ID INT PRIMARY KEY AUTO_INCREMENT,
    NOMBRE VARCHAR(100) NOT NULL
);
```

---

### 3. Configuración Maven & Hibernate

#### `hibernate.cfg.xml`:

```xml
<hibernate-configuration>
    <session-factory>
        <property name="connection.driver_class">org.mariadb.jdbc.Driver</property>
        <property name="connection.url">jdbc:mariadb://localhost:3306/alejandria</property>
        <property name="connection.username">root</property>
        <property name="connection.password">alumno</property>
        
        <!-- Hito 2: update para que cree las tablas automáticamente -->
        <property name="hibernate.hbm2ddl.auto">update</property>
        
        <property name="dialect">org.hibernate.dialect.MySQLDialect</property>
        <property name="show_sql">true</property>
        <property name="format_sql">true</property>
        
        <mapping package="com.alejandria.modelo" />
    </session-factory>
</hibernate-configuration>
```

#### Dependencias en `pom.xml` (ya tienes, verificar versiones):

```xml
<dependency>
    <groupId>org.hibernate</groupId>
    <artifactId>hibernate-core</artifactId>
    <version>7.4.10.Final</version>
</dependency>
<dependency>
    <groupId>org.mariadb.jdbc</groupId>
    <artifactId>mariadb-java-client</artifactId>
    <version>4.0.0</version>
</dependency>
```

---

### 4. Entidades Java clave

#### Entidad Usuario.java:

```java
@Entity
@Table(name = "USUARIO")
public class Usuario {
    
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "NOMBRE_COMPLETO", nullable = false, length = 100)
    private String nombreCompleto;
    
    @Column(name = "CORREO_ELECTRONICO", unique = true, nullable = false, length = 100)
    private String correoElectronico;
    
    @Column(name = "TELEFONO", length = 20)
    private String telefono;
    
    @Column(name = "DIRECCION", length = 200)
    private String direccion;
    
    @Column(name = "CONTRASENA", nullable = false, length = 100)
    private String password;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO")
    private TipoUsuario tipo; // CLIENTE o TRABAJADOR
    
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL)
    private List<Compra> compras = new ArrayList<>();
    
    // Getters, setters, constructores...
}
```

#### Entidad Libro.java:

```java
@Entity
@Table(name = "LIBRO")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING)
public abstract class Libro {
    
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "ISBN", unique = true, length = 20)
    private String isbn;
    
    @Column(name = "NOMBRE", nullable = false, length = 100)
    private String nombre;
    
    @Column(name = "SINOPIS", columnDefinition = "TEXT")
    private String sinonis;
    
    @Column(name = "PRECIO", nullable = false)
    private double precio;
    
    @Column(name = "STOCK", nullable = false, defaultValue = "0")
    private int stock;
    
    @Column(name = "FAVORITO")
    private boolean favorito;
    
    @Column(name = "TIPO", nullable = false, length = 20)
    private String tipo; // Novela, Comic, Manga, Revista
    
    @ManyToOne
    @JoinColumn(name = "GENERO_ID")
    private Genero genero;
    
    @ManyToMany
    @JoinTable(name = "LIBRO_AUTOR", 
        joinColumns = @JoinColumn(name = "LIBRO_ID"),
        inverseJoinColumns = @JoinColumn(name = "AUTOR_ID"))
    private Set<Autor> autores = new HashSet<>();
    
    // Getters, setters...
}
#### Entidad Compra.java:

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
    
    @Column(name = "TOTAL", nullable = false)
    private double total;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO")
    private EstadoCompra estado; // PENDIENTE, COMPLETADO, CANCELADO
    
    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL)
    private List<LineaCompra> lineas = new ArrayList<>();
    
    // Getters, setters...
}
```

---

### 5. ¿Por qué este enfoque es óptimo para aprender?

| Concepto | Aplicación en tu Proyecto |
|----------|--------------------------|
| **SINGLE_TABLE inheritance** | Más sencillo para catálogo de tienda; aprendes @DiscriminatorColumn |
| **@ManyToMany Libro-Autor** | Patrón extremadamente común en e-commerce/librerías |
| **@OneToMany Compra - LineaCompra** | Modela la transacción real de tu tienda |
| **Script SQL manual** | Tienes control total sobre la BBDD (requisito del Hito 2) |
| **hbm2ddl.auto=update** | Desarrollo iterativo: agregas campos, Hibernate los añade |
| **Enumerados con @Enumerated** | Aprendes a mapear tipos Java a VARCHAR en BD |
| **Cascade types** | Entender cuándo se propagan los guardados/eliminados |

---

### 6. Plan de acción para Hito 2 (versión tienda)

1. **Día 1**: Ejecutar script SQL anterior en MariaDB (crear BD, tablas básicas)
2. **Día 2**: Crear entidades Java: `Usuario`, `Autor`, `Genero` (catálogo)
3. **Día 3**: Crear entidad `Libro` abstracta con herencia `SINGLE_TABLE`
4. **Día 4**: Crear sub-entidades: `Novela`, `Comic`, `Manga`, `Revista`
5. **Día 5**: Crear entidades `Compra` y `LineaCompra` (el núcleo transaccional)
6. **Día 6**: Probar con `mvn spring-boot:run` o `mvn jetty:run`
7. **Día 7**: Insertar datos de prueba y verificar que todo mapea bien

---

### 7. Diferencias clave vs la versión "biblioteca"

| Aspecto | Biblioteca (descartado) | Tienda (actual) |
|---------|------------------------|-----------------|
| **Relación Libro-Usuario** | préstamo (1 usuario + muchos libros temporalmente) | compra (1 usuario + muchas compras permanentes) |
| **Tabla central** | PRESTAMO | COMPRA + LINEA_COMPRA |
| **Stock** | No necesario o ilimitado | Crítico para e-commerce |
| **Historial** | Préstamos activos/devueltos | Historial de todas las compras |
| **Reserva** | Posible feature | Feature opcional / futuro |

---

**Resumen:** Para tu Hito 2, enfócate en:
1. ✅ Script SQL manual con tablas `USUARIO`, `LIBRO`, `COMPRA`, `LINEA_COMPRA`
2. ✅ Entidades Java con JPA y herencia `SINGLE_TABLE`
3. ✅ Relación `@ManyToMany` Libro-Autor
4. ✅ Configuración Maven/Hibernate con `hbm2ddl.auto=update`

Esto te dará una base sólida en persistencia relacional aplicada a una tienda real.

¿Quieres que profundice en el diseño de la entidad `Compra` o en el mapping de alguna sub-clase de `Libro` en particular?