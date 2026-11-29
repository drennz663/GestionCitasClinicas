
package vista;

import util.Iconos;
import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import dao.CitaDAO;
import dao.ConsultorioDAO;
import dao.TurnoDAO;
import modelo.*;
import util.Formularios;
import util.Mensajes;

public class FormularioCita extends JDialog {

    private static final long serialVersionUID = 1L;

    private JTextField txtPaciente = new JTextField();
    private JTextField txtMedico = new JTextField();
    private JComboBox<Consultorio> cbConsultorio = new JComboBox<>();
    private JComboBox<LocalDate> cbFecha = new JComboBox<>();
    private JComboBox<Turno> cbTurno = new JComboBox<>();
    private JComboBox<String> cbEstado = new JComboBox<>(
            new String[]{"PROGRAMADA", "CONFIRMADA"});

    private List<Medico> medicos = new ArrayList<>();
    private Paciente pacienteSeleccionado;
    private Medico medicoSeleccionado;
    private Cita cita;
    private boolean guardado = false;

    private int idMedicoBuscado = -1;
    private int idConsultorioBuscado = -1;
    private LocalDate fechaBuscada;

    public FormularioCita(Window padre, Cita cita,
            List<Paciente> pacientes, List<Medico> medicos) {

        super(padre, cita == null ? "Agregar Cita" : "Editar Cita",
                ModalityType.APPLICATION_MODAL);

        Iconos.configurarVentana(this, "cita");
        this.cita = cita;

        for (Medico m : medicos) {
            if (m.isActivo() || (cita != null
                    && m.getIdMedico() == cita.getMedico().getIdMedico())) {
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

        JButton btnMedico = new JButton("Buscar", Iconos.cargar("search"));
        JButton btnTurnos = new JButton("Buscar", Iconos.cargar("search"));

        JPanel campoPaciente = new JPanel(new BorderLayout(5, 0));
        campoPaciente.add(txtPaciente, BorderLayout.CENTER);

        JPanel campoMedico = new JPanel(new BorderLayout(5, 0));
        campoMedico.add(txtMedico, BorderLayout.CENTER);
        campoMedico.add(btnMedico, BorderLayout.EAST);

        JPanel campoTurno = new JPanel(new BorderLayout(5, 0));
        campoTurno.add(cbTurno, BorderLayout.CENTER);
        campoTurno.add(btnTurnos, BorderLayout.EAST);

        // FORMULARIO
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(5, 25, 15, 25));

        contenido.add(Formularios.seccion("Datos de la cita"));
        contenido.add(Formularios.campo("Paciente *", campoPaciente));
        contenido.add(Formularios.campo("Medico *", campoMedico));
        contenido.add(Formularios.fila(
                "Consultorio *", cbConsultorio,
                "Fecha disponible *", cbFecha));
        contenido.add(Formularios.fila(
                "Turno *", campoTurno,
                "Estado *", cbEstado));

        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // MOSTRAR NOMBRE DEL CONSULTORIO
        cbConsultorio.setRenderer((lista, valor, indice, seleccionado, foco) -> {
            JLabel lbl = (JLabel) new DefaultListCellRenderer()
                    .getListCellRendererComponent(
                            lista, valor, indice, seleccionado, foco);

            if (valor != null) {
                lbl.setText(valor.getNombre() + " - " + valor.getDistrito());
            }
            return lbl;
        });

        // MOSTRAR FECHAS EN FORMATO DIA/MES/AÑO
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        cbFecha.setRenderer((lista, valor, indice, seleccionado, foco) -> {
            JLabel lbl = (JLabel) new DefaultListCellRenderer()
                    .getListCellRendererComponent(
                            lista, valor, indice, seleccionado, foco);

            if (valor != null) {
                lbl.setText(valor.format(formato));
            }
            return lbl;
        });

        // MOSTRAR HORARIOS DEL TURNO
        cbTurno.setRenderer((lista, valor, indice, seleccionado, foco) -> {
            JLabel lbl = (JLabel) new DefaultListCellRenderer()
                    .getListCellRendererComponent(
                            lista, valor, indice, seleccionado, foco);

            if (valor != null) {
                lbl.setText(valor.getHoraInicio() + " - " + valor.getHoraFin());
            }
            return lbl;
        });

        // BOTONES
        JButton btnCancelar = new JButton("Cancelar", Iconos.cargar("circle-x"));
        JButton btnGuardar = new JButton(
                cita == null ? "Guardar cita" : "Guardar cambios",
                Iconos.cargar("save"));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        botones.setBorder(BorderFactory.createEmptyBorder(5, 20, 10, 20));
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        add(botones, BorderLayout.SOUTH);

        // CARGAR DATOS ANTES DE REGISTRAR EVENTOS
        cargarConsultorios();

        if (cita == null) {
            cbConsultorio.removeAllItems();
        } else {
            cargarDatos();
        }

        // EVENTOS
        btnMedico.addActionListener(e -> buscarMedico());
        btnTurnos.addActionListener(e -> cargarTurnos(true));
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> guardar());

        cbConsultorio.addActionListener(e -> cargarFechas());
        cbFecha.addActionListener(e -> limpiarTurnos());

        getRootPane().setDefaultButton(btnGuardar);
    }

    // PACIENTE ELEGIDO DESDE PANELCITAS
    public void seleccionarPaciente(Paciente paciente) {
        if (paciente != null) {
            pacienteSeleccionado = paciente;
            txtPaciente.setText(paciente.getNombreCompleto());
        }
    }

    // BUSCAR MEDICO
    private void buscarMedico() {
        SelectorPersona<Medico> selector =
                new SelectorPersona<>(this, "Buscar medico", medicos);

        selector.setVisible(true);

        if (selector.getSeleccionado() != null) {
            medicoSeleccionado = selector.getSeleccionado();
            txtMedico.setText(medicoSeleccionado.getNombreCompleto());
            cargarConsultorios();
        }
    }

    // CARGAR TODOS LOS CONSULTORIOS
	private void cargarConsultorios() {
		cbConsultorio.removeAllItems();
		cbFecha.removeAllItems();
		limpiarTurnos();

		if (medicoSeleccionado == null)
			return;

		try {
			int idActual = cita == null ? -1 : cita.getTurno().getIdTurno();

			for (Consultorio consultorio : ConsultorioDAO.listarConsultorios()) {

				List<LocalDate> fechas = TurnoDAO.listarFechasDisponibles(medicoSeleccionado, consultorio, idActual);

				if (!fechas.isEmpty()) {
					cbConsultorio.addItem(consultorio);
				}
			}

			cbConsultorio.setSelectedIndex(-1);

			if (cbConsultorio.getItemCount() == 0) {
				Mensajes.informar(this, "El medico seleccionado no tiene consultorios con turnos disponibles.");
			}

		} catch (Exception e) {
			Mensajes.error(this, "Error al cargar consultorios: " + e.getMessage());
		}
	}


    // CARGAR FECHAS DISPONIBLES
    private void cargarFechas() {
        cbFecha.removeAllItems();
        limpiarTurnos();

        Consultorio consultorio = (Consultorio) cbConsultorio.getSelectedItem();

        if (medicoSeleccionado == null || consultorio == null) {
            return;
        }

        try {
            int idActual = cita == null ? -1 : cita.getTurno().getIdTurno();

            List<LocalDate> fechas = TurnoDAO.listarFechasDisponibles(
                    medicoSeleccionado, consultorio, idActual);

            for (LocalDate fecha : fechas) {
                cbFecha.addItem(fecha);
            }

            cbFecha.setSelectedIndex(-1);

            if (fechas.isEmpty()) {
                Mensajes.informar(this,
                        "El medico no tiene fechas disponibles en este consultorio.\n"
                        + "Seleccione otro consultorio.");
            }

        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar fechas: " + e.getMessage());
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
        LocalDate fecha = (LocalDate) cbFecha.getSelectedItem();

        if (medicoSeleccionado == null || consultorio == null || fecha == null) {
            if (mostrarMensajes) {
                Mensajes.advertencia(this, "Seleccione medico, consultorio y fecha disponible");
            }
            return;
        }

        try {
            int idActual = cita == null ? -1 : cita.getTurno().getIdTurno();

            List<Turno> turnos = TurnoDAO.listarTurnos(
                    medicoSeleccionado, consultorio, fecha, idActual);

            for (Turno turno : turnos) {
                boolean actual = turno.getIdTurno() == idActual;

                if (actual || !fecha.atTime(turno.getHoraInicio())
                        .isBefore(LocalDateTime.now())) {
                    cbTurno.addItem(turno);
                }
            }

            if (cbTurno.getItemCount() == 0) {
                if (mostrarMensajes) {
                    Mensajes.advertencia(this, "No hay turnos disponibles para esta fecha");
                }
                return;
            }

            cbTurno.setSelectedIndex(-1);
            idMedicoBuscado = medicoSeleccionado.getIdMedico();
            idConsultorioBuscado = consultorio.getIdConsultorio();
            fechaBuscada = fecha;

        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar turnos: " + e.getMessage());
        }
    }

	// CARGAR DATOS AL EDITAR CITA
	private void cargarDatos() {
		pacienteSeleccionado = cita.getPaciente();
		txtPaciente.setText(pacienteSeleccionado.getNombreCompleto());

		medicoSeleccionado = cita.getMedico();
		txtMedico.setText(medicoSeleccionado.getNombreCompleto());
		cbEstado.setSelectedItem(cita.getEstado());

		// CARGAR CONSULTORIOS DEL MEDICO
		cargarConsultorios();

		// SELECCIONAR CONSULTORIO DE LA CITA
		for (int i = 0; i < cbConsultorio.getItemCount(); i++) {
			Consultorio c = cbConsultorio.getItemAt(i);

			if (c.getIdConsultorio() == cita.getConsultorio().getIdConsultorio()) {
				cbConsultorio.setSelectedIndex(i);
				break;
			}
		}

		// CARGAR FECHAS DISPONIBLES
		cargarFechas();

		// SELECCIONAR FECHA DE LA CITA
		for (int i = 0; i < cbFecha.getItemCount(); i++) {
			if (cbFecha.getItemAt(i).equals(cita.getFecha())) {
				cbFecha.setSelectedIndex(i);
				break;
			}
		}

		// CARGAR TURNOS
		cargarTurnos(false);

		// SELECCIONAR TURNO DE LA CITA
		for (int i = 0; i < cbTurno.getItemCount(); i++) {
			if (cbTurno.getItemAt(i).getIdTurno() == cita.getTurno().getIdTurno()) {
				cbTurno.setSelectedIndex(i);
				break;
			}
		}
	}

	// GUARDAR CITA
    private void guardar() {
        Consultorio consultorio = (Consultorio) cbConsultorio.getSelectedItem();
        LocalDate fecha = (LocalDate) cbFecha.getSelectedItem();
        Turno turno = (Turno) cbTurno.getSelectedItem();

        if (pacienteSeleccionado == null || medicoSeleccionado == null) {
            Mensajes.advertencia(this, "Seleccione paciente y medico");
            return;
        }

        if (consultorio == null || fecha == null || turno == null
                || fechaBuscada == null
                || medicoSeleccionado.getIdMedico() != idMedicoBuscado
                || consultorio.getIdConsultorio() != idConsultorioBuscado
                || !fecha.equals(fechaBuscada)) {

            Mensajes.advertencia(this, "Busque y seleccione un turno disponible");
            return;
        }

        boolean mismoTurno = cita != null
                && turno.getIdTurno() == cita.getTurno().getIdTurno();

        if (!medicoSeleccionado.isActivo() && !mismoTurno) {
            Mensajes.advertencia(this, "El medico seleccionado esta inactivo");
            return;
        }

        if (!mismoTurno && fecha.atTime(turno.getHoraInicio())
                .isBefore(LocalDateTime.now())) {

            Mensajes.advertencia(this, "El turno seleccionado ya paso");
            return;
        }

        try {
            if (Cita.tieneCita(CitaDAO.listar(), turno,
                    cita == null ? 0 : cita.getIdCita())) {

                Mensajes.advertencia(this,
                        "El medico ya tiene una cita en ese horario");
                return;
            }

            Cita datos = new Cita(
                    pacienteSeleccionado, turno,
                    (String) cbEstado.getSelectedItem());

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
