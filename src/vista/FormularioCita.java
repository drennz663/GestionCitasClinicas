
package vista;

import util.Iconos;

import java.awt.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import dao.CitaDAO;
import modelo.*;
import util.Formularios;
import util.Mensajes;
import dao.ConsultorioDAO;
import dao.TurnoDAO;

public class FormularioCita extends JDialog {

    private static final long serialVersionUID = 1L;
    private JTextField txtPaciente = new JTextField();
    private JTextField txtMedico = new JTextField();
    private JTextField txtFecha = new JTextField();
    private JComboBox<Consultorio> cbConsultorio = new JComboBox<>();
    private JComboBox<Turno> cbTurno = new JComboBox<>();
    private JComboBox<String> cbEstado = new JComboBox<>(new String[]{"PROGRAMADA", "CONFIRMADA"});

    private List<Paciente> pacientes;
    private List<Medico> medicos = new ArrayList<>();
    private Paciente pacienteSeleccionado;
    private Medico medicoSeleccionado;
    private Cita cita;
    private boolean guardado = false;
    private int idMedicoBuscado = -1;
    private int idConsultorioBuscado = -1;
    private LocalDate fechaBuscada;

    public FormularioCita(Window padre, Cita cita, List<Paciente> pacientes, List<Medico> medicos) {
        super(padre, cita == null ? "Agregar Cita" : "Editar Cita", ModalityType.APPLICATION_MODAL);
        Iconos.configurarVentana(this, "cita");
        this.cita = cita;
        this.pacientes = pacientes;

        for (Medico m : medicos) {
            if (m.isActivo() || (cita != null && m.getIdMedico() == cita.getMedico().getIdMedico())) {
                this.medicos.add(m);
            }
        }

        setSize(700, 520);
        setMinimumSize(new Dimension(650, 480));
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ENCABEZADO
        JPanel encabezado = new JPanel(new GridLayout(2, 1, 5, 5));
        encabezado.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));
        JLabel titulo = new JLabel(cita == null ? "Registrar cita" : "Editar cita");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        encabezado.add(titulo);
        encabezado.add(new JLabel("Complete los datos obligatorios (*)"));
        add(encabezado, BorderLayout.NORTH);

        // CAMPOS
        txtPaciente.setEditable(false);
        txtMedico.setEditable(false);

        JButton btnPaciente = new JButton("Buscar", Iconos.cargar("search"));
        JButton btnMedico = new JButton("Buscar", Iconos.cargar("search"));
        JButton btnTurnos = new JButton("Buscar", Iconos.cargar("search"));

        JPanel campoPaciente = new JPanel(new BorderLayout(5, 0));
        campoPaciente.add(txtPaciente, BorderLayout.CENTER);
        campoPaciente.add(btnPaciente, BorderLayout.EAST);

        JPanel campoMedico = new JPanel(new BorderLayout(5, 0));
        campoMedico.add(txtMedico, BorderLayout.CENTER);
        campoMedico.add(btnMedico, BorderLayout.EAST);

        // FORMULARIO
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(5, 25, 15, 25));
        contenido.add(Formularios.seccion("Datos de la cita"));
        contenido.add(Formularios.campo("Paciente *", campoPaciente));
        contenido.add(Formularios.campo("Medico *", campoMedico));
        contenido.add(Formularios.fila("Consultorio *", cbConsultorio, "Fecha (AAAA-MM-DD) *", txtFecha));

        JPanel campoTurno = new JPanel(new BorderLayout(5, 0));
        campoTurno.add(cbTurno, BorderLayout.CENTER);
        campoTurno.add(btnTurnos, BorderLayout.EAST);

        contenido.add(Formularios.fila("Turno *", campoTurno, "Estado *", cbEstado));

        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // MOSTRAR CONSULTORIOS Y TURNOS
        cbConsultorio.setRenderer((lista, valor, indice, seleccionado, foco) -> {
            JLabel lbl = (JLabel) new DefaultListCellRenderer().getListCellRendererComponent(lista, valor, indice,
                    seleccionado, foco);
            if (valor != null)
                lbl.setText(valor.getNombre() + " - " + valor.getDistrito());
            return lbl;
        });

        cbTurno.setRenderer((lista, valor, indice, seleccionado, foco) -> {
            JLabel lbl = (JLabel) new DefaultListCellRenderer().getListCellRendererComponent(lista, valor, indice,
                    seleccionado, foco);
            if (valor != null)
                lbl.setText(valor.getHoraInicio() + " - " + valor.getHoraFin());
            return lbl;
        });

        // BOTONES
        JButton btnCancelar = new JButton("Cancelar", Iconos.cargar("circle-x"));
        JButton btnGuardar = new JButton(cita == null ? "Guardar cita" : "Guardar cambios", Iconos.cargar("save"));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        botones.setBorder(BorderFactory.createEmptyBorder(5, 20, 10, 20));
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        add(botones, BorderLayout.SOUTH);

        // CARGAR DATOS
        cargarConsultorios();
        if (cita == null)
            txtFecha.setText(LocalDate.now().toString());
        else
            cargarDatos();

        // EVENTOS
        btnPaciente.addActionListener(e -> buscarPaciente());
        btnMedico.addActionListener(e -> buscarMedico());
        btnTurnos.addActionListener(e -> cargarTurnos(true));
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> guardar());

        cbConsultorio.addActionListener(e -> limpiarTurnos());
        txtFecha.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                limpiarTurnos();
            }

            public void removeUpdate(DocumentEvent e) {
                limpiarTurnos();
            }

            public void changedUpdate(DocumentEvent e) {
                limpiarTurnos();
            }
        });

        getRootPane().setDefaultButton(btnGuardar);
    }

    // BUSCAR PACIENTE
    private void buscarPaciente() {
        SelectorPersona<Paciente> selector = new SelectorPersona<>(this, "Buscar paciente", pacientes);
        selector.setVisible(true);

        if (selector.getSeleccionado() != null) {
            pacienteSeleccionado = selector.getSeleccionado();
            txtPaciente.setText(pacienteSeleccionado.getNombreCompleto());
        }
    }

    // BUSCAR MEDICO
    private void buscarMedico() {
        SelectorPersona<Medico> selector = new SelectorPersona<>(this, "Buscar medico", medicos);
        selector.setVisible(true);

        if (selector.getSeleccionado() != null) {
            medicoSeleccionado = selector.getSeleccionado();
            txtMedico.setText(medicoSeleccionado.getNombreCompleto());
            limpiarTurnos();
        }
    }

    // CARGAR CONSULTORIOS
    private void cargarConsultorios() {
        try {
            for (Consultorio c : ConsultorioDAO.listarConsultorios())
                cbConsultorio.addItem(c);
            cbConsultorio.setSelectedIndex(-1);
        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar consultorios: " + e.getMessage());
        }
    }

    // CARGAR DATOS AL EDITAR
    private void cargarDatos() {
        pacienteSeleccionado = cita.getPaciente();
        txtPaciente.setText(pacienteSeleccionado.getNombreCompleto());

        medicoSeleccionado = cita.getMedico();
        txtMedico.setText(medicoSeleccionado.getNombreCompleto());
        txtFecha.setText(cita.getFecha().toString());
        cbEstado.setSelectedItem(cita.getEstado());

        for (int i = 0; i < cbConsultorio.getItemCount(); i++) {
            if (cbConsultorio.getItemAt(i).getIdConsultorio() == cita.getConsultorio().getIdConsultorio()) {
                cbConsultorio.setSelectedIndex(i);
                break;
            }
        }

        cargarTurnos(false);

        for (int i = 0; i < cbTurno.getItemCount(); i++) {
            if (cbTurno.getItemAt(i).getIdTurno() == cita.getTurno().getIdTurno()) {
                cbTurno.setSelectedIndex(i);
                break;
            }
        }
    }

    // LIMPIAR TURNOS
    private void limpiarTurnos() {
        cbTurno.removeAllItems();
        fechaBuscada = null;
        idMedicoBuscado = -1;
        idConsultorioBuscado = -1;
    }

    // BUSCAR TURNOS DISPONIBLES
    private void cargarTurnos(boolean mostrarMensajes) {
        limpiarTurnos();
        Consultorio consultorio = (Consultorio) cbConsultorio.getSelectedItem();

        if (medicoSeleccionado == null || consultorio == null) {
            if (mostrarMensajes)
                Mensajes.advertencia(this, "Seleccione medico y consultorio");
            return;
        }

        try {
            LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
            if (fecha.isBefore(LocalDate.now()) && (cita == null || !fecha.equals(cita.getFecha()))) {
                if (mostrarMensajes)
                    Mensajes.advertencia(this, "La fecha no puede ser pasada");
                return;
            }

            int idActual = cita == null ? -1 : cita.getTurno().getIdTurno();
            List<Turno> turnos = TurnoDAO.listarTurnos(medicoSeleccionado, consultorio, fecha, idActual);

            for (Turno turno : turnos) {
                boolean actual = turno.getIdTurno() == idActual;
                if (actual || !fecha.atTime(turno.getHoraInicio()).isBefore(LocalDateTime.now())) {
                    cbTurno.addItem(turno);
                }
            }

            if (cbTurno.getItemCount() == 0) {
                if (mostrarMensajes)
                    Mensajes.advertencia(this, "No hay turnos disponibles");
                return;
            }

            cbTurno.setSelectedIndex(-1);
            idMedicoBuscado = medicoSeleccionado.getIdMedico();
            idConsultorioBuscado = consultorio.getIdConsultorio();
            fechaBuscada = fecha;

        } catch (java.time.format.DateTimeParseException e) {
            if (mostrarMensajes)
                Mensajes.advertencia(this, "Ingrese una fecha valida: AAAA-MM-DD");
        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar turnos: " + e.getMessage());
        }
    }

    // GUARDAR CITA
    private void guardar() {
        Consultorio consultorio = (Consultorio) cbConsultorio.getSelectedItem();
        Turno turno = (Turno) cbTurno.getSelectedItem();

        if (pacienteSeleccionado == null || medicoSeleccionado == null) {
            Mensajes.advertencia(this, "Seleccione paciente y medico");
            return;
        }

        if (consultorio == null || turno == null || fechaBuscada == null
                || medicoSeleccionado.getIdMedico() != idMedicoBuscado
                || consultorio.getIdConsultorio() != idConsultorioBuscado
                || !txtFecha.getText().trim().equals(fechaBuscada.toString())) {
            Mensajes.advertencia(this, "Busque y seleccione un turno disponible");
            return;
        }

        boolean mismoTurno = cita != null && turno.getIdTurno() == cita.getTurno().getIdTurno();

        if (!medicoSeleccionado.isActivo() && !mismoTurno) {
            Mensajes.advertencia(this, "El medico seleccionado esta inactivo");
            return;
        }

        if (!mismoTurno && fechaBuscada.atTime(turno.getHoraInicio()).isBefore(LocalDateTime.now())) {
            Mensajes.advertencia(this, "El turno seleccionado ya paso");
            return;
        }

        // RF-17
        try {
            if (Cita.tieneCita(CitaDAO.listar(), turno, cita == null ? 0 : cita.getIdCita())) {
                Mensajes.advertencia(this, "El medico ya tiene una cita en ese horario");
                return;
            }

            Cita datos = new Cita(pacienteSeleccionado, turno, (String) cbEstado.getSelectedItem());

            if (cita == null) {
                CitaDAO.registrar(datos);
            } else {
                datos.setIdCita(cita.getIdCita());
                CitaDAO.modificar(datos);
            }

            guardado = true;
            dispose();

        } catch (Exception e) {
            Mensajes.error(this, "Error al guardar cita: " + e.getMessage());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }
}
