
package vista;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import dao.PacienteDAO;
import modelo.Paciente;
import modelo.Persona;
import util.Iconos;
import util.Tablas;
import util.Mensajes;
import util.Placeholder;
import interfaces.Consultable;

public class PanelPacientes extends JPanel {

    private static final long serialVersionUID = 1L;
    private DefaultTableModel modelo;
    private JTable tabla;
    private List<Paciente> pacientes = new ArrayList<>();
    private JTextField txtBuscar = new Placeholder(25, "Buscar por DNI o nombres...");

    public PanelPacientes() {
        setLayout(new BorderLayout(10, 15));
        setBackground(new Color(245, 248, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // TITULO
        JLabel titulo = new JLabel("GESTION DE PACIENTES");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(new Color(25, 70, 100));

        // BUSCADOR
        JPanel buscador = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buscador.setOpaque(false);
        txtBuscar.setPreferredSize(new Dimension(280, 28));
        buscador.add(txtBuscar);

        // BOTONES
        JButton btnAgregar = new JButton("Agregar", Iconos.cargar("plus"));
        JButton btnEditar = new JButton("Editar", Iconos.cargar("pencil"));
        JButton btnEliminar = new JButton("Eliminar", Iconos.cargar("trash-2"));
        JButton btnReporte = new JButton("Reporte", Iconos.cargar("file-text"));
        JButton btnRecargar = new JButton(Iconos.cargar("refresh-cw"));

        btnAgregar.setPreferredSize(new Dimension(110, 28));
        btnEditar.setPreferredSize(new Dimension(100, 28));
        btnEliminar.setPreferredSize(new Dimension(110, 28));
        btnReporte.setPreferredSize(new Dimension(110, 28));
        btnRecargar.setPreferredSize(new Dimension(42, 28));
        btnRecargar.setToolTipText("Recargar lista de pacientes");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.add(btnAgregar);
        botones.add(btnEditar);
        botones.add(btnEliminar);
        botones.add(btnReporte);
        botones.add(btnRecargar);

        JPanel herramientas = new JPanel(new BorderLayout(10, 0));
        herramientas.setOpaque(false);
        herramientas.add(buscador, BorderLayout.WEST);
        herramientas.add(botones, BorderLayout.EAST);

        JPanel superior = new JPanel(new BorderLayout(10, 15));
        superior.setOpaque(false);
        superior.add(titulo, BorderLayout.NORTH);
        superior.add(herramientas, BorderLayout.SOUTH);
        add(superior, BorderLayout.NORTH);

        // TABLA
        String[] columnas = {"ID", "DNI", "Nombres", "Apellido Paterno", "Apellido Materno", "Fecha Nacimiento", "Sexo",
                "Direccion", "Telefono", "Correo", "Seguro"};

        modelo = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        int[] anchos = {50, 100, 140, 150, 150, 140, 60, 220, 110, 220, 120};
        Tablas.configurar(tabla, anchos);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // EVENTOS
        btnAgregar.addActionListener(e -> agregarPaciente());
        btnEditar.addActionListener(e -> editarPaciente());
        btnEliminar.addActionListener(e -> eliminarPaciente());
        btnRecargar.addActionListener(e -> cargarPacientes());
        btnReporte.addActionListener(e -> verReporte());

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                mostrarPacientes();
            }
            public void removeUpdate(DocumentEvent e) {
                mostrarPacientes();
            }
            public void changedUpdate(DocumentEvent e) {
                mostrarPacientes();
            }
        });

        cargarPacientes();
    }

    // CARGAR DESDE BD
    private void cargarPacientes() {
        try {
            pacientes = PacienteDAO.listar();
            mostrarPacientes();
        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar pacientes: " + e.getMessage());
        }
    }

    // MOSTRAR PACIENTES
    private void mostrarPacientes() {
        modelo.setRowCount(0);
        for (Paciente p : Persona.buscarPersonas(pacientes, txtBuscar.getText())) {
            modelo.addRow(new Object[]{
                    p.getIdPaciente(),
                    p.getDni(),
                    p.getNombres(),
                    p.getApellidoPaterno(),
                    p.getApellidoMaterno(),
                    p.getFechaNacimiento(),
                    p.getSexo(),
                    p.getDireccion(),
                    p.getTelefono(),
                    p.getCorreo(),
                    p.getSeguro().getNombreSeguro()
            });
        }
    }

    // AGREGAR PACIENTE
    private void agregarPaciente() {
        abrirFormulario(null);
    }

    // EDITAR PACIENTE
    private void editarPaciente() {
        Paciente p = obtenerPacienteSeleccionado();
        if (p == null) {
            Mensajes.advertencia(this, "Seleccione un paciente para editar");
            return;
        }
        abrirFormulario(p);
    }

    // ELIMINAR PACIENTE
    private void eliminarPaciente() {
        Paciente p = obtenerPacienteSeleccionado();
        if (p == null) {
            Mensajes.advertencia(this, "Seleccione un paciente para eliminar");
            return;
        }
        if (Mensajes.confirmar(this, "¿Desea eliminar a " + p.getNombreCompleto() + "?")) {
            try {
                PacienteDAO.eliminar(p.getIdPaciente());
                Mensajes.exito(this, "Paciente eliminado correctamente");
                cargarPacientes();
            } catch (Exception e) {
                Mensajes.error(this, "Error al eliminar: " + e.getMessage());
            }
        }
    }

    // OBTENER PACIENTE SELECCIONADO
    private Paciente obtenerPacienteSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1)
            return null;

        int id = (int) tabla.getValueAt(fila, 0);
        return Paciente.obtenerPacientePorId(pacientes, id);
    }

    private void abrirFormulario(Paciente p) {
        FormularioPaciente formulario = new FormularioPaciente(SwingUtilities.getWindowAncestor(this), p);
        formulario.setVisible(true);
        if (formulario.isGuardado())
            cargarPacientes();
    }

    private void verReporte() {
        try {
            List<Paciente> pacientes = PacienteDAO.listar();

            StringBuilder reporte = new StringBuilder();
            reporte.append("REPORTE GENERAL DE PACIENTES\n");
            reporte.append("========================================\n");
            reporte.append("Total de pacientes: ").append(pacientes.size()).append("\n\n");

            for (Paciente paciente : pacientes) {
                Consultable consultable = paciente;
                reporte.append(consultable.mostrarInformacion());
                reporte.append("\n----------------------------------------\n\n");
            }

            JTextArea txtReporte = new JTextArea(reporte.toString());
            txtReporte.setEditable(false);
            txtReporte.setFont(new Font("Monospaced", Font.PLAIN, 13));
            txtReporte.setMargin(new Insets(15, 15, 15, 15));
            txtReporte.setCaretPosition(0);

            JScrollPane scroll = new JScrollPane(txtReporte);
            scroll.setPreferredSize(new Dimension(600, 450));

            Mensajes.reporte(this, scroll, "Reporte general de pacientes");

        } catch (Exception e) {
            Mensajes.error(this, "Error al generar reporte: " + e.getMessage());
        }
    }
}
