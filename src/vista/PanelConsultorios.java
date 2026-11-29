
package vista;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import dao.ConsultorioDAO;
import modelo.Consultorio;
import util.Iconos;
import util.Mensajes;
import util.Placeholder;
import util.Tablas;

public class PanelConsultorios extends JPanel {

    private static final long serialVersionUID = 1L;
    private DefaultTableModel modelo;
    private JTable tabla;
    private List<Consultorio> consultorios = new ArrayList<>();
    private JTextField txtBuscar = new Placeholder(25, "Buscar consultorio...");

    public PanelConsultorios() {
        setLayout(new BorderLayout(10, 15));
        setBackground(new Color(245, 248, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // TITULO PRINCIPAL
        JLabel titulo = new JLabel("GESTION DE CONSULTORIOS");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(new Color(25, 70, 100));
        add(titulo, BorderLayout.NORTH);

        // SUBPESTAÑAS
        JTabbedPane secciones = new JTabbedPane();
        secciones.setFont(new Font("SansSerif", Font.BOLD, 12));
        secciones.addTab("Consultorios", crearPanelConsultorios());
        secciones.addTab("Horarios y turnos", new PanelHorarios());

        add(secciones, BorderLayout.CENTER);
        cargarConsultorios();
    }

    // PANEL DE REGISTRO Y LISTADO DE CONSULTORIOS
    private JPanel crearPanelConsultorios() {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(new Color(245, 248, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // BUSCADOR
        JPanel buscador = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buscador.setOpaque(false);
        txtBuscar.setPreferredSize(new Dimension(280, 28));
        buscador.add(txtBuscar);

        // BOTONES
        JButton btnAgregar = new JButton("Agregar", Iconos.cargar("plus"));
        JButton btnEditar = new JButton("Editar", Iconos.cargar("pencil"));
        JButton btnRecargar = new JButton(Iconos.cargar("refresh-cw"));

        btnAgregar.setPreferredSize(new Dimension(110, 28));
        btnEditar.setPreferredSize(new Dimension(100, 28));
        btnRecargar.setPreferredSize(new Dimension(42, 28));
        btnRecargar.setToolTipText("Recargar consultorios");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.add(btnAgregar);
        botones.add(btnEditar);
        botones.add(btnRecargar);

        JPanel superior = new JPanel(new BorderLayout(10, 0));
        superior.setOpaque(false);
        superior.add(buscador, BorderLayout.WEST);
        superior.add(botones, BorderLayout.EAST);
        panel.add(superior, BorderLayout.NORTH);

        // TABLA
        modelo = new DefaultTableModel(new String[]{"ID", "Nombre", "Distrito", "Direccion"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        Tablas.configurar(tabla, new int[]{50, 200, 160, 260});
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        // EVENTOS
        btnAgregar.addActionListener(e -> abrirFormulario(null));

        btnEditar.addActionListener(e -> {
            Consultorio c = obtenerConsultorioSeleccionado();
            if (c == null) {
                Mensajes.advertencia(this, "Seleccione un consultorio para editar");
                return;
            }
            abrirFormulario(c);
        });

        btnRecargar.addActionListener(e -> cargarConsultorios());

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                mostrarConsultorios();
            }
            public void removeUpdate(DocumentEvent e) {
                mostrarConsultorios();
            }
            public void changedUpdate(DocumentEvent e) {
                mostrarConsultorios();
            }
        });

        return panel;
    }

    // CARGAR CONSULTORIOS
    private void cargarConsultorios() {
        try {
            consultorios = ConsultorioDAO.listarConsultorios();
            mostrarConsultorios();
        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar consultorios: " + e.getMessage());
        }
    }

    // MOSTRAR CONSULTORIOS
    private void mostrarConsultorios() {
        modelo.setRowCount(0);
        String texto = txtBuscar.getText().trim().toLowerCase();

        for (Consultorio c : consultorios) {
            if (c.getNombre().toLowerCase().contains(texto) ||
                    c.getDistrito().toLowerCase().contains(texto)) {

                modelo.addRow(new Object[]{
                        c.getIdConsultorio(), c.getNombre(),
                        c.getDistrito(), c.getDireccion()
                });
            }
        }
    }

    // OBTENER CONSULTORIO SELECCIONADO
    private Consultorio obtenerConsultorioSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1)
            return null;

        int id = (int) tabla.getValueAt(fila, 0);
        for (Consultorio c : consultorios) {
            if (c.getIdConsultorio() == id)
                return c;
        }
        return null;
    }

    // ABRIR FORMULARIO
    private void abrirFormulario(Consultorio c) {
        FormularioConsultorio formulario = new FormularioConsultorio(
                SwingUtilities.getWindowAncestor(this), c);
        formulario.setVisible(true);
        if (formulario.isGuardado())
            cargarConsultorios();
    }
}
