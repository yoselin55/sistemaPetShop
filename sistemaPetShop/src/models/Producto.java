package models;

/**
 * Clase modelo que representa la tabla "productos" de la base de datos.
 * Cada atributo corresponde a una columna en la tabla.
 */
public class Producto {

    // ──────────── COLUMNAS DE LA TABLA PRODUCTOS ────────────

    private int id;              // Columna "id": identificador único del producto
    private int categoriaId;     // Columna "categoria_id": relación con la tabla categorías (FK)
    private String codigo;       // Columna "codigo": código interno del producto
    private String nombre;       // Columna "nombre": nombre del producto
    private String descripcion;  // Columna "descripcion": detalle del producto
    private double precio;       // Columna "precio": precio unitario del producto
    private int stock;           // Columna "stock": cantidad disponible
    private int activo;          // Columna "activo": 1 activo / 0 inactivo (estado del producto)
    private String creadoEn;     // Columna "creado_en": fecha de registro del producto

    // ──────────── CONSTRUCTOR VACÍO ────────────
    // Necesario para instanciar objetos sin datos o para frameworks (ej: JDBC, JSON)
    public Producto() {}


    //  CONSTRUCTOR COMPLETO
    // Se usa cuando se quiere crear el producto con todos sus datos.
    public Producto(int id, int categoriaId, String codigo, String nombre,
                    String descripcion, double precio, int stock,
                    int activo, String creadoEn) {

        // "this" asigna los valores recibidos a los atributos del objeto
        this.id = id;
        this.categoriaId = categoriaId;
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.activo = activo;
        this.creadoEn = creadoEn;
    }


    // ──────────── GETTERS AND SETTERS ────────────
    // Permiten leer (get) y modificar (set) los valores de los atributos
    // Encapsulación: evita acceder directamente a las variables

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCategoriaId() { return categoriaId; }
    public void setCategoriaId(int categoriaId) { this.categoriaId = categoriaId; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getActivo() { return activo; }
    public void setActivo(int activo) { this.activo = activo; }

    public String getCreadoEn() { return creadoEn; }
    public void setCreadoEn(String creadoEn) { this.creadoEn = creadoEn; }
}
