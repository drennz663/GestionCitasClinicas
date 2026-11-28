
package vista;

import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;

import conexion.Conexion;
import dao.PacienteDAO;
import dao.MedicoDao;
import modelo.Paciente;
import modelo.Medico;
import util.Iconos;
import util.Tablas;
import util.Mensajes;

public class PanelCitas extends JPanel {

    private static final long serialVersionUID = 1L;

    private DefaultTableModel modelo;
    private JTable tabla;
    private TableRowSorter<DefaultTableModel> ordenador;

    private int siguienteId = 1;

    private List<Paciente> pacientes = new ArrayList<>();
    private List<Medico> medicos = new ArrayList<>();
    private List<ConsultorioItem> consultorios = new ArrayList<>();

    // REGISTROS SELECCIONADOS
    private Paciente pacienteSeleccionado;
    private Medico medicoSeleccionado;
    private ConsultorioItem consultorioSeleccionado;

    // BUSCADOR PRINCIPAL
    private JTextField txtBuscar = new JTextField(25);

    public PanelCitas() {

        setLayout(new BorderLayout(10, 15));
        setBackground(new Color(245, 248, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // TITULO
        JLabel titulo = new JLabel("GESTION DE CITAS");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(new Color(25, 70, 100));

        // BUSCADOR
        JPanel buscador = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        buscador.setOpaque(false);
        txtBuscar.setPreferredSize(new Dimension(280, 28));
        txtBuscar.setToolTipText("Buscar por paciente o medico");

        buscador.add(txtBuscar);

        // BOTONES
        JButton btnAgregar = new JButton(
                "Agregar", Iconos.cargar("plus")
        );

        JButton btnEditar = new JButton(
                "Editar", Iconos.cargar("pencil")
        );

        JButton btnCancelar = new JButton(
                "Cancelar", Iconos.cargar("x")
        );

        JButton btnRecargar = new JButton(
                Iconos.cargar("refresh-cw")
        );

        btnAgregar.setPreferredSize(new Dimension(110, 28));
        btnEditar.setPreferredSize(new Dimension(100, 28));
        btnCancelar.setPreferredSize(new Dimension(110, 28));
        btnRecargar.setPreferredSize(new Dimension(42, 28));

        btnRecargar.setToolTipText("Recargar lista de citas");

        JPanel botones = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        botones.setOpaque(false);

        botones.add(btnAgregar);
        botones.add(btnEditar);
        botones.add(btnCancelar);
        botones.add(btnRecargar);

        // HERRAMIENTAS
        JPanel herramientas = new JPanel(
                new BorderLayout(10, 0)
        );

        herramientas.setOpaque(false);
        herramientas.add(buscador, BorderLayout.WEST);
        herramientas.add(botones, BorderLayout.EAST);

        JPanel superior = new JPanel(
                new BorderLayout(10, 15)
        );

        superior.setOpaque(false);
        superior.add(titulo, BorderLayout.NORTH);
        superior.add(herramientas, BorderLayout.SOUTH);

        add(superior, BorderLayout.NORTH);

        // TABLA
        String[] columnas = {
                "ID",
                "Paciente",
                "Medico",
                "Fecha",
                "Hora",
                "Consultorio",
                "Estado"
        };

        modelo = new DefaultTableModel(columnas, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);

        ordenador = new TableRowSorter<>(modelo);
        tabla.setRowSorter(ordenador);

        int[] anchos = {
                50, 180, 180, 110, 90, 120, 120
        };

        Tablas.configurar(tabla, anchos);

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // EVENTOS
        btnAgregar.addActionListener(e -> agregarCita());
        btnEditar.addActionListener(e -> editarCita());
        btnCancelar.addActionListener(e -> cancelarCita());
        btnRecargar.addActionListener(e -> recargarCitas());

        txtBuscar.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        buscarCitas();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        buscarCitas();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        buscarCitas();
                    }
                }
        );

        // CARGAR INFORMACION DE LA BASE DE DATOS
        cargarDatos();
    }

    // =====================================================
    // CARGAR PACIENTES, MEDICOS Y CONSULTORIOS
    // =====================================================

    private void cargarDatos() {

        try {

            pacientes = PacienteDAO.listar();
            medicos = MedicoDao.listar();

            cargarConsultorios();

        } catch (SQLException e) {

            Mensajes.error(
                    this,
                    "Error al cargar información: " + e.getMessage()
            );
        }
    }

    // =====================================================
    // CARGAR CONSULTORIOS
    // =====================================================

    private void cargarConsultorios() {

        consultorios.clear();

        String sql = """
            SELECT IdConsultorio, Nombre, Distrito
            FROM CONSULTORIO
            ORDER BY Nombre
            """;

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                consultorios.add(
                        new ConsultorioItem(
                                rs.getInt("IdConsultorio"),
                                rs.getString("Nombre"),
                                rs.getString("Distrito")
                        )
                );
            }

        } catch (SQLException e) {

            Mensajes.error(
                    this,
                    "Error al cargar consultorios: " + e.getMessage()
            );
        }
    }

    // =====================================================
    // CLASE AUXILIAR PARA CONSULTORIOS
    // =====================================================

    private static class ConsultorioItem {

        private int id;
        private String nombre;
        private String distrito;

        public ConsultorioItem(
                int id,
                String nombre,
                String distrito
        ) {
            this.id = id;
            this.nombre = nombre;
            this.distrito = distrito;
        }

        public int getId() {
            return id;
        }

        public String getNombre() {
            return nombre;
        }

        @Override
        public String toString() {
            return nombre + " - " + distrito;
        }
    }

    // =====================================================
    // AUTOCOMPLETADO
    // =====================================================

    private <T> void configurarSugerencias(
            JTextField campo,
            List<T> lista,
            java.util.function.Function<T, String> obtenerTexto,
            java.util.function.Consumer<T> seleccionar
    ) {

        JPopupMenu popup = new JPopupMenu();

        campo.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        mostrar();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        mostrar();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        mostrar();
                    }

                    private void mostrar() {

                        String texto = campo.getText()
                                .trim()
                                .toLowerCase();

                        popup.removeAll();

                        if (texto.isEmpty()) {
                            popup.setVisible(false);
                            return;
                        }

                        int cantidad = 0;

                        for (T elemento : lista) {

                            String nombre = obtenerTexto.apply(elemento);

                            if (nombre.toLowerCase().contains(texto)) {

                                JMenuItem opcion = new JMenuItem(nombre);

                                opcion.addActionListener(e -> {

                                    campo.setText(nombre);

                                    seleccionar.accept(elemento);

                                    popup.setVisible(false);
                                });

                                popup.add(opcion);

                                cantidad++;

                                if (cantidad == 8) {
                                    break;
                                }
                            }
                        }

                        if (cantidad > 0 && campo.isShowing()) {

                            popup.show(
                                    campo,
                                    0,
                                    campo.getHeight()
                            );

                        } else {

                            popup.setVisible(false);
                        }
                    }
                }
        );

        campo.addFocusListener(new java.awt.event.FocusAdapter() {

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {

                SwingUtilities.invokeLater(() -> {

                    if (!popup.isShowing()) {
                        popup.setVisible(false);
                    }
                });
            }
        });
    }

    // =====================================================
    // AGREGAR CITA
    // =====================================================

    private void agregarCita() {

        pacienteSeleccionado = null;
        medicoSeleccionado = null;
        consultorioSeleccionado = null;

        JTextField txtPaciente = new JTextField();
        JTextField txtMedico = new JTextField();
        JTextField txtFecha = new JTextField();
        JTextField txtHora = new JTextField();
        JTextField txtConsultorio = new JTextField();

        JComboBox<String> cbEstado = new JComboBox<>(
                new String[]{
                        "PROGRAMADA",
                        "CONFIRMADA"
                }
        );

        // SUGERENCIAS DE PACIENTES
        configurarSugerencias(
                txtPaciente,
                pacientes,
                p -> p.getDni() + " - " + p.getNombreCompleto(),
                p -> pacienteSeleccionado = p
        );

        // SUGERENCIAS DE MEDICOS ACTIVOS
        List<Medico> medicosActivos = new ArrayList<>();

        for (Medico m : medicos) {

            if (m.isActivo()) {
                medicosActivos.add(m);
            }
        }

        configurarSugerencias(
                txtMedico,
                medicosActivos,
                m -> m.getDni() + " - " + m.getNombreCompleto(),
                m -> medicoSeleccionado = m
        );

        configurarSugerencias(
                txtConsultorio,
                consultorios,
                c -> c.getNombre(),
                c -> {
                    consultorioSeleccionado = c;
                    txtConsultorio.setText(c.getNombre());
                }
        );

        // FORMULARIO ORIGINAL
        JPanel formulario = new JPanel(
                new GridLayout(6, 2, 10, 10)
        );

        formulario.add(new JLabel("Paciente (DNI):"));
        formulario.add(txtPaciente);

        formulario.add(new JLabel("Medico (DNI):"));
        formulario.add(txtMedico);

        formulario.add(new JLabel("Fecha (AAAA-MM-DD):"));
        formulario.add(txtFecha);

        formulario.add(new JLabel("Hora (HH:mm):"));
        formulario.add(txtHora);

        formulario.add(new JLabel("Consultorio:"));
        formulario.add(txtConsultorio);

        formulario.add(new JLabel("Estado:"));
        formulario.add(cbEstado);

        int resultado = JOptionPane.showConfirmDialog(
                this,
                formulario,
                "Registrar nueva cita",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (resultado != JOptionPane.OK_OPTION) {
            return;
        }

        // VALIDAR PACIENTE
        if (pacienteSeleccionado == null) {

            Mensajes.advertencia(
                    this,
                    "Seleccione un paciente registrado de la lista"
            );

            return;
        }

        // VALIDAR MEDICO
        if (medicoSeleccionado == null) {

            Mensajes.advertencia(
                    this,
                    "Seleccione un médico registrado de la lista"
            );

            return;
        }

        if (!medicoSeleccionado.isActivo()) {

            Mensajes.advertencia(
                    this,
                    "El médico seleccionado está inactivo"
            );

            return;
        }

        // VALIDAR CONSULTORIO
        if (consultorioSeleccionado == null) {

            Mensajes.advertencia(
                    this,
                    "Seleccione un consultorio registrado de la lista"
            );

            return;
        }

        // VALIDAR FECHA Y HORA
        LocalDate fecha;
        LocalTime hora;

        try {

            fecha = LocalDate.parse(txtFecha.getText().trim());

            hora = LocalTime.parse(txtHora.getText().trim());

        } catch (DateTimeParseException e) {

            Mensajes.advertencia(
                    this,
                    "Ingrese una fecha AAAA-MM-DD y hora HH:mm válidas"
            );

            return;
        }

        if (fecha.isBefore(LocalDate.now())) {

            Mensajes.advertencia(
                    this,
                    "No puede registrar citas en fechas pasadas"
            );

            return;
        }

        // VALIDAR QUE LOS CAMPOS COINCIDAN CON LA SELECCION
        if (!txtPaciente.getText().equals(
                pacienteSeleccionado.getDni() + " - "
                        + pacienteSeleccionado.getNombreCompleto())) {

            Mensajes.advertencia(this, "Seleccione nuevamente el paciente");
            return;
        }

        if (!txtMedico.getText().equals(
                medicoSeleccionado.getDni() + " - "
                        + medicoSeleccionado.getNombreCompleto())) {

            Mensajes.advertencia(this, "Seleccione nuevamente el médico");
            return;
        }

        if (!txtConsultorio.getText().trim().equals(consultorioSeleccionado.getNombre())) {
            Mensajes.advertencia(this, "Seleccione nuevamente el consultorio.");
            return;
        }

        // VALIDAR HORARIO DEL MEDICO Y CONSULTORIO
        if (existeCruce(
                fecha,
                hora,
                medicoSeleccionado.getNombreCompleto(),
                consultorioSeleccionado.getNombre(),
                -1
        )) {

            Mensajes.advertencia(
                    this,
                    "El médico o consultorio ya tiene una cita registrada en ese horario"
            );

            return;
        }

        // REGISTRAR EN LA TABLA
        modelo.addRow(new Object[]{

                siguienteId++,

                pacienteSeleccionado.getNombreCompleto(),

                medicoSeleccionado.getNombreCompleto(),

                fecha,

                hora,

                consultorioSeleccionado.getNombre(),

                cbEstado.getSelectedItem()
        });

        Mensajes.exito(
                this,
                "Cita agregada correctamente"
        );
    }

    // =====================================================
    // VALIDAR CRUCE DE HORARIOS
    // =====================================================

    private boolean existeCruce(
            LocalDate fecha,
            LocalTime hora,
            String medico,
            String consultorio,
            int filaExcluir
    ) {

        for (int i = 0; i < modelo.getRowCount(); i++) {

            if (i == filaExcluir) {
                continue;
            }

            String estado = modelo.getValueAt(i, 6).toString();

            if (estado.equals("CANCELADA")
                    || estado.equals("NO ASISTIO")) {

                continue;
            }

            LocalDate fechaRegistrada =
                    LocalDate.parse(modelo.getValueAt(i, 3).toString());

            LocalTime horaRegistrada =
                    LocalTime.parse(modelo.getValueAt(i, 4).toString());

            String medicoRegistrado =
                    modelo.getValueAt(i, 2).toString();

            String consultorioRegistrado =
                    modelo.getValueAt(i, 5).toString();

            if (fecha.equals(fechaRegistrada)
                    && hora.equals(horaRegistrada)) {

                if (medico.equals(medicoRegistrado)
                        || consultorio.equals(consultorioRegistrado)) {

                    return true;
                }
            }
        }

        return false;
    }

    // =====================================================
    // EDITAR CITA
    // =====================================================

    private void editarCita() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {

            Mensajes.advertencia(
                    this,
                    "Seleccione una cita para editar"
            );

            return;
        }

        int filaModelo = tabla.convertRowIndexToModel(fila);

        Mensajes.informar(
                this,
                "La edición con selección de pacientes, médicos y consultorios "
                        + "se habilitará con el mismo autocompletado del registro."
        );
    }

    // =====================================================
    // CANCELAR CITA
    // =====================================================

    private void cancelarCita() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {

            Mensajes.advertencia(
                    this,
                    "Seleccione una cita"
            );

            return;
        }

        int filaModelo = tabla.convertRowIndexToModel(fila);

        String estado = modelo.getValueAt(
                filaModelo,
                6
        ).toString();

        if (estado.equals("CANCELADA")) {

            Mensajes.advertencia(
                    this,
                    "Esta cita ya se encuentra cancelada"
            );

            return;
        }

        if (Mensajes.confirmar(
                this,
                "¿Desea cancelar esta cita?"
        )) {

            modelo.setValueAt(
                    "CANCELADA",
                    filaModelo,
                    6
            );

            Mensajes.exito(
                    this,
                    "Cita cancelada correctamente"
            );
        }
    }

    // =====================================================
    // BUSCAR CITAS
    // =====================================================

    private void buscarCitas() {

        String texto = txtBuscar.getText().trim();

        if (texto.isEmpty()) {

            ordenador.setRowFilter(null);

        } else {

            ordenador.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(texto),
                            1, 2
                    )
            );
        }
    }

    // =====================================================
    // RECARGAR CITAS
    // =====================================================

    private void recargarCitas() {

        cargarDatos();

        txtBuscar.setText("");

        ordenador.setRowFilter(null);

        Mensajes.informar(
                this,
                "Información actualizada"
        );
    }
}
