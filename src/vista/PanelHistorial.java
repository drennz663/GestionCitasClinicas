package vista;

import dao.DiagnosticoDAO;
import dao.HistorialDAO;
import dao.RecetaDAO;
import modelo.Diagnostico;
import modelo.HistorialClinico;
import util.Iconos;
import util.Mensajes;
import util.Placeholder;
import util.Tablas;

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
    private JTextField txtDni = new JTextField(10);
    private JTextField txtBuscar = new Placeholder(25, "Revisar historial de paciente...");
    public PanelHistorial() {
        setLayout(new BorderLayout(10, 15));
        setBackground(new Color(245, 248, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // TITULO
        JLabel titulo = new JLabel("GESTION DE HISTORIAL");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(new Color(25, 70, 100));

        // BUSCADOR
        JPanel buscador = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0));
        buscador.setOpaque(false);

        txtBuscar.setPreferredSize(new Dimension(280, 28));
        buscador.add(txtBuscar);
        JButton btnRecetas = new JButton("Recetas", Iconos.cargar("pill"));
        JButton btnResumen = new JButton("Resumen atencion", Iconos.cargar("file-text"));
        buscador.add(new JLabel("   DNI: "));
        buscador.add(txtDni);
        buscador.add(btnRecetas);
        buscador.add(btnResumen);
        btnRecetas.addActionListener(e -> consultarRecetas());
        btnResumen.addActionListener(e -> consultarResumen());

        // BOTONES
        JButton btnAgregar = new JButton(
                "Agregar", Iconos.cargar("plus"));

        btnAgregar.setPreferredSize(new Dimension(130, 35));

        JPanel botones = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);

        botones.add(btnAgregar);

        // HERRAMIENTAS
        JPanel herramientas = new JPanel(
                new BorderLayout(10, 0));
        herramientas.setOpaque(false);

        herramientas.add(buscador, BorderLayout.WEST);
        herramientas.add(botones, BorderLayout.EAST);

        // PANEL SUPERIOR
        JPanel superior = new JPanel(
                new BorderLayout(10, 15));
        superior.setOpaque(false);

        superior.add(titulo, BorderLayout.NORTH);
        superior.add(herramientas, BorderLayout.SOUTH);

        add(superior, BorderLayout.NORTH);

        // TABLA
        String[] columnas = {
        	    "IDHistorial",
        	    "DNI",
        	    "Nombre completo",
        	    "Fecha",
        	    "Antecedentes",
        	    "Tipo de sangre"
        	};
        modelo = new DefaultTableModel(columnas, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(
                    int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        int[] anchos = { 50, 80, 200, 110, 200, 50 };
        Tablas.configurar(tabla, anchos);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        btnAgregar.addActionListener(e -> {
            FormularioHistorial formulario = new FormularioHistorial(
                    SwingUtilities.getWindowAncestor(this));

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
                });
        cargarHistorial();
    }

    private void consultarRecetas() {
        String dni = txtDni.getText().trim();
        try {
            List<String> recetas = RecetaDAO.listarPorDni(dni);
            if (recetas.isEmpty()) {
                Mensajes.informar(this, "No hay recetas para el DNI " + dni);
                return;
            }
            mostrar("Recetas del paciente", String.join("\n", recetas));
        } catch (SQLException e) {
            Mensajes.error(this, "Error al consultar recetas: " + e.getMessage());
        }
    }
    private void consultarResumen() {
        String dni = txtDni.getText().trim();
        try {
            StringBuilder texto = new StringBuilder();
            for (DiagnosticoDAO.AtencionResumen a : DiagnosticoDAO.listarAtenciones()) {
                if (!a.dni().equals(dni)) {
                    continue;
                }
                texto.append("Paciente: ").append(a.paciente()).append("\n");
                texto.append("Motivo: ").append(a.motivo()).append("\n");
                texto.append("Diagnosticos:\n");
                for (Diagnostico d : DiagnosticoDAO.listarPorAtencion(a.idAtencion())) {
                    texto.append("  - ").append(d.getDescripcion()).append("\n");
                }
                texto.append("Medicamentos:\n");
                for (String m : RecetaDAO.listarPorAtencion(a.idAtencion())) {
                    texto.append("  - ").append(m).append("\n");
                }
                texto.append("\n");
            }
            if (texto.length() == 0) {
                Mensajes.informar(this, "No hay atenciones para el DNI " + dni);
                return;
            }
            mostrar("Resumen de atencion", texto.toString());
        } catch (SQLException e) {
            Mensajes.error(this, "Error al consultar el resumen: " + e.getMessage());
        }
    }

    private void mostrar(String titulo, String texto) {
        JTextArea area = new JTextArea(texto);
        area.setEditable(false);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(650, 300));
        JOptionPane.showMessageDialog(this, scroll, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    private void cargarHistorial() {
        try {
            new HistorialDAO();
			hc = HistorialDAO.listar();
            mostrarHistorial();

        } catch (SQLException e) {
            Mensajes.error(this, "Error al cargar historial: " + e.getMessage());
        }
    }


private void mostrarHistorial() {
    String buscar = txtBuscar.getText().trim().toLowerCase();
    modelo.setRowCount(0);

    for (HistorialClinico historial : hc) {
        String nombreCompleto = historial.getPaciente().getNombreCompleto();
        String dni = historial.getPaciente().getDni();

        if (!nombreCompleto.toLowerCase().contains(buscar)
                && !dni.contains(buscar)) {
            continue;
        }

        modelo.addRow(new Object[]{
            historial.getIdHistorial(),
            dni,
            nombreCompleto,
            historial.getFechaCreacion(),
            historial.getAntecedentes(),
            historial.getTipoSangre()
        });
    }
}

}
