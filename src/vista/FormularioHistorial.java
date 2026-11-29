package vista;

import util.Iconos;

import dao.HistorialDAO;
import dao.PacienteDAO;
import modelo.HistorialClinico;
import modelo.Paciente;
import util.Mensajes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class FormularioHistorial extends JDialog {
    private static final long serialVersionUID = 1L;
    private JList<Paciente> pacientesListUI;
    private DefaultListModel<Paciente> modeloPacientes;
    private JTextArea PacienteElegido;
    private JTextField AntecedenteField;
    private JTextField TipoField;

    public FormularioHistorial(Window ventanita) {
        super(ventanita, ModalityType.APPLICATION_MODAL);
        Iconos.configurarVentana(this, "historial");
        setTitle("Registrando un historial...");
        setSize(550, 650);
        setLocationRelativeTo(ventanita);
        setResizable(false);

        construirFormulario();
        cargarPacientes();
    }

    private void construirFormulario() {
        JPanel principal = new JPanel(new BorderLayout(10, 15));
        principal.setBackground(new Color(245, 248, 250));
        principal.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Nuevo historial");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(25, 70, 100));
        // Lista de pacientes
        modeloPacientes = new DefaultListModel<>();
        pacientesListUI = new JList<>(modeloPacientes);

        pacientesListUI.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        pacientesListUI.setVisibleRowCount(5);

        JScrollPane scrollPacientes = new JScrollPane(pacientesListUI);
        scrollPacientes.setPreferredSize(new Dimension(450, 110));

        // Área del paciente seleccionado
        PacienteElegido = new JTextArea(2, 20);
        PacienteElegido = new JTextArea(2, 20);
        PacienteElegido.setEditable(false);
        PacienteElegido.setLineWrap(true);
        PacienteElegido.setWrapStyleWord(true);

        JScrollPane scrollElegido = new JScrollPane(PacienteElegido);

        pacientesListUI.addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                Paciente seleccionado = pacientesListUI.getSelectedValue();

                if (seleccionado != null) {
                    PacienteElegido.setText(
                            seleccionado.getNombreCompleto());
                } else {
                    PacienteElegido.setText("");
                }
            }

        });

        // Panel para seleccionar paciente
        JPanel seleccion = new JPanel(new BorderLayout(5, 5));
        seleccion.setOpaque(false);

        seleccion.add(new JLabel("Seleccione un paciente:"), BorderLayout.NORTH);
        seleccion.add(scrollPacientes, BorderLayout.CENTER);

        // Panel para mostrar paciente elegido
        JPanel elegido = new JPanel(new BorderLayout(5, 5));
        elegido.setOpaque(false);

        elegido.add(new JLabel("Paciente elegido:"), BorderLayout.NORTH);
        elegido.add(scrollElegido, BorderLayout.CENTER);

        // Agrupar ambos paneles
        JPanel informacionPaciente = new JPanel(new GridLayout(2, 1, 5, 10));
        informacionPaciente.setOpaque(false);

        informacionPaciente.add(seleccion);
        informacionPaciente.add(elegido);

        // Panel superior con título
        JPanel superior = new JPanel(new BorderLayout(5, 10));
        superior.setOpaque(false);

        superior.add(title, BorderLayout.NORTH);
        superior.add(informacionPaciente, BorderLayout.CENTER);

        // Campos del historial
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 5, 7, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);

        AntecedenteField = new JTextField(20);
        TipoField = new JTextField(20);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        campos.add(new JLabel("Antecedentes:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        campos.add(AntecedenteField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        campos.add(new JLabel("Tipo de sangre:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        campos.add(TipoField, gbc);

        // Distribución principal
        principal.add(superior, BorderLayout.NORTH);
        principal.add(campos, BorderLayout.CENTER);

        // Botones
        JButton Guardando = new JButton("Registrar", Iconos.cargar("save"));
        JButton Cancelar = new JButton("Cancelar", Iconos.cargar("circle-x"));

        Guardando.addActionListener(e -> NuevoHistorial());

        Cancelar.addActionListener(e -> dispose());

        JPanel botones = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0));

        botones.setOpaque(false);
        botones.add(Cancelar);
        botones.add(Guardando);

        principal.add(botones, BorderLayout.SOUTH);

        setContentPane(principal);
    }

    private void cargarPacientes() {

        try {

            List<Paciente> pacientes = PacienteDAO.listar();

            modeloPacientes.clear();

            for (Paciente paciente : pacientes) {
                modeloPacientes.addElement(paciente);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this, "Error al cargar los pacientes: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);

        }

    }

    private void NuevoHistorial() {
        System.out.println(">>> NuevoHistorial() EJECUTADO");

        String verificador = PacienteElegido.getText().trim();
        LocalDateTime fechaCreacion = LocalDateTime.now();
        String antecedentes = AntecedenteField.getText().trim();
        String tipoSangre = TipoField.getText().trim();

        if (antecedentes.isEmpty() || tipoSangre.isEmpty() || verificador.isEmpty()) {
            Mensajes.advertencia(this, "No podemos registrar el historial si los campos no han sido llenados, rellena"
                    + " todos los campos");
        }

        try {

            Paciente pacienteSeleccionado = pacientesListUI.getSelectedValue();

            HistorialClinico newH = new HistorialClinico(
                    pacienteSeleccionado,
                    fechaCreacion,
                    antecedentes,
                    tipoSangre);

            boolean funciono = HistorialDAO.registrar(newH);

            if (funciono) {

                Mensajes.informar(this, "Se logro guardar el nuevo historial");

                dispose();

            } else {

                Mensajes.advertencia(this, "Parece que hubo un problema...");
            }

        } catch (SQLException e2) {

            Mensajes.error(this, "Hubo un error al guardar el historial: " + e2.getMessage());

        } catch (IllegalArgumentException e3) {

            Mensajes.error(this, "Un problema con datos....: " + e3.getMessage());
        }
    }
}
