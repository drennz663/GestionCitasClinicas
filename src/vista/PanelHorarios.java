
package vista;

import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import dao.HorarioDAO;
import dao.MedicoDao;
import dao.TurnoDAO;
import modelo.Horario;
import modelo.Medico;
import modelo.Turno;
import util.Iconos;
import util.Mensajes;
import util.Placeholder;
import util.Tablas;

public class PanelHorarios extends JPanel {

    private static final long serialVersionUID = 1L;

    private List<Medico> medicos = new ArrayList<>();
    private List<Horario> horarios = new ArrayList<>();

    private DefaultTableModel modeloMedicos, modeloHorarios, modeloTurnos;
    private JTable tablaMedicos, tablaHorarios, tablaTurnos;

    private JTextField txtBuscar = new Placeholder(20, "Buscar DNI o medico...");
    private JTextField txtFecha = new JTextField(LocalDate.now().plusDays(1).toString(), 10);
    private JComboBox<Integer> cbMinutos = new JComboBox<>(new Integer[]{15, 20, 30, 60});

    public PanelHorarios() {
        setLayout(new BorderLayout(10, 15));
        setBackground(new Color(245, 248, 250));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // TABLA DE MEDICOS - IZQUIERDA
        modeloMedicos = new DefaultTableModel(new String[]{"DNI", "Nombre completo"}, 0) {
            private static final long serialVersionUID = 1L;
            public boolean isCellEditable(int f, int c) {
                return false;
            }
        };

        tablaMedicos = new JTable(modeloMedicos);
        tablaMedicos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tablas.configurar(tablaMedicos, new int[]{95, 220});

        JLabel lblMedicos = new JLabel("MEDICOS");
        lblMedicos.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblMedicos.setForeground(new Color(25, 70, 100));

        txtBuscar.setPreferredSize(new Dimension(280, 28));

        JPanel superiorMedicos = new JPanel(new BorderLayout(0, 10));
        superiorMedicos.setOpaque(false);
        superiorMedicos.add(lblMedicos, BorderLayout.NORTH);
        superiorMedicos.add(txtBuscar, BorderLayout.SOUTH);

        JPanel panelMedicos = new JPanel(new BorderLayout(5, 10));
        panelMedicos.setBackground(getBackground());
        panelMedicos.add(superiorMedicos, BorderLayout.NORTH);
        panelMedicos.add(new JScrollPane(tablaMedicos), BorderLayout.CENTER);

        // TABLA DE HORARIOS - DERECHA ARRIBA
        modeloHorarios = new DefaultTableModel(
                new String[]{"ID", "Consultorio", "Dia", "Inicio", "Fin"}, 0) {
            private static final long serialVersionUID = 1L;
            public boolean isCellEditable(int f, int c) {
                return false;
            }
        };

        tablaHorarios = new JTable(modeloHorarios);
        tablaHorarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tablas.configurar(tablaHorarios, new int[]{50, 180, 90, 85, 85});

        JLabel lblHorarios = new JLabel("HORARIOS DEL MEDICO");
        lblHorarios.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblHorarios.setForeground(new Color(25, 70, 100));

        JButton btnAgregar = new JButton("Agregar", Iconos.cargar("plus"));
        JButton btnEditar = new JButton("Editar", Iconos.cargar("pencil"));
        JButton btnEliminar = new JButton("Eliminar", Iconos.cargar("trash-2"));
        JButton btnRecargar = new JButton(Iconos.cargar("refresh-cw"));

        btnAgregar.setPreferredSize(new Dimension(105, 28));
        btnEditar.setPreferredSize(new Dimension(95, 28));
        btnEliminar.setPreferredSize(new Dimension(105, 28));
        btnRecargar.setPreferredSize(new Dimension(42, 28));
        btnRecargar.setToolTipText("Recargar medicos y horarios");

        JPanel botonesHorarios = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        botonesHorarios.setOpaque(false);
        botonesHorarios.add(btnAgregar);
        botonesHorarios.add(btnEditar);
        botonesHorarios.add(btnEliminar);
        botonesHorarios.add(btnRecargar);

        JPanel superiorHorarios = new JPanel(new BorderLayout(10, 0));
        superiorHorarios.setOpaque(false);
        superiorHorarios.add(lblHorarios, BorderLayout.WEST);
        superiorHorarios.add(botonesHorarios, BorderLayout.EAST);

        JPanel panelHorarios = new JPanel(new BorderLayout(5, 12));
        panelHorarios.setBackground(getBackground());
        panelHorarios.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        panelHorarios.add(superiorHorarios, BorderLayout.NORTH);
        panelHorarios.add(new JScrollPane(tablaHorarios), BorderLayout.CENTER);

        // TABLA DE TURNOS - DERECHA ABAJO
        modeloTurnos = new DefaultTableModel(
                new String[]{"ID", "Fecha", "Inicio", "Fin", "Estado"}, 0) {
            private static final long serialVersionUID = 1L;
            public boolean isCellEditable(int f, int c) {
                return false;
            }
        };

        tablaTurnos = new JTable(modeloTurnos);
        tablaTurnos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tablas.configurar(tablaTurnos, new int[]{50, 110, 85, 85, 115});

        JLabel lblTurnos = new JLabel("TURNOS DEL HORARIO");
        lblTurnos.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTurnos.setForeground(new Color(25, 70, 100));

        JButton btnGenerar = new JButton("Generar turnos", Iconos.cargar("calendar-plus"));
        JButton btnRecargarTurnos = new JButton(Iconos.cargar("refresh-cw"));

        btnGenerar.setPreferredSize(new Dimension(145, 28));
        btnRecargarTurnos.setPreferredSize(new Dimension(42, 28));
        btnRecargarTurnos.setToolTipText("Recargar turnos");

        txtFecha.setPreferredSize(new Dimension(105, 28));
        cbMinutos.setPreferredSize(new Dimension(70, 28));

        JPanel filtrosTurnos = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filtrosTurnos.setOpaque(false);
        filtrosTurnos.add(new JLabel("Fecha:"));
        filtrosTurnos.add(txtFecha);
        filtrosTurnos.add(new JLabel("Minutos:"));
        filtrosTurnos.add(cbMinutos);
        filtrosTurnos.add(btnGenerar);
        filtrosTurnos.add(btnRecargarTurnos);

        JPanel superiorTurnos = new JPanel(new BorderLayout(10, 0));
        superiorTurnos.setOpaque(false);
        superiorTurnos.add(lblTurnos, BorderLayout.WEST);
        superiorTurnos.add(filtrosTurnos, BorderLayout.EAST);

        JPanel panelTurnos = new JPanel(new BorderLayout(5, 12));
        panelTurnos.setBackground(getBackground());
        panelTurnos.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        panelTurnos.add(superiorTurnos, BorderLayout.NORTH);
        panelTurnos.add(new JScrollPane(tablaTurnos), BorderLayout.CENTER);

        // DIVISION DERECHA: HORARIOS ARRIBA Y TURNOS ABAJO
        JSplitPane divisionDerecha = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT, panelHorarios, panelTurnos);
        divisionDerecha.setResizeWeight(0.5);
        divisionDerecha.setDividerLocation(220);
        divisionDerecha.setDividerSize(8);
        divisionDerecha.setBackground(getBackground());
        divisionDerecha.setBorder(null);
        divisionDerecha.setContinuousLayout(true);

        // DIVISION PRINCIPAL: MEDICOS IZQUIERDA Y TABLAS DERECHA
        JSplitPane divisionPrincipal = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, panelMedicos, divisionDerecha);
        divisionPrincipal.setResizeWeight(0.28);
        divisionPrincipal.setDividerLocation(310);
        divisionPrincipal.setDividerSize(8);
        divisionPrincipal.setBackground(getBackground());
        divisionPrincipal.setBorder(null);
        divisionPrincipal.setContinuousLayout(true);

        panelMedicos.setMinimumSize(new Dimension(220, 200));
        panelHorarios.setMinimumSize(new Dimension(400, 130));
        panelTurnos.setMinimumSize(new Dimension(400, 130));

        add(divisionPrincipal, BorderLayout.CENTER);

        // EVENTOS
        tablaMedicos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                mostrarHorarios();
        });

        tablaHorarios.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
                mostrarTurnos();
        });

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                mostrarMedicos();
            }
            public void removeUpdate(DocumentEvent e) {
                mostrarMedicos();
            }
            public void changedUpdate(DocumentEvent e) {
                mostrarMedicos();
            }
        });

        btnAgregar.addActionListener(e -> agregarHorario());
        btnEditar.addActionListener(e -> editarHorario());
        btnEliminar.addActionListener(e -> eliminarHorario());
        btnRecargar.addActionListener(e -> cargarDatos());
        btnGenerar.addActionListener(e -> generarTurnos());
        btnRecargarTurnos.addActionListener(e -> mostrarTurnos());

        cargarDatos();
    }

    // CARGAR MEDICOS Y HORARIOS
    private void cargarDatos() {
        try {
            Medico seleccionado = obtenerMedicoSeleccionado();
            int idMedico = seleccionado == null ? -1 : seleccionado.getIdMedico();

            Horario horario = obtenerHorarioSeleccionado();
            int idHorario = horario == null ? -1 : horario.getIdHorario();

            medicos = MedicoDao.listar();
            horarios = HorarioDAO.listar();
            mostrarMedicos();

            if (idMedico != -1) {
                for (int i = 0; i < tablaMedicos.getRowCount(); i++) {
                    Medico m = buscarMedico(tablaMedicos.getValueAt(i, 0).toString());
                    if (m != null && m.getIdMedico() == idMedico) {
                        tablaMedicos.setRowSelectionInterval(i, i);
                        break;
                    }
                }
            }

            if (idHorario != -1) {
                for (int i = 0; i < tablaHorarios.getRowCount(); i++) {
                    if ((int) tablaHorarios.getValueAt(i, 0) == idHorario) {
                        tablaHorarios.setRowSelectionInterval(i, i);
                        break;
                    }
                }
            }

            mostrarTurnos();
        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar datos: " + e.getMessage());
        }
    }

    // BUSCAR MEDICO POR DNI
    private Medico buscarMedico(String dni) {
        for (Medico m : medicos) {
            if (m.getDni().equals(dni))
                return m;
        }
        return null;
    }

    // MOSTRAR MEDICOS
    private void mostrarMedicos() {
        Medico seleccionado = obtenerMedicoSeleccionado();
        String dniActual = seleccionado == null ? null : seleccionado.getDni();
        String texto = txtBuscar.getText().trim().toLowerCase();

        modeloMedicos.setRowCount(0);
        int filaSeleccionada = -1;

        for (Medico m : medicos) {
            if (m.getDni().contains(texto) ||
                    m.getNombreCompleto().toLowerCase().contains(texto)) {

                if (m.getDni().equals(dniActual)) {
                    filaSeleccionada = modeloMedicos.getRowCount();
                }

                modeloMedicos.addRow(new Object[]{
                        m.getDni(), m.getNombreCompleto()
                });
            }
        }

        if (filaSeleccionada == -1 && tablaMedicos.getRowCount() > 0) {
            filaSeleccionada = 0;
        }

        if (filaSeleccionada != -1) {
            tablaMedicos.setRowSelectionInterval(filaSeleccionada, filaSeleccionada);
            mostrarHorarios();
        } else {
            modeloHorarios.setRowCount(0);
            modeloTurnos.setRowCount(0);
        }
    }

    // OBTENER MEDICO SELECCIONADO
    private Medico obtenerMedicoSeleccionado() {
        int fila = tablaMedicos.getSelectedRow();
        if (fila == -1)
            return null;
        return buscarMedico(tablaMedicos.getValueAt(fila, 0).toString());
    }

    // MOSTRAR HORARIOS DEL MEDICO
    private void mostrarHorarios() {
        Horario seleccionado = obtenerHorarioSeleccionado();
        int idActual = seleccionado == null ? -1 : seleccionado.getIdHorario();

        modeloHorarios.setRowCount(0);
        modeloTurnos.setRowCount(0);

        Medico medico = obtenerMedicoSeleccionado();
        if (medico == null)
            return;

        int filaSeleccionada = -1;

        for (Horario h : horarios) {
            if (h.getMedico().getIdMedico() == medico.getIdMedico()) {

                if (h.getIdHorario() == idActual) {
                    filaSeleccionada = modeloHorarios.getRowCount();
                }

                modeloHorarios.addRow(new Object[]{
                        h.getIdHorario(),
                        h.getConsultorio().getNombre(),
                        h.getNombreDia(),
                        h.getHoraInicio(),
                        h.getHoraFin()
                });
            }
        }

        if (filaSeleccionada == -1 && tablaHorarios.getRowCount() > 0) {
            filaSeleccionada = 0;
        }

        if (filaSeleccionada != -1) {
            tablaHorarios.setRowSelectionInterval(filaSeleccionada, filaSeleccionada);
            mostrarTurnos();
        }
    }

    // OBTENER HORARIO SELECCIONADO
    private Horario obtenerHorarioSeleccionado() {
        int fila = tablaHorarios.getSelectedRow();
        if (fila == -1)
            return null;

        int id = (int) tablaHorarios.getValueAt(fila, 0);
        for (Horario h : horarios) {
            if (h.getIdHorario() == id)
                return h;
        }
        return null;
    }

    // MOSTRAR TURNOS DEL HORARIO
    private void mostrarTurnos() {
        modeloTurnos.setRowCount(0);
        Horario horario = obtenerHorarioSeleccionado();
        if (horario == null)
            return;

        try {
            for (Turno t : TurnoDAO.listarPorHorario(horario)) {
                modeloTurnos.addRow(new Object[]{
                        t.getIdTurno(),
                        t.getFecha(),
                        t.getHoraInicio(),
                        t.getHoraFin(),
                        t.getEstado()
                });
            }
        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar turnos: " + e.getMessage());
        }
    }

    // AGREGAR HORARIO
    private void agregarHorario() {
        Medico medico = obtenerMedicoSeleccionado();

        if (medico == null) {
            Mensajes.advertencia(this, "Seleccione un medico");
            return;
        }

        abrirFormulario(null, medico);
    }

    // EDITAR HORARIO
    //RF-12
    private void editarHorario() {
        Horario h = obtenerHorarioSeleccionado();

        if (h == null) {
            Mensajes.advertencia(this, "Seleccione un horario para editar");
            return;
        }

        abrirFormulario(h, h.getMedico());
    }

    // ELIMINAR HORARIO
    private void eliminarHorario() {
        Horario h = obtenerHorarioSeleccionado();
        if (h == null) {
            Mensajes.advertencia(this, "Seleccione un horario para eliminar");
            return;
        }

        if (Mensajes.confirmar(this, "¿Desea eliminar el horario de "
                + h.getMedico().getNombreCompleto() + "?")) {
            try {
                if (HorarioDAO.eliminar(h.getIdHorario())) {
                    Mensajes.exito(this, "Horario eliminado correctamente");
                    cargarDatos();
                } else {
                    Mensajes.advertencia(this,
                            "No se puede eliminar porque tiene turnos registrados o ya no existe");
                }
            } catch (Exception e) {
                Mensajes.error(this, "Error al eliminar horario: " + e.getMessage());
            }
        }
    }

    // ABRIR FORMULARIO
    private void abrirFormulario(Horario h, Medico medico) {
        FormularioHorario formulario = new FormularioHorario(
                SwingUtilities.getWindowAncestor(this), h, medico);

        formulario.setVisible(true);
        if (formulario.isGuardado())
            cargarDatos();
    }
    // GENERAR TURNOS
    private void generarTurnos() {
        Horario h = obtenerHorarioSeleccionado();
        if (h == null) {
            Mensajes.advertencia(this, "Seleccione un horario");
            return;
        }

        try {
            LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());

            if (fecha.isBefore(LocalDate.now()) ||
                    fecha.getDayOfWeek().getValue() != h.getDiaSemana()) {

                Mensajes.advertencia(this, "La fecha debe ser actual o futura y coincidir con el dia del horario");
                return;
            }

            int generados = TurnoDAO.generar(
                    h, fecha, (Integer) cbMinutos.getSelectedItem());

            Mensajes.informar(this, "Turnos generados: " + generados);
            mostrarTurnos();

        } catch (Exception e) {
            Mensajes.error(this, "Error al generar turnos: " + e.getMessage());
        }
    }
}
