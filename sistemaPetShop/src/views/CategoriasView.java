package views;

import dao.CategoriaDAO;
import models.Categoria;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class CategoriasView extends JFrame {

    private JTextField txtNombre;
    private JTextArea txtDescripcion;
    private JTable tablaCategorias;

    private CategoriaDAO categoriaDAO = new CategoriaDAO();
    private JFrame menuPrincipal;

    public CategoriasView(JFrame menuPrincipal) {
        this.menuPrincipal = menuPrincipal;

        setTitle("Administración de Categorías");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        initComponents();
        cargarCategorias();
    }

    private void initComponents() {

        JLabel lblTitulo = new JLabel("Administración de Categorías", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        // -------- PANEL FORMULARIO --------
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setPreferredSize(new Dimension(380, 420));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Formulario"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblNombre = new JLabel("Nombre:");
        JLabel lblDescripcion = new JLabel("Descripción:");

        txtNombre = new JTextField(20);

        txtDescripcion = new JTextArea(4, 20);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);

        // Fila 1 - Nombre
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulario.add(lblNombre, gbc);

        gbc.gridx = 1;
        panelFormulario.add(txtNombre, gbc);

        // Fila 2 - Descripción
        gbc.gridx = 0; gbc.gridy = 1;
        panelFormulario.add(lblDescripcion, gbc);

        gbc.gridx = 1;
        panelFormulario.add(new JScrollPane(txtDescripcion), gbc);

        // -------- BOTONES --------
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton btnRegistrar = new JButton("Registrar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panelFormulario.add(panelBotones, gbc);

        // -------- TABLA --------
        tablaCategorias = new JTable();
        JScrollPane scrollTabla = new JScrollPane(tablaCategorias);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Lista de Categorías"));

        JPanel panelCentro = new JPanel(new BorderLayout());
        panelCentro.add(panelFormulario, BorderLayout.WEST);
        panelCentro.add(scrollTabla, BorderLayout.CENTER);

        // -------- BOTON REGRESAR --------
        JButton btnRegresar = new JButton("Regresar al Menú Principal");

        JPanel panelInferior = new JPanel();
        panelInferior.add(btnRegresar);

        // -------- ARMADO FINAL --------
        setLayout(new BorderLayout());
        add(lblTitulo, BorderLayout.NORTH);
        add(panelCentro, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        btnRegresar.addActionListener((ActionEvent e) -> {
            this.setVisible(false);
            menuPrincipal.setVisible(true);
        });

        // -------- CRUD --------
        btnRegistrar.addActionListener(e -> registrar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());

        // Cargar datos al seleccionar una fila
        tablaCategorias.getSelectionModel().addListSelectionListener(e -> cargarFila());
    }

    // -------- CARGAR TABLA --------
    private void cargarCategorias() {
        List<Categoria> lista = categoriaDAO.listar();

        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("Nombre");
        modelo.addColumn("Descripción");
        modelo.addColumn("Creado En");

        for (Categoria c : lista) {
            modelo.addRow(new Object[]{
                    c.getId(),
                    c.getNombre(),
                    c.getDescripcion(),
                    c.getCreadoEn()
            });
        }

        tablaCategorias.setModel(modelo);
    }

    // -------- VALIDACIONES --------
    private boolean validarFormulario(boolean esActualizacion) {

        String nombre = txtNombre.getText().trim();

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio.");
            return false;
        }

        if (nombre.length() < 3) {
            JOptionPane.showMessageDialog(this, "El nombre debe tener al menos 3 caracteres.");
            return false;
        }

        // Validación duplicado solo al registrar
        if (!esActualizacion) {
            List<Categoria> lista = categoriaDAO.listar();
            for (Categoria c : lista) {
                if (c.getNombre().equalsIgnoreCase(nombre)) {
                    JOptionPane.showMessageDialog(this, "Ya existe una categoría con este nombre.");
                    return false;
                }
            }
        }

        return true;
    }

    // -------- REGISTRAR --------
    private void registrar() {

        if (!validarFormulario(false)) return;

        Categoria c = new Categoria();
        c.setNombre(txtNombre.getText().trim());
        c.setDescripcion(txtDescripcion.getText().trim());

        categoriaDAO.crear(c);
        cargarCategorias();
        limpiar();
    }

    // -------- ACTUALIZAR --------
    private void actualizar() {

        int fila = tablaCategorias.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una categoría de la tabla.");
            return;
        }

        if (!validarFormulario(true)) return;

        Categoria c = new Categoria();
        c.setId((int) tablaCategorias.getValueAt(fila, 0));
        c.setNombre(txtNombre.getText().trim());
        c.setDescripcion(txtDescripcion.getText().trim());

        categoriaDAO.actualizar(c);
        cargarCategorias();
    }

    // -------- ELIMINAR --------
    private void eliminar() {
        int fila = tablaCategorias.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una categoría.");
            return;
        }

        int id = (int) tablaCategorias.getValueAt(fila, 0);

        categoriaDAO.eliminar(id);
        cargarCategorias();
        limpiar();
    }

    // -------- LIMPIAR --------
    private void limpiar() {
        txtNombre.setText("");
        txtDescripcion.setText("");
        tablaCategorias.clearSelection();
    }

    // -------- CARGAR DATOS AL FORMULARIO --------
    private void cargarFila() {
        int fila = tablaCategorias.getSelectedRow();
        if (fila == -1) return;

        txtNombre.setText(tablaCategorias.getValueAt(fila, 1).toString());
        txtDescripcion.setText(tablaCategorias.getValueAt(fila, 2).toString());
    }
}
