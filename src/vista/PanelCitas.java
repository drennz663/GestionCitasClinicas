
package vista;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import dao.CitaDAO;
import dao.PacienteDAO;
import dao.MedicoDao;
import modelo.Cita;
import modelo.Paciente;
import modelo.Medico;
import modelo.Consultorio;
import util.Iconos;
import util.Tablas;
import util.Mensajes;
import util.Placeholder;
import dao.ConsultorioDAO;

public class PanelCitas extends JPanel {

    private static final long serialVersionUID = 1L;
    private DefaultTableModel modelo;
    private JTable tabla;
    private List<Cita> citas = new ArrayList<>();
    private List<Paciente> pacientes = new ArrayList<>();
    private List<Medico> medicos = new ArrayList<>();

    private JTextField txtBuscar = new Placeholder(25, "Buscar por DNI, paciente o medico...");
    private JTextField txtDesde = new Placeholder(10, "AAAA-MM-DD");
    private JTextField txtHasta = new Placeholder(10, "AAAA-MM-DD");
    private JComboBox<Consultorio> cbConsultorio = new JComboBox<>();
    private JComboBox<String> cbEstado = new JComboBox<>(
        new String[]{"TODOS", "PROGRAMADA", "CONFIRMADA", "ATENDIDA", "CANCELADA", "NO ASISTIO"}
    );
    private boolean cargandoFiltros = false;

    public PanelCitas() {
        setLayout(new BorderLayout(10, 15));
        setBackground(new Color(245, 248, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // TITULO
        JLabel titulo = new JLabel("GESTION DE CITAS");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(new Color(25, 70, 100));

        // BOTONES
        JButton btnAgregar = new JButton("Agregar", Iconos.cargar("plus"));
        JButton btnEditar = new JButton("Editar", Iconos.cargar("pencil"));
        JButton btnCancelar = new JButton("Cancelar Cita", Iconos.cargar("x"));
        JButton btnVerMotivo = new JButton("Ver motivo");
        JButton btnRecargar = new JButton(Iconos.cargar("refresh-cw"));
        JButton btnLimpiar = new JButton("Limpiar");

        btnAgregar.setPreferredSize(new Dimension(110, 28));
        btnEditar.setPreferredSize(new Dimension(100, 28));
        btnCancelar.setPreferredSize(new Dimension(135, 28));
        btnVerMotivo.setPreferredSize(new Dimension(110, 28));
        btnRecargar.setPreferredSize(new Dimension(42, 28));
        btnRecargar.setToolTipText("Recargar citas");

        // PRIMERA FILA: CONSULTORIO Y ESTADO
        JPanel fila1 = new JPanel(new GridLayout(1, 2, 20, 0));
        fila1.setOpaque(false);

        JPanel panelConsultorio = new JPanel(new BorderLayout(10, 0));
        panelConsultorio.setOpaque(false);
        panelConsultorio.add(new JLabel("Consultorio:"), BorderLayout.WEST);
        panelConsultorio.add(cbConsultorio, BorderLayout.CENTER);

        JPanel panelEstado = new JPanel(new BorderLayout(10, 0));
        panelEstado.setOpaque(false);
        panelEstado.add(new JLabel("Estado:"), BorderLayout.WEST);
        panelEstado.add(cbEstado, BorderLayout.CENTER);

        fila1.add(panelConsultorio);
        fila1.add(panelEstado);

        cbConsultorio.setRenderer((lista, valor, indice, seleccionado, foco) -> {
            JLabel lbl = (JLabel) new DefaultListCellRenderer()
                .getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
            lbl.setText(valor == null ? "TODOS" : valor.getNombre() + " - " + valor.getDistrito());
            return lbl;
        });

        // SEGUNDA FILA: FECHAS Y LIMPIAR
        JPanel fila2 = new JPanel(new BorderLayout());
        fila2.setOpaque(false);

        JPanel fechas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        fechas.setOpaque(false);
        txtDesde.setPreferredSize(new Dimension(125, 28));
        txtHasta.setPreferredSize(new Dimension(125, 28));
        fechas.add(new JLabel("Desde:"));
        fechas.add(txtDesde);
        fechas.add(new JLabel("Hasta:"));
        fechas.add(txtHasta);

        fila2.add(fechas, BorderLayout.WEST);
        fila2.add(btnLimpiar, BorderLayout.EAST);

        // TERCERA FILA: BUSCADOR Y BOTONES
        JPanel fila3 = new JPanel(new BorderLayout(10, 0));
        fila3.setOpaque(false);
        txtBuscar.setPreferredSize(new Dimension(280, 28));
        txtBuscar.setToolTipText("Buscar por DNI, paciente o medico");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.add(btnAgregar);
        botones.add(btnEditar);
        botones.add(btnCancelar);
        botones.add(btnVerMotivo);
        botones.add(btnRecargar);

        fila3.add(txtBuscar, BorderLayout.WEST);
        fila3.add(botones, BorderLayout.EAST);

        // PANEL SUPERIOR
        JPanel controles = new JPanel(new GridLayout(3, 1, 0, 12));
        controles.setOpaque(false);
        controles.add(fila1);
        controles.add(fila2);
        controles.add(fila3);

        JPanel superior = new JPanel(new BorderLayout(10, 15));
        superior.setOpaque(false);
        superior.add(titulo, BorderLayout.NORTH);
        superior.add(controles, BorderLayout.CENTER);
        add(superior, BorderLayout.NORTH);

        // TABLA
        String[] columnas = {"ID", "Paciente", "Medico", "Fecha", "Hora", "Consultorio", "Estado"};

        modelo = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        Tablas.configurar(tabla, new int[]{50, 180, 180, 110, 90, 140, 120});
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // EVENTOS
        btnAgregar.addActionListener(e -> agregarCita());
        btnEditar.addActionListener(e -> editarCita());
        btnCancelar.addActionListener(e -> cancelarCita());
        btnVerMotivo.addActionListener(e -> verMotivo());
        btnRecargar.addActionListener(e -> cargarCitas());

        btnLimpiar.addActionListener(e -> {
            cargandoFiltros = true;
            txtBuscar.setText("");
            txtDesde.setText("");
            txtHasta.setText("");
            cbConsultorio.setSelectedIndex(0);
            cbEstado.setSelectedIndex(0);
            cargandoFiltros = false;
            mostrarCitas();
        });

        DocumentListener filtroTexto = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { mostrarCitas(); }
            public void removeUpdate(DocumentEvent e) { mostrarCitas(); }
            public void changedUpdate(DocumentEvent e) { mostrarCitas(); }
        };

        txtBuscar.getDocument().addDocumentListener(filtroTexto);
        txtDesde.getDocument().addDocumentListener(filtroTexto);
        txtHasta.getDocument().addDocumentListener(filtroTexto);

        cbConsultorio.addActionListener(e -> mostrarCitas());
        cbEstado.addActionListener(e -> mostrarCitas());

        cargarConsultorios();
        cargarCitas();
    }

    // CARGAR CITAS
    private void cargarCitas() {
        try {
            citas = CitaDAO.listar();
            pacientes = PacienteDAO.listar();
            medicos = MedicoDao.listar();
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

            for (Consultorio c : ConsultorioDAO.listarConsultorios()) {
                cbConsultorio.addItem(c);
            }

            cbConsultorio.setSelectedIndex(0);
        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar consultorios: " + e.getMessage());
        } finally {
            cargandoFiltros = false;
        }
    }

    // MOSTRAR CITAS CON FILTROS AUTOMATICOS
    private void mostrarCitas() {
        if (cargandoFiltros) return;

        String texto = txtBuscar.getText().trim().toLowerCase();
        String desde = txtDesde.getText().trim();
        String hasta = txtHasta.getText().trim();
        Consultorio consultorio = (Consultorio) cbConsultorio.getSelectedItem();
        String estado = (String) cbEstado.getSelectedItem();

        LocalDate fechaDesde = null;
        LocalDate fechaHasta = null;

        try {
            if (desde.matches("\\d{4}-\\d{2}-\\d{2}")) {
                fechaDesde = LocalDate.parse(desde);
            }
            if (hasta.matches("\\d{4}-\\d{2}-\\d{2}")) {
                fechaHasta = LocalDate.parse(hasta);
            }
        } catch (DateTimeParseException e) {
            modelo.setRowCount(0);
            return;
        }

        modelo.setRowCount(0);

        if (fechaDesde != null && fechaHasta != null && fechaDesde.isAfter(fechaHasta)) {
            return;
        }
        
        List<Cita> filtradas = Cita.filtrarPorEstado(citas, estado);

        for (Cita c : filtradas) {
            String paciente = c.getPaciente().getNombreCompleto();
            String medico = c.getMedico().getNombreCompleto();

            boolean coincideTexto = paciente.toLowerCase().contains(texto)
                    || medico.toLowerCase().contains(texto)
                    || c.getPaciente().getDni().contains(texto)
                    || c.getMedico().getDni().contains(texto);

            boolean coincideDesde = fechaDesde == null || !c.getFecha().isBefore(fechaDesde);
            boolean coincideHasta = fechaHasta == null || !c.getFecha().isAfter(fechaHasta);

            boolean coincideConsultorio = consultorio == null
                    || c.getConsultorio().getIdConsultorio() == consultorio.getIdConsultorio();

            if (coincideTexto && coincideDesde && coincideHasta && coincideConsultorio) {
                modelo.addRow(new Object[]{
                    c.getIdCita(),
                    paciente,
                    medico,
                    c.getFecha(),
                    c.getHora(),
                    c.getConsultorio().getNombre(),
                    c.getEstado()
                });
            }
        }
    }

    // OBTENER CITA SELECCIONADA
    private Cita obtenerCitaSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) return null;

        int id = (int) tabla.getValueAt(fila, 0);
        for (Cita c : citas) {
            if (c.getIdCita() == id) return c;
        }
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

        int opcion = JOptionPane.showConfirmDialog(
            this, panel, "Cancelar cita",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (opcion == JOptionPane.OK_OPTION) {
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
        return null;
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

            JOptionPane.showMessageDialog(this, scroll, "Motivo de cancelacion",JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            Mensajes.error(this, "Error al consultar motivo: " + e.getMessage());
        }
    }
}
