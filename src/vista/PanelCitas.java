package vista;

import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.table.TableCellRenderer;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import dao.CitaDAO;
import dao.PacienteDAO;
import dao.MedicoDao;
import dao.ConsultorioDAO;
import modelo.*;
import util.Iconos;
import util.Tablas;
import util.Mensajes;
import util.Placeholder;
import interfaces.Reporteable;

public class PanelCitas extends JPanel {
    private static final long serialVersionUID = 1L;
    private DefaultTableModel modeloPacientes, modeloCitas;
    private JTable tablaPacientes, tablaCitas;
    private List<Cita> citas = new ArrayList<>();
    private List<Paciente> pacientes = new ArrayList<>();
    private List<Medico> medicos = new ArrayList<>();
    private JTextField txtBuscar = new Placeholder(20, "Buscar DNI o paciente...");
    private JComboBox<Consultorio> cbConsultorio = new JComboBox<>();
    private JComboBox<String> cbEstado = new JComboBox<>(
            new String[]{"TODOS", "PROGRAMADA", "CONFIRMADA", "ATENDIDA", "CANCELADA", "NO ASISTIO"});
    private int mes = LocalDate.now().getMonthValue();
    private int anio = LocalDate.now().getYear();
    private JLabel lblMes = new JLabel("", SwingConstants.CENTER);
    private boolean cargandoFiltros = false;

    public PanelCitas() {
        setLayout(new BorderLayout(10, 15));
        setBackground(new Color(245, 248, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        // TITULO
        JLabel titulo = new JLabel("GESTION DE CITAS");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(new Color(25, 70, 100));
        // FILTROS CONSULTORIO Y ESTADO
        JPanel filaFiltros = new JPanel(new GridLayout(1, 2, 20, 0));
        filaFiltros.setOpaque(false);
        JPanel panelConsultorio = new JPanel(new BorderLayout(10, 0));
        panelConsultorio.setOpaque(false);
        panelConsultorio.add(new JLabel("Consultorio:"), BorderLayout.WEST);
        panelConsultorio.add(cbConsultorio, BorderLayout.CENTER);
        JPanel panelEstado = new JPanel(new BorderLayout(10, 0));
        panelEstado.setOpaque(false);
        panelEstado.add(new JLabel("Estado:"), BorderLayout.WEST);
        panelEstado.add(cbEstado, BorderLayout.CENTER);
        filaFiltros.add(panelConsultorio);
        filaFiltros.add(panelEstado);
        cbConsultorio.setRenderer((lista, valor, i, sel, foco) -> {
            JLabel lbl = (JLabel) new DefaultListCellRenderer().getListCellRendererComponent(lista, valor, i, sel,
                    foco);
            lbl.setText(valor == null ? "TODOS" : valor.getNombre() + " - " + valor.getDistrito());
            return lbl;
        });
        // BOTON AGREGAR
        JButton btnAgregar = new JButton("Agregar", Iconos.cargar("plus"));
        JButton btnRecargar = new JButton("", Iconos.cargar("refresh-cw"));

        btnAgregar.setPreferredSize(new Dimension(110, 28));
        btnRecargar.setPreferredSize(new Dimension(42, 28));
        // PANEL SUPERIOR
        JPanel superior = new JPanel(new BorderLayout(10, 15));
        superior.setOpaque(false);
        superior.add(titulo, BorderLayout.NORTH);
        superior.add(filaFiltros, BorderLayout.CENTER);
        add(superior, BorderLayout.NORTH);
        // TABLA PACIENTES
        modeloPacientes = new DefaultTableModel(new String[]{"DNI", "Nombre completo"}, 0) {
            private static final long serialVersionUID = 1L;

            public boolean isCellEditable(int f, int c) {
                return false;
            }
        };
        tablaPacientes = new JTable(modeloPacientes);
        tablaPacientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tablas.configurar(tablaPacientes, new int[]{95, 220});
        txtBuscar.setPreferredSize(new Dimension(280, 28));
        JPanel superiorPacientes = new JPanel(new BorderLayout());
        superiorPacientes.setOpaque(false);
        superiorPacientes.add(txtBuscar, BorderLayout.CENTER);
        JPanel panelPacientes = new JPanel(new BorderLayout(5, 10));
        panelPacientes.setBackground(getBackground());
        panelPacientes.add(superiorPacientes, BorderLayout.NORTH);
        panelPacientes.add(new JScrollPane(tablaPacientes), BorderLayout.CENTER);
        // TABLA CITAS
        modeloCitas = new DefaultTableModel(
                new String[]{"ID", "Medico", "Fecha", "Hora", "Consultorio", "Estado", ""}, 0) {
            private static final long serialVersionUID = 1L;

            public boolean isCellEditable(int f, int c) {
                return false;
            }
        };
        tablaCitas = new JTable(modeloCitas);
        tablaCitas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tablas.configurar(tablaCitas, new int[]{15, 150, 100, 50, 135, 105, 100});
        tablaCitas.setRowHeight(34);
        tablaCitas.getColumnModel().getColumn(6).setCellRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila,
                    int columna) {
                JPanel panel = crearAcciones(t.convertRowIndexToModel(fila));
                panel.setBackground(sel ? t.getSelectionBackground() : t.getBackground());
                return panel;
            }
        });
        tablaCitas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tablaCitas.rowAtPoint(e.getPoint());
                int columna = tablaCitas.columnAtPoint(e.getPoint());
                if (fila < 0 || columna != 6)
                    return;
                int modeloFila = tablaCitas.convertRowIndexToModel(fila);
                JPanel panel = crearAcciones(modeloFila);
                Rectangle celda = tablaCitas.getCellRect(fila, columna, false);
                panel.setSize(celda.width, celda.height);
                panel.doLayout();
                Point punto = new Point(e.getX() - celda.x, e.getY() - celda.y);
                for (Component comp : panel.getComponents()) {
                    if (comp instanceof JButton boton && comp.getBounds().contains(punto)) {
                        tablaCitas.setRowSelectionInterval(fila, fila);
                        boton.doClick();
                        break;
                    }
                }
            }
        });
        // NAVEGACION POR MES Y AÑO
        JButton btnAnterior = new JButton(Iconos.cargar("chevron-left"));
        JButton btnSiguiente = new JButton(Iconos.cargar("chevron-right"));
        btnAnterior.setPreferredSize(new Dimension(42, 28));
        btnSiguiente.setPreferredSize(new Dimension(42, 28));
        lblMes.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblMes.setPreferredSize(new Dimension(175, 28));
        actualizarMes();
        JPanel filaMes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaMes.setOpaque(false);
        filaMes.add(btnAnterior);
        filaMes.add(lblMes);
        filaMes.add(btnSiguiente);
        JPanel panelCitas = new JPanel(new BorderLayout(5, 10));
        panelCitas.setBackground(getBackground());
        JPanel barraMes = new JPanel(new BorderLayout());
        barraMes.setOpaque(false);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.add(btnAgregar);
        botones.add(btnRecargar);

        barraMes.add(filaMes, BorderLayout.WEST);
        barraMes.add(botones, BorderLayout.EAST);
        panelCitas.add(barraMes, BorderLayout.NORTH);
        panelCitas.add(new JScrollPane(tablaCitas), BorderLayout.CENTER);
        // DIVIDIR LAS TABLAS
        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelPacientes, panelCitas);
        division.setBackground(getBackground());
        division.setResizeWeight(0.28);
        division.setDividerLocation(300);
        division.setContinuousLayout(true);
        division.setBorder(null);
        panelPacientes.setMinimumSize(new Dimension(220, 200));
        panelCitas.setMinimumSize(new Dimension(570, 200));
        add(division, BorderLayout.CENTER);
        // EVENTOS
        tablaPacientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                mostrarCitas();
        });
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
        btnAnterior.addActionListener(e -> cambiarMes(-1));
        btnSiguiente.addActionListener(e -> cambiarMes(1));
        cbConsultorio.addActionListener(e -> mostrarCitas());
        cbEstado.addActionListener(e -> mostrarCitas());
        btnAgregar.addActionListener(e -> agregarCita());
        btnRecargar.addActionListener(e -> cargarCitas());
        cargarConsultorios();
        cargarCitas();
    }

    // CAMBIAR MES
    private void cambiarMes(int cambio) {
        LocalDate fecha = LocalDate.of(anio, mes, 1).plusMonths(cambio);
        mes = fecha.getMonthValue();
        anio = fecha.getYear();
        actualizarMes();
        mostrarCitas();
    }

    // MOSTRAR MES Y AÑO
    private void actualizarMes() {
        String[] meses = {"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre",
                "Octubre", "Noviembre", "Diciembre"};
        lblMes.setText(meses[mes - 1] + " " + anio);
    }

    // CARGAR CITAS Y PACIENTES
    private void cargarCitas() {
        try {
            Paciente actual = obtenerPacienteSeleccionado();
            int idPaciente = actual == null ? -1 : actual.getIdPaciente();
            citas = CitaDAO.listar();
            pacientes = PacienteDAO.listar();
            medicos = MedicoDao.listar();
            mostrarPacientes();
            if (idPaciente != -1) {
                for (int i = 0; i < tablaPacientes.getRowCount(); i++) {
                    Paciente p = buscarPaciente(tablaPacientes.getValueAt(i, 0).toString());
                    if (p != null && p.getIdPaciente() == idPaciente) {
                        tablaPacientes.setRowSelectionInterval(i, i);
                        break;
                    }
                }
            }
            mostrarCitas();
        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar citas: " + e.getMessage());
        }
    }

    // CARGAR CONSULTORIOS
    private void cargarConsultorios() {
        try {
            cargandoFiltros = true;
            cbConsultorio.removeAllItems();
            cbConsultorio.addItem(null);
            for (Consultorio c : ConsultorioDAO.listarConsultorios())
                cbConsultorio.addItem(c);
            cbConsultorio.setSelectedIndex(0);
        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar consultorios: " + e.getMessage());
        } finally {
            cargandoFiltros = false;
        }
    }

    // MOSTRAR PACIENTES
    private void mostrarPacientes() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        String dni = tablaPacientes.getSelectedRow() == -1
                ? null
                : tablaPacientes.getValueAt(tablaPacientes.getSelectedRow(), 0).toString();
        modeloPacientes.setRowCount(0);
        for (Paciente p : pacientes) {
            if (p.getDni().contains(texto) || p.getNombreCompleto().toLowerCase().contains(texto)) {
                modeloPacientes.addRow(new Object[]{p.getDni(), p.getNombreCompleto()});
            }
        }
        int fila = -1;
        for (int i = 0; i < tablaPacientes.getRowCount(); i++) {
            if (tablaPacientes.getValueAt(i, 0).equals(dni)) {
                fila = i;
                break;
            }
        }
        if (fila == -1 && tablaPacientes.getRowCount() > 0)
            fila = 0;
        if (fila != -1)
            tablaPacientes.setRowSelectionInterval(fila, fila);
        else
            mostrarCitas();
    }

    // BUSCAR PACIENTE POR DNI
    private Paciente buscarPaciente(String dni) {
        for (Paciente p : pacientes)
            if (p.getDni().equals(dni))
                return p;
        return null;
    }

    // OBTENER PACIENTE SELECCIONADO
    private Paciente obtenerPacienteSeleccionado() {
        int fila = tablaPacientes.getSelectedRow();
        if (fila == -1)
            return null;
        return buscarPaciente(tablaPacientes.getValueAt(fila, 0).toString());
    }

    // MOSTRAR CITAS FILTRADAS
    private void mostrarCitas() {
        if (cargandoFiltros)
            return;
        modeloCitas.setRowCount(0);
        Paciente paciente = obtenerPacienteSeleccionado();
        if (paciente == null)
            return;
        Consultorio consultorio = (Consultorio) cbConsultorio.getSelectedItem();
        String estado = (String) cbEstado.getSelectedItem();
        for (Cita c : Cita.filtrarPorEstado(citas, estado)) {
            if (c.getPaciente().getIdPaciente() != paciente.getIdPaciente())
                continue;
            if (c.getFecha().getMonthValue() != mes || c.getFecha().getYear() != anio)
                continue;
            if (consultorio != null && c.getConsultorio().getIdConsultorio() != consultorio.getIdConsultorio())
                continue;
            modeloCitas.addRow(new Object[]{c.getIdCita(), c.getMedico().getNombreCompleto(), c.getFecha(),
                    c.getHora(), c.getConsultorio().getNombre(), c.getEstado(), ""});
        }
    }

    // OBTENER CITA SELECCIONADA
    private Cita obtenerCitaSeleccionada() {
        int fila = tablaCitas.getSelectedRow();
        if (fila == -1)
            return null;
        int id = (int) tablaCitas.getValueAt(fila, 0);
        for (Cita c : citas)
            if (c.getIdCita() == id)
                return c;
        return null;
    }

    // ABRIR FORMULARIO
    private void abrirFormulario(Cita cita) {
        FormularioCita formulario = new FormularioCita(SwingUtilities.getWindowAncestor(this), cita, pacientes, medicos);
        formulario.setVisible(true);
        if (formulario.isGuardado())
            cargarCitas();
    }

	// AGREGAR CITA
	private void agregarCita() {
		Paciente paciente = obtenerPacienteSeleccionado();

		if (paciente == null) {
			Mensajes.advertencia(this, "Seleccione un paciente");
			return;
		}

		FormularioCita formulario = new FormularioCita(SwingUtilities.getWindowAncestor(this), null, pacientes, medicos);

		formulario.seleccionarPaciente(paciente);
		formulario.setVisible(true);

		if (formulario.isGuardado())
			cargarCitas();
	}

    // EDITAR CITA
    private void editarCita() {
        Cita cita = obtenerCitaSeleccionada();
        if (cita == null) {
            Mensajes.advertencia(this, "Seleccione una cita para editar");
            return;
        }
        if (!cita.getEstado().equals("PROGRAMADA") && !cita.getEstado().equals("CONFIRMADA")) {
            Mensajes.advertencia(this, "Esta cita no se puede editar");
            return;
        }
        abrirFormulario(cita);
    }

    // PEDIR MOTIVO DE CANCELACION
    private String pedirMotivoCancelacion() {
        JTextArea txtMotivo = new JTextArea(6, 30);
        txtMotivo.setLineWrap(true);
        txtMotivo.setWrapStyleWord(true);
        txtMotivo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(txtMotivo);
        scroll.setPreferredSize(new Dimension(400, 150));
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(new JLabel("Motivo de cancelacion:"), BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        int opcion = JOptionPane.showConfirmDialog(this, panel, "Cancelar cita", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (opcion != JOptionPane.OK_OPTION)
            return null;
        String motivo = txtMotivo.getText().trim();
        if (motivo.isEmpty()) {
            Mensajes.advertencia(this, "Ingrese el motivo de cancelacion");
            return null;
        }
        if (motivo.length() > 500) {
            Mensajes.advertencia(this, "El motivo no puede superar 500 caracteres");
            return null;
        }
        return motivo;
    }

    // CANCELAR CITA
    private void cancelarCita() {
        Cita cita = obtenerCitaSeleccionada();
        if (cita == null) {
            Mensajes.advertencia(this, "Seleccione una cita para cancelar");
            return;
        }
        if (!cita.getEstado().equals("PROGRAMADA") && !cita.getEstado().equals("CONFIRMADA")) {
            Mensajes.advertencia(this, "Solo se pueden cancelar citas programadas o confirmadas");
            return;
        }
        String motivo = pedirMotivoCancelacion();
        if (motivo == null)
            return;
        try {
            CitaDAO.cancelar(cita.getIdCita(), motivo);
            Mensajes.exito(this, "Cita cancelada correctamente");
            cargarCitas();
        } catch (Exception e) {
            Mensajes.error(this, "Error al cancelar cita: " + e.getMessage());
        }
    }

    // VER MOTIVO DE CANCELACION
    private void verMotivo() {
        Cita cita = obtenerCitaSeleccionada();
        if (cita == null) {
            Mensajes.advertencia(this, "Seleccione una cita");
            return;
        }
        if (!cita.getEstado().equals("CANCELADA")) {
            Mensajes.advertencia(this, "La cita no esta cancelada");
            return;
        }
        try {
            String motivo = CitaDAO.obtenerMotivo(cita.getIdCita());
            JTextArea txtMotivo = new JTextArea(motivo == null ? "" : motivo, 6, 30);
            txtMotivo.setEditable(false);
            txtMotivo.setLineWrap(true);
            txtMotivo.setWrapStyleWord(true);
            txtMotivo.setCaretPosition(0);
            JScrollPane scroll = new JScrollPane(txtMotivo);
            scroll.setPreferredSize(new Dimension(400, 150));
            JOptionPane.showMessageDialog(this, scroll, "Motivo de cancelacion", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            Mensajes.error(this, "Error al consultar motivo: " + e.getMessage());
        }
    }

    // REGISTRAR ATENCION DE CITA
    private void atenderCita() {
        Cita cita = obtenerCitaSeleccionada();
        if (cita == null) {
            Mensajes.advertencia(this, "Seleccione una cita");
            return;
        }
        if (!cita.getEstado().equals("PROGRAMADA") && !cita.getEstado().equals("CONFIRMADA")) {
            Mensajes.advertencia(this, "La cita debe estar PROGRAMADA o CONFIRMADA");
            return;
        }
        FormularioAtencion formulario = new FormularioAtencion(SwingUtilities.getWindowAncestor(this), cita);
        formulario.setVisible(true);
        if (formulario.isGuardado())
            cargarCitas();
    }

	// BOTONES SEGUN EL ESTADO DE LA CITA
	private JPanel crearAcciones(int fila) {
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 2));
		panel.setOpaque(true);

		int id = (int) modeloCitas.getValueAt(fila, 0);
		Cita cita = null;

		for (Cita c : citas) {
			if (c.getIdCita() == id) {
				cita = c;
				break;
			}
		}

		if (cita == null)
			return panel;

		String estado = cita.getEstado();

		if (estado.equals("PROGRAMADA") || estado.equals("CONFIRMADA")) {

			LocalDateTime ahora = LocalDateTime.now();
			LocalDateTime inicioCita = LocalDateTime.of(cita.getFecha(), cita.getHora());
			LocalDateTime finCita = LocalDateTime.of(cita.getFecha(), cita.getTurno().getHoraFin());

			// EDITAR
			botonAccion(panel, "pencil", "Editar", () -> editarCita());

			// ATENDER: DESDE LA HORA DE INICIO
			if (!ahora.isBefore(inicioCita)) {
				botonAccion(panel, "stethoscope", "Atender", () -> atenderCita());
			}

			// CANCELAR: ANTES DE FINALIZAR LA CITA
			if (ahora.isBefore(finCita)) {
				botonAccion(panel, "circle-x", "Cancelar", () -> cancelarCita());
			}

			// NO ASISTIO: CUANDO FINALIZA LA CITA
			if (!ahora.isBefore(finCita)) {
				botonAccion(panel, "user-x", "No asistio", () -> marcarNoAsistio());
			}

		} else if (estado.equals("CANCELADA")) {
			botonAccion(panel, "eye", "Ver motivo", () -> verMotivo());

		} else if (estado.equals("ATENDIDA")) {
			botonAccion(panel, "eye", "Ver atencion", () -> verAtencion());
		}

		return panel;
	}

    private void botonAccion(JPanel panel, String icono, String ayuda, Runnable accion) {
        JButton b = new JButton(Iconos.cargar(icono));
        b.setPreferredSize(new Dimension(32, 27));
        b.setToolTipText(ayuda);
        b.addActionListener(e -> accion.run());
        panel.add(b);
    }

    private void marcarNoAsistio() {
        Cita cita = obtenerCitaSeleccionada();
        if (cita == null)
            return;
        if (LocalDateTime.of(cita.getFecha(), cita.getTurno().getHoraFin()).isAfter(LocalDateTime.now())) {
            Mensajes.advertencia(this, "El turno todavia no ha terminado");
            return;
        }
        if (!Mensajes.confirmar(this, "¿Marcar esta cita como NO ASISTIO?"))
            return;
        try {
            CitaDAO.marcarNoAsistio(cita.getIdCita());
            cargarCitas();
        } catch (Exception e) {
            Mensajes.error(this, "Error: " + e.getMessage());
        }
    }

	private void verAtencion() {
		Cita cita = obtenerCitaSeleccionada();
		if (cita == null)
			return;
		try {
			modelo.Atencion a = dao.AtencionDAO.obtenerPorCita(cita);
			if (a == null) {
				Mensajes.advertencia(this, "No existe atencion registrada");
				return;
			}
			Reporteable reporteable = a;
			StringBuilder texto = new StringBuilder(reporteable.generarReporte());

			texto.append("\n\nDiagnosticos:");
			for (modelo.Diagnostico d : dao.DiagnosticoDAO.listarPorAtencion(a.getIdAtencion()))
				texto.append("\n- ").append(d.getDescripcion());
			// RF-34: receta de la atencion
			texto.append("\n\nReceta medica:");
			List<String> medicamentos = dao.RecetaDAO.listarPorAtencion(a.getIdAtencion());
			if (medicamentos.isEmpty()) {
				texto.append("\n- Sin receta");
			} else {
				for (String linea : medicamentos)
					texto.append("\n- ").append(linea);
			}
			JTextArea area = new JTextArea(texto.toString());
			area.setEditable(false);
			area.setFont(new Font("Monospaced", Font.PLAIN, 13));
			area.setMargin(new Insets(15, 15, 15, 15));
			area.setLineWrap(true);
			area.setWrapStyleWord(true);
			area.setCaretPosition(0);

			JScrollPane scroll = new JScrollPane(area);
			scroll.setPreferredSize(new Dimension(400, 350));

			Mensajes.reporte(this, scroll, "Atencion medica");
		} catch (Exception e) {
			Mensajes.error(this, "Error al consultar: " + e.getMessage());
		}
	}

}
