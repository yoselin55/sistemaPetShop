package dao;

import config.Conexion;
import models.Cliente;
import models.DetalleVenta;
import models.Producto;
import models.Venta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReporteDAO {

    // DAOs que se usarán para obtener datos relacionados (cliente, producto, detalle)
    private ClienteDAO clienteDAO = new ClienteDAO();
    private ProductoDAO productoDAO = new ProductoDAO();
    private DetalleVentaDAO detalleVentaDAO = new DetalleVentaDAO();

    /**
     * Obtiene una lista de ventas junto con información del cliente.
     * Básicamente es un JOIN entre ventas y clientes.
     */
    public List<Map<String, Object>> listarVentasConCliente() {
        List<Map<String, Object>> lista = new ArrayList<>();

        // Consulta que une ventas con clientes para mostrar datos completos
        String sql = "SELECT v.id, v.cliente_id, v.usuario, v.fecha, v.subtotal, v.impuesto, " +
                "v.total, v.metodo_pago, v.numero_factura, c.nombre as cliente_nombre, c.dni " +
                "FROM ventas v " +
                "LEFT JOIN clientes c ON v.cliente_id = c.id " +    // si la venta no tiene cliente, igual la muestra
                "ORDER BY v.fecha DESC";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Recorremos los resultados
            while (rs.next()) {

                // Mapa para guardar los campos de cada venta (porque no usamos una clase especial)
                Map<String, Object> fila = new HashMap<>();
                fila.put("id", rs.getInt("id"));
                fila.put("cliente_id", rs.getInt("cliente_id"));
                fila.put("usuario", rs.getString("usuario"));
                fila.put("fecha", rs.getString("fecha"));
                fila.put("subtotal", rs.getDouble("subtotal"));
                fila.put("impuesto", rs.getDouble("impuesto"));
                fila.put("total", rs.getDouble("total"));
                fila.put("metodo_pago", rs.getString("metodo_pago"));
                fila.put("numero_factura", rs.getString("numero_factura"));
                fila.put("cliente_nombre", rs.getString("cliente_nombre"));
                fila.put("cliente_dni", rs.getString("dni"));

                lista.add(fila);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    /**
     * Obtiene todos los datos necesarios para generar un PDF:
     * - Información de la venta
     * - Información del cliente
     * - Detalles de la venta
     * - Información de cada producto dentro de cada detalle
     */
    public Map<String, Object> obtenerDatosCompletosVenta(int ventaId) {
        Map<String, Object> datos = new HashMap<>();
        // Consulta que trae la venta y sus datos del cliente
        String sql = "SELECT v.id, v.cliente_id, v.usuario, v.fecha, v.subtotal, v.impuesto, " +
                "v.total, v.metodo_pago, v.numero_factura, " +
                "c.dni, c.nombre as cliente_nombre, c.telefono, c.correo, c.direccion " +
                "FROM ventas v " +
                "LEFT JOIN clientes c ON v.cliente_id = c.id " +
                "WHERE v.id = ?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ventaId); // Pasamos el ID de la venta

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    // ----- Cargar datos de la venta -----
                    //Crea una nueva instancia de la clase
                    Venta venta = new Venta();
                    venta.setId(rs.getInt("id"));
                    venta.setClienteId(rs.getInt("cliente_id"));
                    venta.setUsuario(rs.getString("usuario"));
                    venta.setFecha(rs.getString("fecha"));
                    venta.setSubtotal(rs.getDouble("subtotal"));
                    venta.setImpuesto(rs.getDouble("impuesto"));
                    venta.setTotal(rs.getDouble("total"));
                    venta.setMetodoPago(rs.getString("metodo_pago"));
                    venta.setNumeroFactura(rs.getString("numero_factura"));

                    datos.put("venta", venta);

                    // ----- Cargar datos del cliente -----
                    Cliente cliente = new Cliente();
                    cliente.setId(rs.getInt("cliente_id"));
                    cliente.setDni(rs.getString("dni"));
                    cliente.setNombre(rs.getString("cliente_nombre"));
                    cliente.setTelefono(rs.getString("telefono"));
                    cliente.setCorreo(rs.getString("correo"));
                    cliente.setDireccion(rs.getString("direccion"));

                    datos.put("cliente", cliente);//Guardar el objeto venta en un Map llamado datos,
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        // ---- Obtener los detalles de la venta y los productos relacionados ----
        List<Map<String, Object>> detallesConProductos = new ArrayList<>();

        // Traemos todos los detalles de esa venta
        List<DetalleVenta> detalles = detalleVentaDAO.listarPorVenta(ventaId);

        // Por cada detalle, también traemos el producto
        for (DetalleVenta detalle : detalles) {
            Map<String, Object> item = new HashMap<>();

            // Traemos la información del producto
            Producto producto = productoDAO.obtenerPorId(detalle.getProductoId());

            item.put("detalle", detalle);   // cantidad, precio, total
            item.put("producto", producto); // nombre, código, precio, etc.

            detallesConProductos.add(item);
        }

        // Guardamos la lista completa en el mapa final
        datos.put("detalles", detallesConProductos);

        return datos;
    }
}
