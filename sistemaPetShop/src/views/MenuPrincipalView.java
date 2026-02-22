package views;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class MenuPrincipalView extends JFrame {

    private JButton btnProductos;
    private JButton btnClientes;
    private JButton btnVentas;
    private JButton btnReportes;
    private JButton btnCategorias;
    private JButton btnSalir;

    public MenuPrincipalView() {

        setTitle("Sistema de Gestión de Ventas para Mascotas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        //  PANTALLA COMPLETA
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(false);

        // Fondo
        FondoPanel fondo = new FondoPanel();
        fondo.setLayout(new BorderLayout());
        add(fondo);

        // PANEL SUPERIOR CON BOTONES
        JPanel panelBotones = new JPanel();
        panelBotones.setOpaque(false);
        panelBotones.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 25));

        btnCategorias = crearBoton("Categorías", "/icons/categorias.png");
        btnProductos = crearBoton("Productos", "/icons/lista.png");
        btnClientes = crearBoton("Clientes", "/icons/cliente.png");
        btnVentas = crearBoton("Ventas", "/icons/ventas.png");
        btnReportes = crearBoton("Reportes", "/icons/reportes.png");
        btnSalir = crearBoton("Salir", "/icons/cerrar-sesion.png");

        // Acción para abrir vistas
        btnCategorias.addActionListener(e -> {
            new CategoriasView(this).setVisible(true);
            this.setVisible(false);
        });

        btnProductos.addActionListener(e -> {
            new ProductosView(this).setVisible(true);
            this.setVisible(false);
        });

        btnClientes.addActionListener(e -> {
            new ClientesView(this).setVisible(true);
            this.setVisible(false);
        });

        btnVentas.addActionListener(e -> {
            new VentasView(this).setVisible(true);
            this.setVisible(false);
        });


        btnReportes.addActionListener(e -> {
            new ReportesView(this).setVisible(true);
            this.setVisible(false);
        });

        panelBotones.add(btnCategorias);
        panelBotones.add(btnProductos);
        panelBotones.add(btnClientes);
        panelBotones.add(btnVentas);
        panelBotones.add(btnReportes);
        panelBotones.add(btnSalir);

        fondo.add(panelBotones, BorderLayout.NORTH);

        // Acción de salir
        btnSalir.addActionListener(e -> System.exit(0));
    }

    // =======================================
    //   BOTÓN CON GLASS + EFECTO HOVER REAL
    // =======================================
    private JButton crearBoton(String texto, String rutaIcono) {

        final Color[] bgColor = { new Color(255, 255, 255, 180) };

        JButton btn = new JButton(texto) {

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(bgColor[0]);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 25, 25));

                super.paintComponent(g2);
                g2.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(150, 150, 150));
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 25, 25));
                g2.dispose();
            }
        };

        btn.setPreferredSize(new Dimension(180, 55));
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setVerticalTextPosition(SwingConstants.BOTTOM);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        btn.setIconTextGap(4);

        try {
            btn.setIcon(new ImageIcon(getClass().getResource(rutaIcono)));
        } catch (Exception e) {
            System.out.println("No se encontró icono: " + rutaIcono);
        }

        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);

        btn.addMouseListener(new MouseAdapter() {

            Color normalBg = new Color(255, 255, 255, 180);
            Color hoverBg = new Color(255, 255, 255, 230);

            @Override
            public void mouseEntered(MouseEvent e) {
                bgColor[0] = hoverBg;
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btn.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                bgColor[0] = normalBg;
                btn.repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                btn.setLocation(btn.getX(), btn.getY() + 2);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                btn.setLocation(btn.getX(), btn.getY() - 2);
            }
        });

        return btn;
    }

    class FondoPanel extends JPanel {
        private Image imagen;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (imagen == null) {
                imagen = new ImageIcon(getClass().getResource("/images/fondo_menu.png")).getImage();
            }

            g.drawImage(imagen, 0, 0, getWidth(), getHeight(), this);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("com.jtattoo.plaf.acryl.AcrylLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }

        new MenuPrincipalView().setVisible(true);
    }
}
