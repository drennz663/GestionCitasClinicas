package vista;

import dao.MedicamentoDAO;
import modelo.Medicamento;
import util.Formularios;

import javax.swing.*;
import java.awt.*;

public class FormularioMedicamento extends JDialog {

    private static final long serialVersionUID = 1L;

    private JTextField txtDescripcion;
    private JButton btnGuardar;
    private JButton btnCancelar;

    private final MedicamentoDAO medicamentoDAO = new MedicamentoDAO();

    private final Medicamento medicamento;

    public FormularioMedicamento(Window parent) {
        super(parent, "Nuevo medicamento", ModalityType.APPLICATION_MODAL);
        this.medicamento = null;
        inicializar();
    }

    public FormularioMedicamento(Window parent, Medicamento medicamento) {
        super(parent, "Editar medicamento", ModalityType.APPLICATION_MODAL);
        this.medicamento = medicamento;
        inicializar();
        cargarDatos();
    }

    private void inicializar() {
        getContentPane().setLayout(new BorderLayout(15, 15));
        JPanel encabezado = new JPanel(new GridLayout(2, 1, 5, 5));
        encabezado.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 15, 25)
        );
        JLabel titulo = new JLabel(
                medicamento == null ? "Nuevo Medicamento" : "Editar Medicamento"
        );
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel descripcion = new JLabel("Complete los datos obligatorios (*)");
        encabezado.add(titulo);
        encabezado.add(descripcion);
        getContentPane().add(encabezado, BorderLayout.NORTH);
        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(
                BorderFactory.createEmptyBorder(5, 25, 15, 25)
        );
        txtDescripcion = new JTextField(25);
        contenido.add(Formularios.seccion("Dato del medicamento"));
        contenido.add(Formularios.campo(
                "Descripción del medicamento (*)",
                txtDescripcion
        ));
        add(contenido, BorderLayout.CENTER);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnGuardar = new JButton("Guardar");
        btnCancelar = new JButton("Cancelar");
        botones.add(btnGuardar);
        botones.add(btnCancelar);
        getContentPane().add(botones, BorderLayout.SOUTH);
        btnGuardar.addActionListener(e -> guardarMedicamento());
        btnCancelar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnGuardar);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(getOwner());
    }
    private void cargarDatos() {
        if (medicamento != null) {
            txtDescripcion.setText(medicamento.getDescripcion());
        }
    }

    private void guardarMedicamento() {
        String descripcion = txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese la descripción del medicamento.",
                    "Campo obligatorio",
                    JOptionPane.WARNING_MESSAGE
            );
            txtDescripcion.requestFocus();
            return;
        }
        try {
            boolean resultado;
            if (medicamento == null) {
                Medicamento nuevo = new Medicamento(descripcion);
                resultado = medicamentoDAO.registrar(nuevo);
            } else {
                Medicamento actualizado = new Medicamento(descripcion);
                actualizado.setIdMedicamento(
                        medicamento.getIdMedicamento()
                );
                resultado = medicamentoDAO.modificar(actualizado);
            }
            if (resultado) {
                JOptionPane.showMessageDialog(
                        this,
                        medicamento == null
                                ? "Medicamento registrado correctamente."
                                : "Medicamento actualizado correctamente.",
                        "Operación exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dispose();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "No se pudo guardar el medicamento.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
