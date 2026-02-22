package dao;

import config.Conexion;
import models.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {
    // LISTAR USUARIOS
    // Este método lee TODAS las filas de la tabla 'usuarios'
    // y las convierte en objetos Usuario que luego retorna en una lista.
    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id, usuario, nombre_mostrar, password_hash, rol, creado_en FROM usuarios ORDER BY usuario";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario u = new Usuario();
                // Cada setX() corresponde a una columna de la tabla 'usuarios'
                u.setId(rs.getInt("id"));
                u.setUsuario(rs.getString("usuario"));
                u.setNombreMostrar(rs.getString("nombre_mostrar"));
                u.setPasswordHash(rs.getString("password_hash"));
                u.setRol(rs.getString("rol"));
                u.setCreadoEn(rs.getString("creado_en"));
                lista.add(u); // agregas ese usuario a la lista
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    // OBTENER UN USUARIO POR ID
    // Consulta una sola fila usando el ID (PK de la tabla)
    public Usuario obtenerPorId(int id) {
        String sql = "SELECT id, usuario, nombre_mostrar, password_hash, rol, creado_en FROM usuarios WHERE id = ?";
        Usuario u = null;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);// reemplaza el "?" con el valor del parámetro
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    u = new Usuario();
                    u.setId(rs.getInt("id"));
                    u.setUsuario(rs.getString("usuario"));
                    u.setNombreMostrar(rs.getString("nombre_mostrar"));
                    u.setPasswordHash(rs.getString("password_hash"));
                    u.setRol(rs.getString("rol"));
                    u.setCreadoEn(rs.getString("creado_en"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return u;
    }
    // CREAR USUARIO
    // Inserta una nueva fila en la tabla 'usuarios'
    public boolean crear(Usuario usuario) {
        String sql = "INSERT INTO usuarios (usuario, nombre_mostrar, password_hash, rol) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Valores que vienen del objeto Usuario -> van a la BD
            ps.setString(1, usuario.getUsuario());
            ps.setString(2, usuario.getNombreMostrar());
            ps.setString(3, usuario.getPasswordHash());
            ps.setString(4, usuario.getRol());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                // Recuperar el id autogenerado
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) usuario.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    // ACTUALIZAR USUARIO
    // Modifica los datos de una fila existente (matching por ID)
    public boolean actualizar(Usuario usuario) {
        String sql = "UPDATE usuarios SET usuario = ?, nombre_mostrar = ?, password_hash = ?, rol = ? WHERE id = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getUsuario());
            ps.setString(2, usuario.getNombreMostrar());
            ps.setString(3, usuario.getPasswordHash());
            ps.setString(4, usuario.getRol());
            ps.setInt(5, usuario.getId());// ID del usuario a actualizar
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    // ELIMINAR USUARIO
    // Borra una fila de la tabla usando el ID
    public boolean eliminar(int id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    // AUTENTICAR
    // Busca un usuario usando usuario + password_hash
    // Se usa normalmente para el login
    public Usuario autenticar(String usuarioStr, String passwordHash) {
        String sql = "SELECT id, usuario, nombre_mostrar, password_hash, rol, creado_en FROM usuarios WHERE usuario = ? AND password_hash = ?";
        Usuario u = null;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuarioStr);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    u = new Usuario();
                    u.setId(rs.getInt("id"));
                    u.setUsuario(rs.getString("usuario"));
                    u.setNombreMostrar(rs.getString("nombre_mostrar"));
                    u.setPasswordHash(rs.getString("password_hash"));
                    u.setRol(rs.getString("rol"));
                    u.setCreadoEn(rs.getString("creado_en"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return u;
    }
}
