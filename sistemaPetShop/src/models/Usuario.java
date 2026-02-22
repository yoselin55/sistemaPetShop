package models;

// Esta clase representa la TABLA "usuarios" de la base de datos.
// Cada atributo de esta clase corresponde a una columna real en esa tabla.
public class Usuario {

    private int id;                 // Columna "id": identificador único del usuario
    private String usuario;         // Columna "usuario": nombre de inicio de sesión
    private String nombreMostrar;   // Columna "nombre_mostrar": nombre visible en el sistema
    private String passwordHash;    // Columna "password_hash": contraseña encriptada
    private String rol;             // Columna "rol": tipo de usuario (admin, vendedor, etc.)
    private String creadoEn;        // Columna "creado_en": fecha de registro

    // Constructor vacío: útil para frameworks, cargar datos, o crear un objeto vacío
    public Usuario() {}

    // Constructor completo: permite crear un usuario con todos sus datos
    public Usuario(int id, String usuario, String nombreMostrar,
                   String passwordHash, String rol, String creadoEn) {
        this.id = id;
        this.usuario = usuario;
        this.nombreMostrar = nombreMostrar;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.creadoEn = creadoEn;
    }

    // Métodos GET y SET: permiten leer y modificar cada atributo

    public int getId() { return id; }                    // Obtener ID
    public void setId(int id) { this.id = id; }          // Modificar ID

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getNombreMostrar() { return nombreMostrar; }
    public void setNombreMostrar(String nombreMostrar) { this.nombreMostrar = nombreMostrar; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getCreadoEn() { return creadoEn; }
    public void setCreadoEn(String creadoEn) { this.creadoEn = creadoEn; }

}
