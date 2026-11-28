package vista;

import dao.HistorialDAO;
import modelo.HistorialClinico;
import modelo.Medico;
import modelo.Paciente;
import util.Iconos;
import util.Mensajes;
import util.Tablas;
import dao.HistorialDAO;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PanelHistorial extends JPanel {
    private static final long serialVersionUID = 1L;
    private DefaultTableModel modelo;
    private JTable tabla;
    private List<HistorialClinico> hc = new ArrayList<>();

    private JTextField txtBuscar = new JTextField(25) {
        private static final long serialVersionUID = 1L;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                g.setColor(Color.GRAY);
                g.setFont(getFont());
                g.drawString("Revisar historial de paciente...", 8, getHeight() / 2 + 5);
            }
        }
    };

    public PanelHistorial(){
        setLayout(new BorderLayout(10, 15));
        setBackground(new Color(245, 248, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // TITULO
        JLabel titulo = new JLabel("GESTION DE HISTORIAL");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(new Color(25, 70, 100));

        // BUSCADOR
        JPanel buscador = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );
        buscador.setOpaque(false);

        txtBuscar.setPreferredSize(new Dimension(280, 28));
        buscador.add(txtBuscar);

        // BOTONES
        JButton btnAgregar = new JButton(
                "Agregar", Iconos.cargar("plus")
        );

        btnAgregar.setPreferredSize(new Dimension(130, 35));

        JPanel botones = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        botones.setOpaque(false);

        botones.add(btnAgregar);

        // HERRAMIENTAS
        JPanel herramientas = new JPanel(
                new BorderLayout(10, 0)
        );
        herramientas.setOpaque(false);

        herramientas.add(buscador, BorderLayout.WEST);
        herramientas.add(botones, BorderLayout.EAST);

        // PANEL SUPERIOR
        JPanel superior = new JPanel(
                new BorderLayout(10, 15)
        );
        superior.setOpaque(false);

        superior.add(titulo, BorderLayout.NORTH);
        superior.add(herramientas, BorderLayout.SOUTH);

        add(superior, BorderLayout.NORTH);

        // TABLA
        String[] columnas = {
                "IDHistorial",
                "Nombre del paciente",
                "Fecha",
                "Antecedentes",
                "Tipo de sangre"
        };

        modelo = new DefaultTableModel(columnas, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(
                    int fila, int columna
            ) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        int[] anchos = {
                63, 160, 110, 130, 100
        };
        Tablas.configurar(tabla, anchos);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        btnAgregar.addActionListener(e -> {
            FormularioHistorial formulario = new FormularioHistorial(
                    SwingUtilities.getWindowAncestor(this)
            );

            formulario.setVisible(true);

            cargarHistorial();
        });
        txtBuscar.getDocument().addDocumentListener(
                new DocumentListener() {
                    public void insertUpdate(DocumentEvent e) {
                        mostrarHistorial();
                    }
                    public void removeUpdate(DocumentEvent e) {
                        mostrarHistorial();
                    }
                    public void changedUpdate(DocumentEvent e) {
                        mostrarHistorial();
                    }
                }
        );
        cargarHistorial();
    }

    private void cargarHistorial() {
        try {
            hc = new HistorialDAO().listar();
            mostrarHistorial();

        } catch (SQLException e) {
            Mensajes.error(this, "Error al cargar historial: " + e.getMessage());
        }
    }

    private void mostrarHistorial() {

        String buscar = txtBuscar.getText()
                .trim()
                .toLowerCase();

        modelo.setRowCount(0);

        for (HistorialClinico historial : hc) {

            String nombres = historial.getPaciente().getNombres() == null
                    ? ""
                    : historial.getPaciente().getNombres().toLowerCase();


            // FILTRAR POR nombre del paciente
            boolean coincide = nombres.contains(buscar);

            if (!coincide) {
                continue;
            }

            modelo.addRow(new Object[]{
                    historial.getIdHistorial(),
                    historial.getPaciente().getNombres(),
                    historial.getFechaCreacion(),
                    historial.getAntecedentes(),
                    historial.getTipoSangre()
            });
        }
    }
}
