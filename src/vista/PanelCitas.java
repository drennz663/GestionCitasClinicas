
package vista;

import java.awt.*;
import java.time.LocalDate;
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

public class PanelCitas extends JPanel {

    private static final long serialVersionUID = 1L;
    private DefaultTableModel modeloPacientes, modeloCitas;
    private JTable tablaPacientes, tablaCitas;
    private List<Cita> citas = new ArrayList<>();
    private List<Paciente> pacientes = new ArrayList<>();
    private List<Medico> medicos = new ArrayList<>();

    private JTextField txtBuscar = new Placeholder(20, "Buscar DNI o paciente...");
    private JComboBox<Consultorio> cbConsultorio = new JComboBox<>();
    private JComboBox<String> cbEstado = new JComboBox<>(new String[]{
        "TODOS", "PROGRAMADA", "CONFIRMADA", "ATENDIDA", "CANCELADA", "NO ASISTIO"
    });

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
            JLabel lbl = (JLabel) new DefaultListCellRenderer().getListCellRendererComponent(lista, valor, i, sel, foco);
            lbl.setText(valor == null ? "TODOS" : valor.getNombre() + " - " + valor.getDistrito());
            return lbl;
        });

        // BOTONES
        JButton btnAgregar = new JButton("Agregar", Iconos.cargar("plus"));
        JButton btnEditar = new JButton("Editar", Iconos.cargar("pencil"));
        JButton btnCancelar = new JButton("Cancelar Cita", Iconos.cargar("x"));
        JButton btnVerMotivo = new JButton("Ver motivo");

        btnAgregar.setPreferredSize(new Dimension(110, 28));
        btnEditar.setPreferredSize(new Dimension(100, 28));
        btnCancelar.setPreferredSize(new Dimension(135, 28));
        btnVerMotivo.setPreferredSize(new Dimension(110, 28));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.add(btnAgregar);
        botones.add(btnEditar);
        botones.add(btnCancelar);
        botones.add(btnVerMotivo);

        // PANEL SUPERIOR
        JPanel controles = new JPanel(new GridLayout(2, 1, 0, 12));
        controles.setOpaque(false);
        controles.add(filaFiltros);
        controles.add(botones);

        JPanel superior = new JPanel(new BorderLayout(10, 15));
        superior.setOpaque(false);
        superior.add(titulo, BorderLayout.NORTH);
        superior.add(controles, BorderLayout.CENTER);
        add(superior, BorderLayout.NORTH);

        // TABLA PACIENTES
        modeloPacientes = new DefaultTableModel(new String[]{"DNI", "Nombre completo"}, 0) {
            private static final long serialVersionUID = 1L;
            public boolean isCellEditable(int f, int c) { return false; }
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
            new String[]{"ID", "Medico", "Fecha", "Hora", "Consultorio", "Estado"}, 0
        ) {
            private static final long serialVersionUID = 1L;
            public boolean isCellEditable(int f, int c) { return false; }
        };

        tablaCitas = new JTable(modeloCitas);
        tablaCitas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tablas.configurar(tablaCitas, new int[]{50, 170, 110, 80, 145, 110});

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
        panelCitas.add(filaMes, BorderLayout.NORTH);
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
            if (!e.getValueIsAdjusting()) mostrarCitas();
        });

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { mostrarPacientes(); }
            public void removeUpdate(DocumentEvent e) { mostrarPacientes(); }
            public void changedUpdate(DocumentEvent e) { mostrarPacientes(); }
        });

        btnAnterior.addActionListener(e -> cambiarMes(-1));
        btnSiguiente.addActionListener(e -> cambiarMes(1));
        cbConsultorio.addActionListener(e -> mostrarCitas());
        cbEstado.addActionListener(e -> mostrarCitas());

        btnAgregar.addActionListener(e -> agregarCita());
        btnEditar.addActionListener(e -> editarCita());
        btnCancelar.addActionListener(e -> cancelarCita());
        btnVerMotivo.addActionListener(e -> verMotivo());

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
        String[] meses = {"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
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
            for (Consultorio c : ConsultorioDAO.listarConsultorios()) cbConsultorio.addItem(c);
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
        String dni = tablaPacientes.getSelectedRow() == -1 ? null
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

        if (fila == -1 && tablaPacientes.getRowCount() > 0) fila = 0;
        if (fila != -1) tablaPacientes.setRowSelectionInterval(fila, fila);
        else mostrarCitas();
    }

    // BUSCAR PACIENTE POR DNI
    private Paciente buscarPaciente(String dni) {
        for (Paciente p : pacientes) if (p.getDni().equals(dni)) return p;
        return null;
    }

    // OBTENER PACIENTE SELECCIONADO
    private Paciente obtenerPacienteSeleccionado() {
        int fila = tablaPacientes.getSelectedRow();
        if (fila == -1) return null;
        return buscarPaciente(tablaPacientes.getValueAt(fila, 0).toString());
    }

    // MOSTRAR CITAS FILTRADAS
    private void mostrarCitas() {
        if (cargandoFiltros) return;
        modeloCitas.setRowCount(0);

        Paciente paciente = obtenerPacienteSeleccionado();
        if (paciente == null) return;

        Consultorio consultorio = (Consultorio) cbConsultorio.getSelectedItem();
        String estado = (String) cbEstado.getSelectedItem();

        for (Cita c : Cita.filtrarPorEstado(citas, estado)) {
            if (c.getPaciente().getIdPaciente() != paciente.getIdPaciente()) continue;
            if (c.getFecha().getMonthValue() != mes || c.getFecha().getYear() != anio) continue;
            if (consultorio != null && c.getConsultorio().getIdConsultorio() != consultorio.getIdConsultorio()) continue;

            modeloCitas.addRow(new Object[]{
                c.getIdCita(), c.getMedico().getNombreCompleto(),
                c.getFecha(), c.getHora(), c.getConsultorio().getNombre(), c.getEstado()
            });
        }
    }

    // OBTENER CITA SELECCIONADA
    private Cita obtenerCitaSeleccionada() {
        int fila = tablaCitas.getSelectedRow();
        if (fila == -1) return null;
        int id = (int) tablaCitas.getValueAt(fila, 0);
        for (Cita c : citas) if (c.getIdCita() == id) return c;
        return null;
    }

    // ABRIR FORMULARIO
    private void abrirFormulario(Cita cita) {
        FormularioCita formulario = new FormularioCita(SwingUtilities.getWindowAncestor(this), cita, pacientes, medicos);
        formulario.setVisible(true);
        if (formulario.isGuardado()) cargarCitas();
    }

    // AGREGAR CITA
    private void agregarCita() {
        abrirFormulario(null);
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

        int opcion = JOptionPane.showConfirmDialog(this, panel, "Cancelar cita",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion != JOptionPane.OK_OPTION) return null;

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
        if (motivo == null) return;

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
}
