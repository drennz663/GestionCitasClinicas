
package vista;

import util.Iconos;

import java.awt.*;
import javax.swing.*;
import dao.ConsultorioDAO;
import modelo.Consultorio;
import util.Formularios;
import util.Mensajes;

public class FormularioConsultorio extends JDialog {

    private static final long serialVersionUID = 1L;
    private JTextField txtNombre = new JTextField();
    private JTextField txtDistrito = new JTextField();
    private JTextField txtDireccion = new JTextField();
    private Consultorio consultorio;
    private boolean guardado = false;

    public FormularioConsultorio(Window padre, Consultorio consultorio) {
        super(padre, consultorio == null ? "Agregar Consultorio" : "Editar Consultorio",
                ModalityType.APPLICATION_MODAL);
        Iconos.configurarVentana(this, "consultorio");
        this.consultorio = consultorio;

        setSize(420, 440);
        setMinimumSize(new Dimension(400, 440));
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ENCABEZADO
        JPanel encabezado = new JPanel(new GridLayout(2, 1, 5, 5));
        encabezado.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));
        JLabel titulo = new JLabel(consultorio == null ? "Registrar consultorio" : "Editar consultorio");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        encabezado.add(titulo);
        encabezado.add(new JLabel("Complete los datos obligatorios (*)"));
        add(encabezado, BorderLayout.NORTH);

        // FORMULARIO
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(5, 25, 15, 25));
        contenido.add(Formularios.seccion("Datos del consultorio"));
        contenido.add(Formularios.campo("Nombre *", txtNombre));
        contenido.add(Formularios.campo("Distrito *", txtDistrito));
        contenido.add(Formularios.campo("Direccion *", txtDireccion));

        add(contenido, BorderLayout.CENTER);

        // BOTONES
        JButton btnCancelar = new JButton("Cancelar", Iconos.cargar("circle-x"));
        JButton btnGuardar = new JButton(consultorio == null ? "Guardar consultorio" : "Guardar cambios",
                Iconos.cargar("save"));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        botones.setBorder(BorderFactory.createEmptyBorder(5, 20, 15, 20));
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        add(botones, BorderLayout.SOUTH);

        // CARGAR DATOS
        if (consultorio != null)
            cargarDatos();

        // EVENTOS
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> guardar());
        getRootPane().setDefaultButton(btnGuardar);
    }

    // CARGAR DATOS AL EDITAR
    private void cargarDatos() {
        txtNombre.setText(consultorio.getNombre());
        txtDistrito.setText(consultorio.getDistrito());
        txtDireccion.setText(consultorio.getDireccion());
    }

    // GUARDAR CONSULTORIO
    private void guardar() {
        try {
            Consultorio datos = new Consultorio(
                    txtNombre.getText().trim(),
                    txtDistrito.getText().trim(),
                    txtDireccion.getText().trim());

            if (consultorio == null) {
                ConsultorioDAO.registrar(datos);
            } else {
                datos.setIdConsultorio(consultorio.getIdConsultorio());
                ConsultorioDAO.modificar(datos);
            }

            guardado = true;
            Mensajes.exito(this, consultorio == null
                    ? "Consultorio registrado correctamente"
                    : "Consultorio actualizado correctamente");
            dispose();

        } catch (Exception e) {
            Mensajes.error(this, "Error: " + e.getMessage());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }
}
