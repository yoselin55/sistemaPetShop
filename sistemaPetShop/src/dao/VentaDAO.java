package dao;

import config.Conexion;
import models.DetalleVenta;
import models.Venta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    private DetalleVentaDAO detalleDAO = new DetalleVentaDAO();
    private ProductoDAO productoDAO = new ProductoDAO();

    /**
     * Registra una venta con sus detalles y actualiza el stock de los productos.
     * Devuelve el id generado de la venta o -1 si falla.
     */
    public int registrarVenta(Venta venta, List<DetalleVenta> detalles) throws SQLException {
        String sqlInsertVenta = "INSERT INTO ventas (cliente_id, usuario, subtotal, impuesto, total, metodo_pago, numero_factura) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection con = null;
        try {
            con = Conexion.getConnection();
            con.setAutoCommit(false);

            // 1) Insertar cabecera ventas
            try (PreparedStatement psVenta = con.prepareStatement(sqlInsertVenta, Statement.RETURN_GENERATED_KEYS)) {
                if (venta.getClienteId() == null) psVenta.setNull(1, Types.INTEGER);
                else psVenta.setInt(1, venta.getClienteId());
                psVenta.setString(2, venta.getUsuario());
                psVenta.setDouble(3, venta.getSubtotal());
                psVenta.setDouble(4, venta.getImpuesto());
                psVenta.setDouble(5, venta.getTotal());
                psVenta.setString(6, venta.getMetodoPago());
                psVenta.setString(7, venta.getNumeroFactura());
                int filas = psVenta.executeUpdate();
                if (filas == 0) throw new SQLException("No se pudo insertar la venta");
                try (ResultSet rs = psVenta.getGeneratedKeys()) {
                    if (rs.next()) venta.setId(rs.getInt(1));
                    else throw new SQLException("No se obtuvo el id de la venta");
                }
            }

            // 2) Insertar detalle_ventas y reducir stock
            for (DetalleVenta d : detalles) {
                // asignar ventaId en el detalle
                d.setVentaId(venta.getId());

                // Verificar stock actual del producto
                // obtenemos el producto para verificar stock
                // Usamos productoDAO.obtenerPorId que abre su propia conexión; para evitar problemas,
                // consultamos stock con la conexión actual (FOR UPDATE).
                String sqlStock = "SELECT stock FROM productos WHERE id = ? FOR UPDATE";
                try (PreparedStatement psStock = con.prepareStatement(sqlStock)) {
                    psStock.setInt(1, d.getProductoId());
                    try (ResultSet rsStock = psStock.executeQuery()) {
                        if (rsStock.next()) {
                            int stockActual = rsStock.getInt("stock");
                            if (stockActual < d.getCantidad()) {
                                throw new SQLException("Stock insuficiente para producto id=" + d.getProductoId());
                            }
                        } else {
                            throw new SQLException("Producto no encontrado id=" + d.getProductoId());
                        }
                    }
                }

                // Insertar detalle (usa la conexión actual)
                boolean creado = detalleDAO.crearConConexion(d, con);
                if (!creado) throw new SQLException("No se pudo insertar detalle para producto id=" + d.getProductoId());

                // Reducir stock del producto con la conexión actual
                String sqlUpdateStock = "UPDATE productos SET stock = stock - ? WHERE id = ?";
                try (PreparedStatement psUpd = con.prepareStatement(sqlUpdateStock)) {
                    psUpd.setInt(1, d.getCantidad());
                    psUpd.setInt(2, d.getProductoId());
                    psUpd.executeUpdate();
                }
            }

            // 3) Si todo OK commit
            con.commit();
            return venta.getId();

        } catch (SQLException ex) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException e) { e.printStackTrace(); }
            }
            throw ex;
        } finally {
            if (con != null) {
                try { con.setAutoCommit(true); con.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public List<Venta> listar() {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT id, cliente_id, usuario, fecha, subtotal, impuesto, total, metodo_pago, numero_factura, creado_en FROM ventas ORDER BY fecha DESC";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Venta v = mapResultSetToVenta(rs);
                lista.add(v);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Venta obtenerPorId(int id) {
        String sql = "SELECT id, cliente_id, usuario, fecha, subtotal, impuesto, total, metodo_pago, numero_factura, creado_en FROM ventas WHERE id = ?";
        Venta v = null;
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) v = mapResultSetToVenta(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return v;
    }

    private Venta mapResultSetToVenta(ResultSet rs) throws SQLException {
        Venta v = new Venta();
        v.setId(rs.getInt("id"));
        int clienteId = rs.getInt("cliente_id");
        if (rs.wasNull()) v.setClienteId(null);
        else v.setClienteId(clienteId);
        v.setUsuario(rs.getString("usuario"));
        v.setFecha(rs.getString("fecha"));
        v.setSubtotal(rs.getDouble("subtotal"));
        v.setImpuesto(rs.getDouble("impuesto"));
        v.setTotal(rs.getDouble("total"));
        v.setMetodoPago(rs.getString("metodo_pago"));
        v.setNumeroFactura(rs.getString("numero_factura"));
        return v;
    }
}
