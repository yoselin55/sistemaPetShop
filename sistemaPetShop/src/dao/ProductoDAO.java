package dao;

import config.Conexion;
import models.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    // --------------------------------------------------------------------
    // MÉTODO: listar()
    // Trae TODOS los productos de la tabla 'productos'
    // --------------------------------------------------------------------
    public List<Producto> listar() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id, categoria_id, codigo, nombre, descripcion, precio, stock, activo, creado_en " +
                "FROM productos ORDER BY nombre";

        // try-with-resources: abre conexión, prepara consulta y ejecuta
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Recorre cada fila de la BD y la convierte en un objeto Producto
            while (rs.next()) {
                Producto p = mapResultSetToProducto(rs);
                lista.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // --------------------------------------------------------------------
    // MÉTODO: obtenerPorId()
    // Busca un producto por su ID específico
    // --------------------------------------------------------------------
    public Producto obtenerPorId(int id) {
        String sql = "SELECT id, categoria_id, codigo, nombre, descripcion, precio, stock, activo, creado_en " +
                "FROM productos WHERE id = ?";
        Producto p = null;

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id); // pasamos el ID al query

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    p = mapResultSetToProducto(rs); // convertimos la fila en objeto a fila en un Producto
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return p;
    }

    // --------------------------------------------------------------------
    // MÉTODO: buscarPorCodigo()
    // Devuelve un producto según su código único
    // --------------------------------------------------------------------
    public Producto buscarPorCodigo(String codigo) {
        String sql = "SELECT id, categoria_id, codigo, nombre, descripcion, precio, stock, activo, creado_en " +
                "FROM productos WHERE codigo = ?";
        Producto p = null;

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) p = mapResultSetToProducto(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return p;
    }

    // --------------------------------------------------------------------
    // MÉTODO: buscarPorCodigoONombre()
    // Busca por ID exacto o por nombre parecido (modo buscador)
    // --------------------------------------------------------------------
    public Producto buscarPorCodigoONombre(String filtro) {
        String sql = "SELECT id, categoria_id, codigo, nombre, descripcion, precio, stock, creado_en " +
                "FROM productos WHERE CAST(id AS CHAR) = ? OR nombre LIKE ? LIMIT 1";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, filtro);               // buscar ID exacto
            ps.setString(2, "%" + filtro + "%");   // buscar nombres parecidos

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Producto p = new Producto();
                    p.setId(rs.getInt("id"));
                    p.setCategoriaId(rs.getInt("categoria_id"));
                    p.setCodigo(rs.getString("codigo"));
                    p.setNombre(rs.getString("nombre"));
                    p.setDescripcion(rs.getString("descripcion"));
                    p.setPrecio(rs.getDouble("precio"));
                    p.setStock(rs.getInt("stock"));
                    p.setCreadoEn(rs.getString("creado_en"));
                    return p;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // si no encuentra nada
    }

    // --------------------------------------------------------------------
    // MÉTODO: crear()
    // Inserta un nuevo producto en la BD
    // --------------------------------------------------------------------
    public boolean crear(Producto producto) {
        String sql = "INSERT INTO productos (categoria_id, codigo, nombre, descripcion, precio, stock, activo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // enviamos los valores del producto al query
            ps.setInt(1, producto.getCategoriaId());
            ps.setString(2, producto.getCodigo());
            ps.setString(3, producto.getNombre());
            ps.setString(4, producto.getDescripcion());
            ps.setDouble(5, producto.getPrecio());
            ps.setInt(6, producto.getStock());
            ps.setInt(7, producto.getActivo());

            int filas = ps.executeUpdate();

            // si insertó, obtenemos el ID generado automáticamente
            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) producto.setId(rs.getInt(1));
                }
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // --------------------------------------------------------------------
    // MÉTODO: actualizar()
    // Modifica los datos de un producto existente
    // --------------------------------------------------------------------
    public boolean actualizar(Producto producto) {
        String sql = "UPDATE productos SET categoria_id = ?, codigo = ?, nombre = ?, descripcion = ?, " +
                "precio = ?, stock = ?, activo = ? WHERE id = ?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, producto.getCategoriaId());
            ps.setString(2, producto.getCodigo());
            ps.setString(3, producto.getNombre());
            ps.setString(4, producto.getDescripcion());
            ps.setDouble(5, producto.getPrecio());
            ps.setInt(6, producto.getStock());
            ps.setInt(7, producto.getActivo());
            ps.setInt(8, producto.getId());

            return ps.executeUpdate() > 0; // true si actualizó

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // --------------------------------------------------------------------
    // MÉTODO: eliminar()
    // Borra un producto por su ID
    // --------------------------------------------------------------------
    public boolean eliminar(int id) {
        String sql = "DELETE FROM productos WHERE id = ?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // --------------------------------------------------------------------
    // MÉTODO: disminuirStock()
    // Reduce el stock de un producto (usa transacción y bloqueo FOR UPDATE)
    // --------------------------------------------------------------------
    public boolean disminuirStock(int productoId, int cantidad) throws SQLException {
        String sqlCheck = "SELECT stock FROM productos WHERE id = ? FOR UPDATE"; // bloquea fila
        String sqlUpdate = "UPDATE productos SET stock = stock - ? WHERE id = ?";

        try (Connection con = Conexion.getConnection()) {
            try {
                con.setAutoCommit(false); // iniciamos transacción

                // verificamos stock actual
                try (PreparedStatement psCheck = con.prepareStatement(sqlCheck)) {
                    psCheck.setInt(1, productoId);
                    try (ResultSet rs = psCheck.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            throw new SQLException("Producto no encontrado: id=" + productoId);
                        }

                        int stockActual = rs.getInt("stock");

                        if (stockActual < cantidad) {
                            con.rollback();
                            throw new SQLException("Stock insuficiente para el producto id=" + productoId);
                        }
                    }
                }

                //  actualizamos stock
                try (PreparedStatement psUpd = con.prepareStatement(sqlUpdate)) {
                    psUpd.setInt(1, cantidad);
                    psUpd.setInt(2, productoId);
                    psUpd.executeUpdate();
                }

                con.commit(); // todo ok
                return true;

            } catch (SQLException ex) {
                con.rollback(); // revertimos si hay error
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // --------------------------------------------------------------------
    // MÉTODO: listarActivos()
    // Obtiene solo productos con activo = 1
    // --------------------------------------------------------------------
    public List<Producto> listarActivos() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id, categoria_id, codigo, nombre, descripcion, precio, stock, activo, creado_en " +
                "FROM productos WHERE activo = 1 ORDER BY nombre";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Producto p = mapResultSetToProducto(rs);
                lista.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // --------------------------------------------------------------------
    // MÉTODO PRIVADO: mapResultSetToProducto()
    // Convierte una fila del ResultSet en un objeto Producto
    // --------------------------------------------------------------------
    private Producto mapResultSetToProducto(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setCategoriaId(rs.getInt("categoria_id"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecio(rs.getDouble("precio"));
        p.setStock(rs.getInt("stock"));
        p.setActivo(rs.getInt("activo"));
        p.setCreadoEn(rs.getString("creado_en"));
        return p;
    }
}

