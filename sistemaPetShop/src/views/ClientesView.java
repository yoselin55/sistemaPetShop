package views;

import dao.ClienteDAO;
import models.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class ClientesView extends JFrame {

    // Campos de texto para ingresar datos del cliente
    private JTextField txtDni, txtNombre, txtTelefono, txtCorreo, txtDireccion;

    // Tabla donde se muestran los registros
    private JTable tablaClientes;

    // DAO para operaciones con la BD (crear, actualizar, listar, eliminar)
    private ClienteDAO clienteDAO = new ClienteDAO();

    // Referencia al menú principal para regresar
    private JFrame menuPrincipal;

    public ClientesView(JFrame menuPrincipal) {
        this.menuPrincipal = menuPrincipal;

        // Título de la ventana
        setTitle("Administración de Clientes");
        // Cuando cierras esta ventana NO cierra todo el sistema
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        // Ventana maximizada
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        initComponents();  // Crea todos los componentes
        cargarClientes();  // Carga los datos desde la BD
    }

    private void initComponents() {

        // ---- TÍTULO SUPERIOR ----
        JLabel lblTitulo = new JLabel("Administración de Clientes", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        // ---- PANEL FORMULARIO ----
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setPreferredSize(new Dimension(420, 500));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Formulario"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Labels
        JLabel lblDni = new JLabel("DNI:");
        JLabel lblNombre = new JLabel("Nombre:");
        JLabel lblTelefono = new JLabel("Teléfono:");
        JLabel lblCorreo = new JLabel("Correo:");
        JLabel lblDireccion = new JLabel("Dirección:");

        // Inputs
        txtDni = new JTextField(18);
        txtNombre = new JTextField(18);
        txtTelefono = new JTextField(18);
        txtCorreo = new JTextField(18);
        txtDireccion = new JTextField(18);

        int fila = 0;

        // Se colocan los campos uno debajo del otro usando GridBagLayout
        gbc.gridx = 0; gbc.gridy = fila;
        panelFormulario.add(lblDni, gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtDni, gbc);
        fila++;

        gbc.gridx = 0; gbc.gridy = fila;
        panelFormulario.add(lblNombre, gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtNombre, gbc);
        fila++;

        gbc.gridx = 0; gbc.gridy = fila;
        panelFormulario.add(lblTelefono, gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtTelefono, gbc);
        fila++;

        gbc.gridx = 0; gbc.gridy = fila;
        panelFormulario.add(lblCorreo, gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtCorreo, gbc);
        fila++;

        gbc.gridx = 0; gbc.gridy = fila;
        panelFormulario.add(lblDireccion, gbc);
        gbc.gridx = 1;
        panelFormulario.add(txtDireccion, gbc);
        fila++;

        // ---- BOTONES DEL FORMULARIO ----
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton btnRegistrar = new JButton("Registrar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        gbc.gridx = 0; gbc.gridy = fila; gbc.gridwidth = 2;
        panelFormulario.add(panelBotones, gbc);

        // ---- TABLA ----
        tablaClientes = new JTable();  // tabla vacía que luego se llenará
        JScrollPane scrollTabla = new JScrollPane(tablaClientes);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Lista de Clientes"));

        JPanel panelCentro = new JPanel(new BorderLayout());
        panelCentro.add(panelFormulario, BorderLayout.WEST);
        panelCentro.add(scrollTabla, BorderLayout.CENTER);

        // ---- BOTÓN REGRESAR ----
        JButton btnRegresar = new JButton("Regresar al Menú Principal");
        JPanel panelInferior = new JPanel();
        panelInferior.add(btnRegresar);

        // ---- ARMADO FINAL DEL LAYOUT ----
        setLayout(new BorderLayout());
        add(lblTitulo, BorderLayout.NORTH);
        add(panelCentro, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        // ---- EVENTOS ----

        // Regresar al menú
        btnRegresar.addActionListener((ActionEvent e) -> {
            this.setVisible(false);
            menuPrincipal.setVisible(true);
        });

        // Acciones CRUD
        btnRegistrar.addActionListener(e -> registrar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());

        // Cargar valores en el formulario cuando seleccionas una fila
        tablaClientes.getSelectionModel().addListSelectionListener(e -> cargarFila());
    }

    // ---------------- VALIDACIONES ----------------
    private boolean validar(boolean esActualizacion) {
        String dni = txtDni.getText().trim();
        String nombre = txtNombre.getText().trim();
        String tel = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();

        if (dni.isEmpty() || dni.length() != 8) {
            JOptionPane.showMessageDialog(this, "El DNI debe tener 8 dígitos.");
            return false;
        }

        if (nombre.isEmpty() || nombre.length() < 3) {
            JOptionPane.showMessageDialog(this, "Ingrese un nombre válido (mínimo 3 caracteres).");
            return false;
        }

        if (!tel.matches("[0-9]{9}")) {
            JOptionPane.showMessageDialog(this, "El teléfono debe tener 9 dígitos.");
            return false;
        }

        if (!correo.matches("^(.+)@(.+)$")) {
            JOptionPane.showMessageDialog(this, "Correo inválido.");
            return false;
        }

        // Validar duplicado solo en registrar
        if (!esActualizacion) {
            Cliente repetido = clienteDAO.buscarPorDni(dni);
            if (repetido != null) {
                JOptionPane.showMessageDialog(this, "Ya existe un cliente con este DNI.");
                return false;
            }
        }

        return true;
    }

    // ---------------- TABLA ----------------
    // Llena la tabla con datos traídos desde la BD
    private void cargarClientes() {
        List<Cliente> lista = clienteDAO.listar();

        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID");
        modelo.addColumn("DNI");
        modelo.addColumn("Nombre");
        modelo.addColumn("Teléfono");
        modelo.addColumn("Correo");
        modelo.addColumn("Dirección");
        modelo.addColumn("Creado En");

        for (Cliente c : lista) {
            modelo.addRow(new Object[]{
                    c.getId(),
                    c.getDni(),
                    c.getNombre(),
                    c.getTelefono(),
                    c.getCorreo(),
                    c.getDireccion(),
                    c.getCreadoEn()
            });
        }

        tablaClientes.setModel(modelo);
    }

    // ---------------- REGISTRAR ----------------
    private void registrar() {
        if (!validar(false)) return;

        Cliente c = new Cliente();
        c.setDni(txtDni.getText().trim());
        c.setNombre(txtNombre.getText().trim());
        c.setTelefono(txtTelefono.getText().trim());
        c.setCorreo(txtCorreo.getText().trim());
        c.setDireccion(txtDireccion.getText().trim());

        clienteDAO.crear(c);
        cargarClientes();
        limpiar();
    }

    // ---------------- ACTUALIZAR ----------------
    private void actualizar() {
        int fila = tablaClientes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente.");
            return;
        }

        if (!validar(true)) return;

        Cliente c = new Cliente();
        c.setId((int) tablaClientes.getValueAt(fila, 0));
        c.setDni(txtDni.getText().trim());
        c.setNombre(txtNombre.getText().trim());
        c.setTelefono(txtTelefono.getText().trim());
        c.setCorreo(txtCorreo.getText().trim());
        c.setDireccion(txtDireccion.getText().trim());

        clienteDAO.actualizar(c);
        cargarClientes();
    }

    // ---------------- ELIMINAR ----------------
    private void eliminar() {
        int fila = tablaClientes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente.");
            return;
        }

        int id = (int) tablaClientes.getValueAt(fila, 0);

        clienteDAO.eliminar(id);
        cargarClientes();
        limpiar();
    }

    // ---------------- LIMPIAR CAMPOS ----------------
    private void limpiar() {
        txtDni.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtDireccion.setText("");

        tablaClientes.clearSelection();
    }

    // ---------------- CARGAR DATOS DE LA FILA A LOS INPUTS ----------------
    private void cargarFila() {
        int fila = tablaClientes.getSelectedRow();
        if (fila == -1) return;

        txtDni.setText(tablaClientes.getValueAt(fila, 1).toString());
        txtNombre.setText(tablaClientes.getValueAt(fila, 2).toString());
        txtTelefono.setText(tablaClientes.getValueAt(fila, 3).toString());
        txtCorreo.setText(tablaClientes.getValueAt(fila, 4).toString());
        txtDireccion.setText(tablaClientes.getValueAt(fila, 5).toString());
    }
}
