
package vista;

import java.awt.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import dao.ConsultorioDAO;
import dao.HorarioDAO;
import dao.MedicoDao;
import modelo.*;
import util.Mensajes;

public class FormularioHorario extends JDialog {

    private static final long serialVersionUID = 1L;
    private JTextField txtMedico = new JTextField();
    private JComboBox<Consultorio> cbConsultorio = new JComboBox<>();
    private JComboBox<String> cbDia = new JComboBox<>(new String[]{
        "Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado", "Domingo"
    });
    private JTextField txtInicio = new JTextField("08:00");
    private JTextField txtFin = new JTextField("12:00");
    private List<Medico> medicos = new ArrayList<>();
    private Medico medicoSeleccionado;
    private Horario horario;
    private boolean guardado = false;

    public FormularioHorario(Window padre, Horario horario, Medico medico) {
        super(padre, horario == null ? "Agregar Horario" : "Editar Horario", ModalityType.APPLICATION_MODAL);

        this.horario = horario;
        this.medicoSeleccionado = medico;

        setSize(720, 370);
        setMinimumSize(new Dimension(650, 370));
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ENCABEZADO
        JPanel encabezado = new JPanel(new GridLayout(2, 1, 5, 5));
        encabezado.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));
        JLabel titulo = new JLabel(horario == null ? "Registrar horario" : "Editar horario");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        encabezado.add(titulo);
        encabezado.add(new JLabel("Configure el horario de atencion del medico"));
        add(encabezado, BorderLayout.NORTH);

        // CAMPO MEDICO
        txtMedico.setEditable(false);

        JPanel campoMedico = new JPanel(new BorderLayout(5, 0));
        campoMedico.add(txtMedico, BorderLayout.CENTER);

        cbConsultorio.setRenderer((lista, valor, i, sel, foco) -> {
            JLabel lbl = (JLabel) new DefaultListCellRenderer()
                    .getListCellRendererComponent(lista, valor, i, sel, foco);
            if (valor != null) lbl.setText(valor.getNombre() + " - " + valor.getDistrito());
            return lbl;
        });

        // FORMULARIO
        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setBorder(BorderFactory.createEmptyBorder(5, 25, 15, 25));

        JPanel formulario = new JPanel(new BorderLayout(0, 15));

        JLabel seccion = new JLabel("Datos del horario");
        seccion.setFont(new Font("SansSerif", Font.BOLD, 13));
        seccion.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));

        JPanel filas = new JPanel(new GridLayout(2, 1, 0, 15));

        // PRIMERA FILA: 2 COLUMNAS
        JPanel filaUno = new JPanel(new GridLayout(1, 2, 12, 0));
        filaUno.add(crearCampo("Medico *", campoMedico));
        filaUno.add(crearCampo("Consultorio *", cbConsultorio));

        // SEGUNDA FILA: 3 COLUMNAS
        JPanel filaDos = new JPanel(new GridLayout(1, 3, 12, 0));
        filaDos.add(crearCampo("Dia de atencion *", cbDia));
        filaDos.add(crearCampo("Hora inicio (HH:mm) *", txtInicio));
        filaDos.add(crearCampo("Hora fin (HH:mm) *", txtFin));

        filas.add(filaUno);
        filas.add(filaDos);
        filas.setPreferredSize(new Dimension(600, 125));

        formulario.add(seccion, BorderLayout.NORTH);
        formulario.add(filas, BorderLayout.CENTER);
        contenido.add(formulario, BorderLayout.NORTH);
        add(contenido, BorderLayout.CENTER);

        // BOTONES
        JButton btnCancelar = new JButton("Cancelar");
        JButton btnGuardar = new JButton(horario == null ? "Guardar horario" : "Guardar cambios");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        botones.setBorder(BorderFactory.createEmptyBorder(5, 20, 10, 20));
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        add(botones, BorderLayout.SOUTH);

        // CARGAR DATOS
        cargarDatosIniciales(btnGuardar);

        if (medicoSeleccionado != null) {
            txtMedico.setText(medicoSeleccionado.getNombreCompleto());
        }

        // EVENTOS
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> guardar());
        getRootPane().setDefaultButton(btnGuardar);
    }

    // CREAR CAMPO CON ETIQUETA
    private JPanel crearCampo(String texto, JComponent componente) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.add(new JLabel(texto), BorderLayout.NORTH);

        JPanel control = new JPanel(new BorderLayout());
        control.add(componente, BorderLayout.CENTER);
        control.setPreferredSize(new Dimension(100, 28));

        panel.add(control, BorderLayout.CENTER);
        return panel;
    }

    // CARGAR MEDICOS Y CONSULTORIOS
    private void cargarDatosIniciales(JButton btnGuardar) {
        try {
            medicos.clear();
            cbConsultorio.removeAllItems();

            for (Medico m : MedicoDao.listar()) {
                if (m.isActivo() || (horario != null && m.getIdMedico() == horario.getMedico().getIdMedico())) {
                    medicos.add(m);
                }
            }

            for (Consultorio c : ConsultorioDAO.listarConsultorios()) cbConsultorio.addItem(c);
            cbConsultorio.setSelectedIndex(-1);
            if (horario != null) cargarDatos();

            if (medicos.isEmpty() || cbConsultorio.getItemCount() == 0) {
                Mensajes.advertencia(this, "Debe existir un medico y un consultorio");
                btnGuardar.setEnabled(false);
            }
        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar datos: " + e.getMessage());
            btnGuardar.setEnabled(false);
        }
    }

    // BUSCAR MEDICO
    private void buscarMedico() {
        SelectorPersona<Medico> selector = new SelectorPersona<>(this, "Seleccionar medico", medicos);
        selector.setVisible(true);

        if (selector.getSeleccionado() != null) {
            medicoSeleccionado = selector.getSeleccionado();
            txtMedico.setText(medicoSeleccionado.getNombreCompleto());
        }
    }

    // CARGAR DATOS AL EDITAR
    private void cargarDatos() {
        medicoSeleccionado = horario.getMedico();
        txtMedico.setText(medicoSeleccionado.getNombreCompleto());

        for (int i = 0; i < cbConsultorio.getItemCount(); i++) {
            if (cbConsultorio.getItemAt(i).getIdConsultorio() == horario.getConsultorio().getIdConsultorio()) {
                cbConsultorio.setSelectedIndex(i);
                break;
            }
        }

        cbDia.setSelectedIndex(horario.getDiaSemana() - 1);
        txtInicio.setText(horario.getHoraInicio().toString());
        txtFin.setText(horario.getHoraFin().toString());
    }

    // GUARDAR HORARIO
    private void guardar() {
        try {
            Consultorio consultorio = (Consultorio) cbConsultorio.getSelectedItem();

            if (medicoSeleccionado == null || consultorio == null) {
                Mensajes.advertencia(this, "Seleccione medico y consultorio");
                return;
            }

            LocalTime inicio = LocalTime.parse(txtInicio.getText().trim());
            LocalTime fin = LocalTime.parse(txtFin.getText().trim());

            if (!inicio.isBefore(fin)) {
                Mensajes.advertencia(this, "La hora inicio debe ser menor a la hora fin");
                return;
            }

            Horario datos = new Horario(medicoSeleccionado, consultorio, cbDia.getSelectedIndex() + 1, inicio, fin);
            int resultado;

            if (horario == null) {
                resultado = HorarioDAO.registrar(datos);
            } else {
                datos.setIdHorario(horario.getIdHorario());
                resultado = HorarioDAO.modificar(datos);
            }

            if (resultado == 0) {
                Mensajes.advertencia(this, "No se puede guardar: existe un cruce de horarios o tiene turnos asociados");
                return;
            }

            guardado = true;
            Mensajes.exito(this, horario == null ? "Horario registrado correctamente" : "Horario actualizado correctamente");
            dispose();

        } catch (Exception e) {
            Mensajes.error(this, "Error: " + e.getMessage());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }
}
