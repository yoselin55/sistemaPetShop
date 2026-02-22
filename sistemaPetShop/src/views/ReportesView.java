package views;

import dao.ReporteDAO;
import utils.GeneradorPDF;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.List;
import java.util.Map;

public class ReportesView extends JFrame {

    private JTable tablaReportes;
    private DefaultTableModel modeloTabla;
    private JButton btnGenerarPDF;
    private JButton btnActualizar;
    private JButton btnRegresar;
    private JLabel lblTotalVentas;
    private JLabel lblMontoTotal;

    private ReporteDAO reporteDAO = new ReporteDAO();
    private JFrame menuPrincipal;

    public ReportesView(JFrame menuPrincipal) {
        this.menuPrincipal = menuPrincipal;

        setTitle("Reportes de Ventas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        initComponents();
        cargarReportes();
    }

    private void initComponents() {
        // Título
        JLabel lblTitulo = new JLabel("Historial de Ventas y Reportes", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        // ========== PANEL IZQUIERDO - TABLA ==========
        modeloTabla = new DefaultTableModel(
                new Object[]{"ID", "Fecha", "Cliente", "DNI", "Total", "Método Pago", "N° Factura"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // No editable
            }
        };

        tablaReportes = new JTable(modeloTabla);
        tablaReportes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaReportes.getTableHeader().setReorderingAllowed(false);
        tablaReportes.setRowHeight(25);

        // Ajustar anchos de columnas
        tablaReportes.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        tablaReportes.getColumnModel().getColumn(1).setPreferredWidth(150); // Fecha
        tablaReportes.getColumnModel().getColumn(2).setPreferredWidth(200); // Cliente
        tablaReportes.getColumnModel().getColumn(3).setPreferredWidth(100); // DNI
        tablaReportes.getColumnModel().getColumn(4).setPreferredWidth(100); // Total
        tablaReportes.getColumnModel().getColumn(5).setPreferredWidth(120); // Método
        tablaReportes.getColumnModel().getColumn(6).setPreferredWidth(150); // N° Factura

        JScrollPane scrollTabla = new JScrollPane(tablaReportes);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Listado de Ventas Registradas"));

        // ========== PANEL DERECHO - INFORMACIÓN Y BOTONES ==========
        JPanel panelDerecho = new JPanel();
        panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));
        panelDerecho.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelDerecho.setPreferredSize(new Dimension(350, 0));

        // Panel de estadísticas
        JPanel panelEstadisticas = new JPanel(new GridLayout(4, 1, 10, 10));
        panelEstadisticas.setBorder(BorderFactory.createTitledBorder("Resumen"));
        panelEstadisticas.setMaximumSize(new Dimension(350, 150));

        lblTotalVentas = new JLabel("Total de Ventas: 0");
        lblTotalVentas.setFont(new Font("Segoe UI", Font.BOLD, 14));

        lblMontoTotal = new JLabel("Monto Total: S/ 0.00");
        lblMontoTotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMontoTotal.setForeground(new Color(0, 128, 0));

        panelEstadisticas.add(lblTotalVentas);
        panelEstadisticas.add(lblMontoTotal);

        panelDerecho.add(panelEstadisticas);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 20)));

        // Panel de instrucciones
        JPanel panelInstrucciones = new JPanel();
        panelInstrucciones.setLayout(new BoxLayout(panelInstrucciones, BoxLayout.Y_AXIS));
        panelInstrucciones.setBorder(BorderFactory.createTitledBorder("Instrucciones"));
        panelInstrucciones.setMaximumSize(new Dimension(350, 120));

        JTextArea txtInstrucciones = new JTextArea();
        txtInstrucciones.setText("1. Seleccione una venta de la lista\n" +
                "2. Haga clic en 'Generar Factura PDF'\n" +
                "3. Elija dónde guardar el archivo\n" +
                "4. La factura se generará automáticamente");
        txtInstrucciones.setEditable(false);
        txtInstrucciones.setWrapStyleWord(true);
        txtInstrucciones.setLineWrap(true);
        txtInstrucciones.setOpaque(false);
        txtInstrucciones.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        panelInstrucciones.add(txtInstrucciones);
        panelDerecho.add(panelInstrucciones);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 20)));

        // Botones
        btnGenerarPDF = new JButton("Generar Factura PDF");
        btnGenerarPDF.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnGenerarPDF.setPreferredSize(new Dimension(280, 45));
        btnGenerarPDF.setMaximumSize(new Dimension(280, 45));
        btnGenerarPDF.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnActualizar = new JButton("Actualizar Lista");
        btnActualizar.setPreferredSize(new Dimension(280, 40));
        btnActualizar.setMaximumSize(new Dimension(280, 40));
        btnActualizar.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelDerecho.add(btnGenerarPDF);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 10)));
        panelDerecho.add(btnActualizar);
        panelDerecho.add(Box.createVerticalGlue());

        // ========== PANEL CENTRAL ==========
        JPanel panelCentral = new JPanel(new BorderLayout(10, 10));
        panelCentral.add(scrollTabla, BorderLayout.CENTER);
        panelCentral.add(panelDerecho, BorderLayout.EAST);

        // ========== BOTÓN REGRESAR ==========
        btnRegresar = new JButton("Regresar al Menú Principal");
        btnRegresar.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelInferior.add(btnRegresar);

        // ========== LAYOUT PRINCIPAL ==========
        setLayout(new BorderLayout(10, 10));
        add(lblTitulo, BorderLayout.NORTH);
        add(panelCentral, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        // ========== EVENTOS ==========
        btnGenerarPDF.addActionListener(e -> generarFacturaPDF());
        btnActualizar.addActionListener(e -> cargarReportes());
        btnRegresar.addActionListener((ActionEvent e) -> {
            this.setVisible(false);
            menuPrincipal.setVisible(true);
        });
    }

    private void cargarReportes() {
        List<Map<String, Object>> ventas = reporteDAO.listarVentasConCliente();
        modeloTabla.setRowCount(0); // Limpiar tabla

        double montoTotal = 0.0;

        for (Map<String, Object> venta : ventas) {
            Object[] fila = new Object[7];
            fila[0] = venta.get("id");
            fila[1] = venta.get("fecha");
            fila[2] = venta.get("cliente_nombre") != null ? venta.get("cliente_nombre") : "Sin nombre";
            fila[3] = venta.get("cliente_dni") != null ? venta.get("cliente_dni") : "N/A";

            double total = (double) venta.get("total");
            fila[4] = String.format("S/ %.2f", total);
            fila[5] = venta.get("metodo_pago");
            fila[6] = venta.get("numero_factura");

            modeloTabla.addRow(fila);
            montoTotal += total;
        }

        // Actualizar estadísticas
        lblTotalVentas.setText("Total de Ventas: " + ventas.size());
        lblMontoTotal.setText("Monto Total: S/ " + String.format("%.2f", montoTotal));
    }

    private void generarFacturaPDF() {
        int filaSeleccionada = tablaReportes.getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, seleccione una venta de la lista.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Obtener el ID de la venta seleccionada
        int ventaId = (int) modeloTabla.getValueAt(filaSeleccionada, 0);
        String numeroFactura = (String) modeloTabla.getValueAt(filaSeleccionada, 6);

        // Obtener datos completos de la venta
        Map<String, Object> datosVenta = reporteDAO.obtenerDatosCompletosVenta(ventaId);

        if (datosVenta == null || datosVenta.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No se pudieron obtener los datos de la venta.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Abrir diálogo para elegir ubicación y nombre del archivo
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Guardar Factura PDF");
        fileChooser.setSelectedFile(new File("Factura_" + numeroFactura + ".pdf"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos PDF", "pdf"));

        int resultado = fileChooser.showSaveDialog(this);

        if (resultado == JFileChooser.APPROVE_OPTION) {
            File archivo = fileChooser.getSelectedFile();
            String rutaArchivo = archivo.getAbsolutePath();

            // Asegurar que tenga extensión .pdf
            if (!rutaArchivo.toLowerCase().endsWith(".pdf")) {
                rutaArchivo += ".pdf";
            }

            // Generar el PDF
            boolean generado = GeneradorPDF.generarFacturaPDF(datosVenta, rutaArchivo);

            if (generado) {
                int opcion = JOptionPane.showConfirmDialog(this,
                        "Factura generada exitosamente en:\n" + rutaArchivo + "\n\n¿Desea abrir el archivo?",
                        "Éxito",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.INFORMATION_MESSAGE);

                if (opcion == JOptionPane.YES_OPTION) {
                    try {
                        Desktop.getDesktop().open(new File(rutaArchivo));
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this,
                                "No se pudo abrir el archivo automáticamente.",
                                "Advertencia",
                                JOptionPane.WARNING_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error al generar la factura PDF.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}