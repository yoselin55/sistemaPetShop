package views;

import dao.ProductoDAO;
import dao.CategoriaDAO;
import models.Producto;
import models.Categoria;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductosView extends JFrame {

    private JComboBox<Object> cbCategoria; // ahora usa Object porque incluye "Seleccionar"
    private JTextField txtCodigo, txtNombre, txtPrecio, txtStock;
    private JTextArea txtDescripcion;
    private JCheckBox chkActivo;
    private JTable tablaProductos;

    private ProductoDAO productoDAO = new ProductoDAO();
    private CategoriaDAO categoriaDAO = new CategoriaDAO();

    private JFrame menuPrincipal;

    public ProductosView(JFrame menuPrincipal) {
        this.menuPrincipal = menuPrincipal;

        setTitle("Administración de Productos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        initComponents();
        cargarCategorias();
        cargarProductos();
    }

    private void initComponents() {

        JLabel lblTitulo = new JLabel("Administración de Productos", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setPreferredSize(new Dimension(420, 600));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Formulario de Producto"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblCategoria = new JLabel("Categoría:");
        JLabel lblCodigo = new JLabel("Código:");
        JLabel lblNombre = new JLabel("Nombre:");
        JLabel lblDescripcion = new JLabel("Descripción:");
        JLabel lblPrecio = new JLabel("Precio:");
        JLabel lblStock = new JLabel("Stock:");
        JLabel lblActivo = new JLabel("Activo:");

        cbCategoria = new JComboBox<>();
        txtCodigo = new JTextField(18);
        txtNombre = new JTextField(18);
        txtDescripcion = new JTextArea(4, 18);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        txtPrecio = new JTextField(18);
        txtStock = new JTextField(18);
        chkActivo = new JCheckBox("Disponible", true);

        // Fila Categoria
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulario.add(lblCategoria, gbc);
        gbc.gridx = 1;
        panelFormulario.add(cbCategoria, gbc);

        // Fila Código
        gbc.gridx = 0; gbc.gridy = 1;
        panelFormulario.add(lblCodigo, gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtCodigo, gbc);

        // Fila Nombre
        gbc.gridx = 0; gbc.gridy = 2;
        panelFormulario.add(lblNombre, gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtNombre, gbc);

        // Fila Descripción
        gbc.gridx = 0; gbc.gridy = 3;
        panelFormulario.add(lblDescripcion, gbc);
        gbc.gridx = 1;
        panelFormulario.add(new JScrollPane(txtDescripcion), gbc);

        // Fila Precio
        gbc.gridx = 0; gbc.gridy = 4;
        panelFormulario.add(lblPrecio, gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtPrecio, gbc);

        // Fila Stock
        gbc.gridx = 0; gbc.gridy = 5;
        panelFormulario.add(lblStock, gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtStock, gbc);

        // Fila Activo
        gbc.gridx = 0; gbc.gridy = 6;
        panelFormulario.add(lblActivo, gbc);
        gbc.gridx = 1;
        panelFormulario.add(chkActivo, gbc);

        // -------- BOTONES --------
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        JButton btnRegistrar = new JButton("Registrar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        panelFormulario.add(panelBotones, gbc);

        // -------- TABLA --------
        tablaProductos = new JTable();
        JScrollPane scrollTabla = new JScrollPane(tablaProductos);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Lista de Productos"));

        JPanel panelCentro = new JPanel(new BorderLayout());
        panelCentro.add(panelFormulario, BorderLayout.WEST);
        panelCentro.add(scrollTabla, BorderLayout.CENTER);

        JButton btnRegresar = new JButton("Regresar al Menú Principal");
        JPanel panelInferior = new JPanel();
        panelInferior.add(btnRegresar);

        setLayout(new BorderLayout());
        add(lblTitulo, BorderLayout.NORTH);
        add(panelCentro, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        // EVENTOS ------------------------
        btnRegresar.addActionListener(e -> {
            this.setVisible(false);
            menuPrincipal.setVisible(true);
        });

        btnRegistrar.addActionListener(e -> registrar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());

        // --- evento para llenar el formulario al seleccionar ---
        tablaProductos.getSelectionModel().addListSelectionListener(e -> cargarDatosFormulario());
    }

    // ------------------ CARGAR CATEGORÍAS ------------------
    private void cargarCategorias() {
        List<Categoria> lista = categoriaDAO.listar();
        cbCategoria.removeAllItems();

        cbCategoria.addItem("Seleccionar…");  // ✔ por defecto

        for (Categoria c : lista) {
            cbCategoria.addItem(c);
        }
    }

    // ------------------ CARGAR PRODUCTOS ---------------------
    private void cargarProductos() {
        List<Producto> lista = productoDAO.listar();

        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Categoría");
        modelo.addColumn("Código");
        modelo.addColumn("Nombre");
        modelo.addColumn("Descripción");
        modelo.addColumn("Precio");
        modelo.addColumn("Stock");
        modelo.addColumn("Activo");
        modelo.addColumn("Creado En");

        for (Producto p : lista) {
            Categoria c = categoriaDAO.obtenerPorId(p.getCategoriaId());
            modelo.addRow(new Object[]{
                    p.getId(),
                    (c != null ? c.getNombre() : "N/A"),
                    p.getCodigo(),
                    p.getNombre(),
                    p.getDescripcion(),
                    p.getPrecio(),
                    p.getStock(),
                    p.getActivo() == 1 ? "Sí" : "No",
                    p.getCreadoEn()
            });
        }

        tablaProductos.setModel(modelo);
    }

    // ------------------ LLENAR FORMULARIO ------------------
    private void cargarDatosFormulario() {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) return;

        txtCodigo.setText(tablaProductos.getValueAt(fila, 2).toString());
        txtNombre.setText(tablaProductos.getValueAt(fila, 3).toString());
        txtDescripcion.setText(tablaProductos.getValueAt(fila, 4).toString());
        txtPrecio.setText(tablaProductos.getValueAt(fila, 5).toString());
        txtStock.setText(tablaProductos.getValueAt(fila, 6).toString());
        chkActivo.setSelected(tablaProductos.getValueAt(fila, 7).toString().equals("Sí"));

        String categoriaNombre = tablaProductos.getValueAt(fila, 1).toString();

        // Seleccionar categoría correcta en el combo
        for (int i = 1; i < cbCategoria.getItemCount(); i++) {
            Categoria c = (Categoria) cbCategoria.getItemAt(i);
            if (c.getNombre().equals(categoriaNombre)) {
                cbCategoria.setSelectedIndex(i);
                break;
            }
        }
    }

    // ------------------ VALIDACIONES ------------------
    private boolean validar() {
        if (cbCategoria.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una categoría");
            return false;
        }
        if (txtCodigo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese código");
            return false;
        }
        if (txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese nombre");
            return false;
        }
        try { Double.parseDouble(txtPrecio.getText()); }
        catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Precio inválido");
            return false;
        }
        try { Integer.parseInt(txtStock.getText()); }
        catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Stock inválido");
            return false;
        }
        return true;
    }

    // ------------------ CRUD ------------------
    private void registrar() {
        if (!validar()) return;

        try {
            Producto p = new Producto();

            Categoria cat = (Categoria) cbCategoria.getSelectedItem();
            p.setCategoriaId(cat.getId());
            p.setCodigo(txtCodigo.getText());
            p.setNombre(txtNombre.getText());
            p.setDescripcion(txtDescripcion.getText());
            p.setPrecio(Double.parseDouble(txtPrecio.getText()));
            p.setStock(Integer.parseInt(txtStock.getText()));
            p.setActivo(chkActivo.isSelected() ? 1 : 0);

            productoDAO.crear(p);

            cargarProductos();
            limpiar();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al registrar producto");
        }
    }

    private void actualizar() {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) return;

        if (!validar()) return;

        try {
            Producto p = new Producto();

            p.setId((int) tablaProductos.getValueAt(fila, 0));
            Categoria cat = (Categoria) cbCategoria.getSelectedItem();

            p.setCategoriaId(cat.getId());
            p.setCodigo(txtCodigo.getText());
            p.setNombre(txtNombre.getText());
            p.setDescripcion(txtDescripcion.getText());
            p.setPrecio(Double.parseDouble(txtPrecio.getText()));
            p.setStock(Integer.parseInt(txtStock.getText()));
            p.setActivo(chkActivo.isSelected() ? 1 : 0);

            productoDAO.actualizar(p);

            cargarProductos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al actualizar");
        }
    }

    private void eliminar() {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) return;

        int id = (int) tablaProductos.getValueAt(fila, 0);
        productoDAO.eliminar(id);
        cargarProductos();
    }

    private void limpiar() {
        cbCategoria.setSelectedIndex(0);
        txtCodigo.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        chkActivo.setSelected(true);

        tablaProductos.clearSelection();
    }
}
