package vista;

import util.Iconos;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import dao.PacienteDAO;
import dao.SeguroDAO;
import modelo.Paciente;
import modelo.Persona;
import modelo.Seguro;
import util.Formularios;
import util.Mensajes;

public class FormularioPaciente extends JDialog {

    private static final long serialVersionUID = 1L;
    private JTextField txtDni = new JTextField();
    private JTextField txtNombres = new JTextField();
    private JTextField txtPaterno = new JTextField();
    private JTextField txtMaterno = new JTextField();
    private JTextField txtFecha = new JTextField();
    private JTextField txtTelefono = new JTextField();
    private JTextField txtCorreo = new JTextField();
    private JTextField txtDireccion = new JTextField();

    private JComboBox<String> cbSexo = new JComboBox<>(new String[]{"Masculino", "Femenino"});
    private JComboBox<String> cbSeguro = new JComboBox<>();
    private List<Seguro> seguros;
    private Paciente paciente;
    private boolean guardado = false;

    public FormularioPaciente(Window padre, Paciente paciente) {
        super(padre, paciente == null ? "Agregar Paciente" : "Editar Paciente", ModalityType.APPLICATION_MODAL);
        Iconos.configurarVentana(this, "paciente");
        this.paciente = paciente;

        setSize(720, 590);
        setMinimumSize(new Dimension(650, 550));
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ENCABEZADO
        JPanel encabezado = new JPanel(new GridLayout(2, 1, 5, 5));
        encabezado.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));

        JLabel titulo = new JLabel(paciente == null ? "Registrar paciente" : "Editar paciente");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel descripcion = new JLabel("Complete los datos obligatorios (*)");
        encabezado.add(titulo);
        encabezado.add(descripcion);
        add(encabezado, BorderLayout.NORTH);

        // FORMULARIO
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(5, 25, 15, 25));

        contenido.add(Formularios.seccion("Datos personales"));
        contenido.add(Formularios.fila("DNI *", txtDni, "Fecha de nacimiento *", txtFecha));
        contenido.add(Formularios.fila("Nombres *", txtNombres, "Apellido paterno *", txtPaterno));
        contenido.add(Formularios.fila("Apellido materno *", txtMaterno, "Sexo *", cbSexo));
        contenido.add(Box.createVerticalStrut(15));
        contenido.add(Formularios.seccion("Datos de contacto y seguro"));
        contenido.add(Formularios.fila("Telefono *", txtTelefono, "Correo electronico *", txtCorreo));
        contenido.add(Formularios.campo("Direccion *", txtDireccion));
        contenido.add(Formularios.campo("Seguro *", cbSeguro));

        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        txtDni.setToolTipText("Ingrese 8 digitos");
        txtFecha.setToolTipText("Formato: AAAA-MM-DD");

        // BOTONES
        JButton btnCancelar = new JButton("Cancelar", Iconos.cargar("circle-x"));
        JButton btnGuardar = new JButton(paciente == null ? "Guardar paciente" : "Guardar cambios",
                Iconos.cargar("save"));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        botones.setBorder(BorderFactory.createEmptyBorder(5, 20, 10, 20));
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        add(botones, BorderLayout.SOUTH);

        // CARGAR SEGUROS
        try {
            seguros = SeguroDAO.listar();
            for (Seguro s : seguros)
                cbSeguro.addItem(s.getNombreSeguro());

            if (seguros.isEmpty()) {
                Mensajes.advertencia(this, "No hay seguros registrados");
                btnGuardar.setEnabled(false);
            }
        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar seguros: " + e.getMessage());
            btnGuardar.setEnabled(false);
        }

        if (paciente != null)
            cargarDatos();

        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> guardar());
        getRootPane().setDefaultButton(btnGuardar);

        SwingUtilities.invokeLater(() -> {
            if (paciente == null)
                txtDni.requestFocusInWindow();
            else
                txtNombres.requestFocusInWindow();
        });
    }

    // CARGAR DATOS AL EDITAR
    private void cargarDatos() {
        txtDni.setText(paciente.getDni());
        txtDni.setEditable(false);
        txtNombres.setText(paciente.getNombres());
        txtPaterno.setText(paciente.getApellidoPaterno());
        txtMaterno.setText(paciente.getApellidoMaterno());
        txtFecha.setText(paciente.getFechaNacimiento().toString());
        txtTelefono.setText(paciente.getTelefono());
        txtCorreo.setText(paciente.getCorreo());
        txtDireccion.setText(paciente.getDireccion());
        cbSexo.setSelectedItem(paciente.getSexo().equals("M") ? "Masculino" : "Femenino");

        if (seguros != null) {
            for (int i = 0; i < seguros.size(); i++) {
                if (seguros.get(i).getIdSeguro() == paciente.getSeguro().getIdSeguro()) {
                    cbSeguro.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    // GUARDAR PACIENTE
    private void guardar() {
        try {
            String dni = txtDni.getText().trim();

            if (!Persona.validarDNI(dni)) {
                Mensajes.advertencia(this, "El DNI debe tener 8 digitos");
                txtDni.requestFocusInWindow();
                return;
            }

            if (cbSeguro.getSelectedIndex() == -1) {
                Mensajes.advertencia(this, "Seleccione un seguro");
                return;
            }

            LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());

            if (fecha.isAfter(LocalDate.now())) {
                Mensajes.advertencia(this, "La fecha de nacimiento no puede ser futura");
                return;
            }

            String sexo = cbSexo.getSelectedIndex() == 0 ? "M" : "F";
            Seguro seguro = seguros.get(cbSeguro.getSelectedIndex());

            Paciente datos = new Paciente(
                    dni, txtNombres.getText().trim(), txtPaterno.getText().trim(),
                    txtMaterno.getText().trim(), fecha, sexo,
                    txtDireccion.getText().trim(), txtTelefono.getText().trim(),
                    txtCorreo.getText().trim(), seguro);

            if (paciente == null) {
                PacienteDAO.registrar(datos);
            } else {
                datos.setIdPaciente(paciente.getIdPaciente());
                PacienteDAO.modificar(datos);
            }

            guardado = true;
            Mensajes.exito(this,
                    paciente == null ? "Paciente registrado correctamente" : "Paciente actualizado correctamente");
            dispose();

        } catch (Exception e) {
            Mensajes.error(this, "Error: " + e.getMessage());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }
}
