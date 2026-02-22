package views;

import dao.ClienteDAO;
import dao.ProductoDAO;
import dao.VentaDAO;
import models.Cliente;
import models.Producto;
import models.Venta;
import models.DetalleVenta;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VentasView extends JFrame {

    private MenuPrincipalView menuPrincipal;

    private JTextField txtUsuario;
    private JComboBox<Cliente> comboClientes;

    private JTextField txtBuscarProducto;
    private JTable tablaProductos;
    private DefaultTableModel modeloProductos;

    private JTable tablaDetalles;
    private DefaultTableModel modeloDetalles;

    private JLabel lblSubtotal, lblImpuesto, lblTotal;
    private JComboBox<String> comboMetodoPago;

    private ProductoDAO productoDAO = new ProductoDAO();
    private ClienteDAO clienteDAO = new ClienteDAO();
    private VentaDAO ventaDAO = new VentaDAO();

    private List<DetalleVenta> listaDetalles = new ArrayList<>();

    // Usuario fijo por defecto
    private final String usuarioFijo = "cajero";

    public VentasView(MenuPrincipalView menuPrincipal) {
        this.menuPrincipal = menuPrincipal;
        setTitle("Gestión de Ventas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Abrir maximizado en pantalla completa
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(false);

        setLocationRelativeTo(null);

        initComponents();
        cargarClientes();
        cargarProductos("");
        actualizarTotales();

        // Cuando se cierre esta ventana, volver a mostrar menú principal
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (menuPrincipal != null) {
                    menuPrincipal.setVisible(true);
                }
            }
        });
    }

    private void initComponents() {
        // Usuario (fijo)
        JLabel lblUsuario = new JLabel("Usuario:");
        txtUsuario = new JTextField(usuarioFijo);
        txtUsuario.setEditable(false);

        // Cliente
        JLabel lblCliente = new JLabel("Cliente:");
        comboClientes = new JComboBox<>();

        // Buscar producto
        JLabel lblBuscarProducto = new JLabel("Buscar producto (código o nombre):");
        txtBuscarProducto = new JTextField(20);

        // Tabla productos
        modeloProductos = new DefaultTableModel(new Object[]{"ID", "Nombre", "Precio", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // No editable
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 2) return Double.class;
                if (columnIndex == 3) return Integer.class;
                return String.class;
            }
        };
        tablaProductos = new JTable(modeloProductos);
        JScrollPane scrollProductos = new JScrollPane(tablaProductos);
        scrollProductos.setBorder(BorderFactory.createTitledBorder("Productos"));

        // Tabla detalles
        modeloDetalles = new DefaultTableModel(new Object[]{"Producto", "Cantidad", "Precio Unit.", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 1; // Solo editar cantidad
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 1) return Integer.class;
                if (columnIndex == 2 || columnIndex == 3) return Double.class;
                return String.class;
            }
        };
        tablaDetalles = new JTable(modeloDetalles);
        JScrollPane scrollDetalles = new JScrollPane(tablaDetalles);
        scrollDetalles.setBorder(BorderFactory.createTitledBorder("Detalle de Venta"));

        // Totales panel
        JPanel panelTotales = new JPanel(new GridLayout(3, 2, 5, 5));
        panelTotales.setBorder(BorderFactory.createTitledBorder("Totales"));

        lblSubtotal = new JLabel("0.00");
        lblImpuesto = new JLabel("0.00");
        lblTotal = new JLabel("0.00");

        panelTotales.add(new JLabel("Subtotal:"));
        panelTotales.add(lblSubtotal);
        panelTotales.add(new JLabel("IGV (18%):"));
        panelTotales.add(lblImpuesto);
        panelTotales.add(new JLabel("Total:"));
        panelTotales.add(lblTotal);

        // Método de pago
        JLabel lblMetodoPago = new JLabel("Método de Pago:");
        comboMetodoPago = new JComboBox<>(new String[]{"Efectivo", "Tarjeta", "Transferencia"});

        // Botones existentes
        JButton btnAgregarProducto = new JButton("Agregar Producto");
        JButton btnEliminarDetalle = new JButton("Eliminar Producto");
        JButton btnRegistrarVenta = new JButton("Registrar Venta");

        // NUEVO botón Volver al menú principal
        JButton btnVolverMenu = new JButton("Volver al Menú Principal");

        // Layout panel superior
        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelSuperior.add(lblUsuario);
        panelSuperior.add(txtUsuario);
        panelSuperior.add(Box.createHorizontalStrut(15));
        panelSuperior.add(lblCliente);
        panelSuperior.add(comboClientes);
        panelSuperior.add(Box.createHorizontalStrut(15));
        panelSuperior.add(lblBuscarProducto);
        panelSuperior.add(txtBuscarProducto);

        // Panel central con productos y detalles
        JPanel panelCentro = new JPanel(new GridLayout(1, 2, 10, 10));
        panelCentro.add(scrollProductos);
        panelCentro.add(scrollDetalles);

        // Panel inferior con botones y totales
        // Para colocar botón volver a la derecha, usamos BorderLayout con dos paneles
        JPanel panelInferior = new JPanel(new BorderLayout());

        JPanel panelBotonesIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelBotonesIzq.add(btnAgregarProducto);
        panelBotonesIzq.add(btnEliminarDetalle);
        panelBotonesIzq.add(Box.createHorizontalStrut(15));
        panelBotonesIzq.add(lblMetodoPago);
        panelBotonesIzq.add(comboMetodoPago);
        panelBotonesIzq.add(Box.createHorizontalStrut(15));
        panelBotonesIzq.add(panelTotales);
        panelBotonesIzq.add(Box.createHorizontalStrut(15));
        panelBotonesIzq.add(btnRegistrarVenta);

        JPanel panelBotonDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        panelBotonDerecha.add(btnVolverMenu);

        panelInferior.add(panelBotonesIzq, BorderLayout.CENTER);
        panelInferior.add(panelBotonDerecha, BorderLayout.EAST);

        setLayout(new BorderLayout(10, 10));
        add(panelSuperior, BorderLayout.NORTH);
        add(panelCentro, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        // Eventos

        // Filtrar productos al escribir en buscar
        txtBuscarProducto.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrarProductos(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrarProductos(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrarProductos(); }
        });

        btnAgregarProducto.addActionListener(e -> agregarProducto());

        btnEliminarDetalle.addActionListener(e -> eliminarProductoDetalle());

        btnRegistrarVenta.addActionListener(e -> registrarVenta());

        // Listener botón volver menú
        btnVolverMenu.addActionListener(e -> {
            if (menuPrincipal != null) {
                menuPrincipal.setVisible(true);
            }
            this.dispose();
        });

        // Editar cantidades en detalle y actualizar totales
        modeloDetalles.addTableModelListener(e -> {
            if (e.getColumn() == 1) {
                int fila = e.getFirstRow();
                actualizarCantidadDetalle(fila);
            }
        });
    }

    private void cargarClientes() {
        List<Cliente> clientes = clienteDAO.listar();
        comboClientes.removeAllItems();
        for (Cliente c : clientes) {
            comboClientes.addItem(c);
        }
        comboClientes.setSelectedIndex(-1); // Nada seleccionado inicialmente
    }

    private void cargarProductos(String filtro) {
        List<Producto> productos = productoDAO.listarActivos(); // lista todos
        modeloProductos.setRowCount(0);

        String filtroLower = filtro.trim().toLowerCase();

        for (Producto p : productos) {
            if (p.getNombre().toLowerCase().contains(filtroLower) ||
                    String.valueOf(p.getId()).equals(filtroLower)) {
                modeloProductos.addRow(new Object[]{p.getId(), p.getNombre(), p.getPrecio(), p.getStock()});
            }
        }
    }

    private void filtrarProductos() {
        String texto = txtBuscarProducto.getText();
        cargarProductos(texto);
    }

    private void agregarProducto() {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto para agregar.");
            return;
        }

        int productoId = (int) modeloProductos.getValueAt(fila, 0);
        String nombre = (String) modeloProductos.getValueAt(fila, 1);
        double precio = (double) modeloProductos.getValueAt(fila, 2);
        int stock = (int) modeloProductos.getValueAt(fila, 3);

        if (stock <= 0) {
            JOptionPane.showMessageDialog(this, "No hay stock disponible para este producto.");
            return;
        }

        // Verificar si ya está en el detalle
        for (int i = 0; i < listaDetalles.size(); i++) {
            DetalleVenta d = listaDetalles.get(i);
            if (d.getProductoId() == productoId) {
                int cantActual = d.getCantidad();
                if (cantActual + 1 > stock) {
                    JOptionPane.showMessageDialog(this, "No puede agregar más que el stock disponible.");
                    return;
                }
                d.setCantidad(cantActual + 1);
                d.setTotalLinea(d.getCantidad() * d.getPrecioUnitario());
                modeloDetalles.setValueAt(d.getCantidad(), i, 1);
                modeloDetalles.setValueAt(d.getTotalLinea(), i, 3);
                actualizarTotales();
                return;
            }
        }

        // Nuevo detalle
        DetalleVenta detalle = new DetalleVenta();
        detalle.setProductoId(productoId);
        detalle.setCantidad(1);
        detalle.setPrecioUnitario(precio);
        detalle.setTotalLinea(precio);
        listaDetalles.add(detalle);

        modeloDetalles.addRow(new Object[]{nombre, 1, precio, precio});
        actualizarTotales();
    }

    private void eliminarProductoDetalle() {
        int fila = tablaDetalles.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto del detalle para eliminar.");
            return;
        }
        listaDetalles.remove(fila);
        modeloDetalles.removeRow(fila);
        actualizarTotales();
    }

    private void actualizarCantidadDetalle(int fila) {
        if (fila < 0 || fila >= listaDetalles.size()) return;
        int cantidadNueva;
        try {
            Object val = modeloDetalles.getValueAt(fila, 1);
            if (val instanceof Integer) {
                cantidadNueva = (Integer) val;
            } else {
                cantidadNueva = Integer.parseInt(val.toString());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Cantidad inválida.");
            modeloDetalles.setValueAt(listaDetalles.get(fila).getCantidad(), fila, 1);
            return;
        }
        if (cantidadNueva <= 0) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a cero.");
            modeloDetalles.setValueAt(listaDetalles.get(fila).getCantidad(), fila, 1);
            return;
        }
        // Verificar stock
        int productoId = listaDetalles.get(fila).getProductoId();
        Producto p = productoDAO.obtenerPorId(productoId);
        if (cantidadNueva > p.getStock()) {
            JOptionPane.showMessageDialog(this, "No hay suficiente stock disponible.");
            modeloDetalles.setValueAt(listaDetalles.get(fila).getCantidad(), fila, 1);
            return;
        }
        // Actualizar cantidad y total
        listaDetalles.get(fila).setCantidad(cantidadNueva);
        double totalLinea = cantidadNueva * listaDetalles.get(fila).getPrecioUnitario();
        listaDetalles.get(fila).setTotalLinea(totalLinea);
        modeloDetalles.setValueAt(totalLinea, fila, 3);
        actualizarTotales();
    }

    private void actualizarTotales() {
        double subtotal = 0;
        for (DetalleVenta d : listaDetalles) {
            subtotal += d.getTotalLinea();
        }
        double impuesto = subtotal * 0.18; // 18% IGV
        double total = subtotal + impuesto;

        lblSubtotal.setText(String.format("%.2f", subtotal));
        lblImpuesto.setText(String.format("%.2f", impuesto));
        lblTotal.setText(String.format("%.2f", total));
    }

    private void registrarVenta() {
        if (listaDetalles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agregue al menos un producto para la venta.");
            return;
        }

        Cliente clienteSeleccionado = (Cliente) comboClientes.getSelectedItem();
        if (clienteSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente.");
            return;
        }

        Venta venta = new Venta();
        venta.setClienteId(clienteSeleccionado.getId());
        venta.setUsuario(usuarioFijo);
        venta.setSubtotal(Double.parseDouble(lblSubtotal.getText()));
        venta.setImpuesto(Double.parseDouble(lblImpuesto.getText()));
        venta.setTotal(Double.parseDouble(lblTotal.getText()));
        venta.setMetodoPago((String) comboMetodoPago.getSelectedItem());
        venta.setNumeroFactura(generarNumeroFactura());

        try {
            int idVenta = ventaDAO.registrarVenta(venta, listaDetalles);
            if (idVenta > 0) {
                JOptionPane.showMessageDialog(this, "Venta registrada correctamente. ID: " + idVenta);
                limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(this, "Error al registrar la venta.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al registrar la venta: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private String generarNumeroFactura() {
        return "FACT" + System.currentTimeMillis();
    }

    private void limpiarFormulario() {
        listaDetalles.clear();
        modeloDetalles.setRowCount(0);
        actualizarTotales();
        comboClientes.setSelectedIndex(-1);
        txtBuscarProducto.setText("");
        cargarProductos("");
    }
}
