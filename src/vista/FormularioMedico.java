
package vista;

import util.Iconos;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import dao.MedicoDao;
import dao.EspecialidadDao;
import modelo.Medico;
import modelo.Especialidad;
import util.Mensajes;

public class FormularioMedico extends JDialog {

    private static final long serialVersionUID = 1L;

    private JTextField txtDni;
    private JTextField txtNombres;
    private JTextField txtApellidoPaterno;
    private JTextField txtApellidoMaterno;
    private JTextField txtCmp;

    private JComboBox<String> cboSexo;
    private JSpinner spFechaNacimiento;

    private JPanel panelEspecialidades;
    private List<JCheckBox> checksEspecialidades = new ArrayList<>();
    private List<Especialidad> especialidadesDisponibles = new ArrayList<>();

    private Medico medicoEditar;

    public FormularioMedico(Window propietario, Medico medico) {

        super(propietario, ModalityType.APPLICATION_MODAL);
        Iconos.configurarVentana(this, "medico");

        this.medicoEditar = medico;

        setTitle(medico == null
            ? "Registrar médico"
            : "Editar médico");

        setSize(550, 650);
        setLocationRelativeTo(propietario);
        setResizable(false);

        construirFormulario();
        cargarEspecialidades();

        if (medicoEditar != null) {
            cargarDatosMedico();
        }
    }

    private void construirFormulario() {

        JPanel principal = new JPanel(new BorderLayout(10, 15));
        principal.setBackground(new Color(245, 248, 250));
        principal.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel titulo = new JLabel(
            medicoEditar == null
                ? "REGISTRAR MÉDICO"
                : "EDITAR MÉDICO"
        );

        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(new Color(25, 70, 100));

        principal.add(titulo, BorderLayout.NORTH);

        JPanel contenido = new JPanel(new GridBagLayout());
        contenido.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 5, 7, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        txtDni = new JTextField();
        txtNombres = new JTextField();
        txtApellidoPaterno = new JTextField();
        txtApellidoMaterno = new JTextField();
        txtCmp = new JTextField();

        cboSexo = new JComboBox<>(
            new String[]{"M", "F"}
        );

        spFechaNacimiento = new JSpinner(
            new SpinnerDateModel(
                new Date(),
                null,
                null,
                java.util.Calendar.DAY_OF_MONTH
            )
        );

        spFechaNacimiento.setEditor(
            new JSpinner.DateEditor(
                spFechaNacimiento,
                "dd/MM/yyyy"
            )
        );

        int fila = 0;

        agregarCampo(contenido, gbc, fila++,
            "DNI:", txtDni);

        agregarCampo(contenido, gbc, fila++,
            "Nombres:", txtNombres);

        agregarCampo(contenido, gbc, fila++,
            "Apellido paterno:", txtApellidoPaterno);

        agregarCampo(contenido, gbc, fila++,
            "Apellido materno:", txtApellidoMaterno);

        agregarCampo(contenido, gbc, fila++,
            "CMP:", txtCmp);

        agregarCampo(contenido, gbc, fila++,
            "Sexo:", cboSexo);

        agregarCampo(contenido, gbc, fila++,
            "Fecha de nacimiento:", spFechaNacimiento);

        // ESPECIALIDADES

        JLabel lblEspecialidades = new JLabel("Especialidades:");
        lblEspecialidades.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 2;
        contenido.add(lblEspecialidades, gbc);

        fila++;

        panelEspecialidades = new JPanel();
        panelEspecialidades.setLayout(
            new BoxLayout(panelEspecialidades, BoxLayout.Y_AXIS)
        );
        panelEspecialidades.setBackground(Color.WHITE);
        panelEspecialidades.setBorder(
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        );

        JScrollPane scrollEspecialidades =
            new JScrollPane(panelEspecialidades);

        scrollEspecialidades.setPreferredSize(
            new Dimension(450, 120)
        );

        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;

        contenido.add(scrollEspecialidades, gbc);

        principal.add(
            contenido,
            BorderLayout.CENTER
        );

        // BOTONES

        JButton btnGuardar = new JButton(
            medicoEditar == null
                ? "Registrar"
                : "Guardar cambios",
            Iconos.cargar("save")
        );

        JButton btnCancelar = new JButton("Cancelar", Iconos.cargar("circle-x"));

        btnGuardar.addActionListener(e -> guardarMedico());

        btnCancelar.addActionListener(e -> dispose());

        JPanel botones = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        botones.setOpaque(false);
        botones.add(btnCancelar);
        botones.add(btnGuardar);

        principal.add(botones, BorderLayout.SOUTH);

        setContentPane(principal);
    }

    private void agregarCampo(
        JPanel panel,
        GridBagConstraints gbc,
        int fila,
        String texto,
        JComponent campo
    ) {

        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0.35;

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        panel.add(etiqueta, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;

        campo.setPreferredSize(new Dimension(200, 28));

        panel.add(campo, gbc);
    }

    // CARGAR ESPECIALIDADES DESDE LA BASE DE DATOS

    private void cargarEspecialidades() {

        try {

            especialidadesDisponibles =
                EspecialidadDao.listar();

            panelEspecialidades.removeAll();
            checksEspecialidades.clear();

            for (Especialidad especialidad :
                    especialidadesDisponibles) {

                JCheckBox check = new JCheckBox(
                    especialidad.getDescripcion()
                );

                check.setOpaque(false);

                checksEspecialidades.add(check);

                panelEspecialidades.add(check);
            }

            // Si estamos editando, marcar las especialidades actuales.

            if (medicoEditar != null) {

                for (int i = 0;
                     i < especialidadesDisponibles.size();
                     i++) {

                    int idActual =
                        especialidadesDisponibles.get(i)
                            .getIdEspecialidad();

                    for (Especialidad asignada :
                            medicoEditar.getEspecialidades()) {

                        if (asignada.getIdEspecialidad() == idActual) {
                            checksEspecialidades.get(i)
                                .setSelected(true);
                            break;
                        }
                    }
                }
            }

            panelEspecialidades.revalidate();
            panelEspecialidades.repaint();

        } catch (SQLException e) {

            Mensajes.error(
                this,
                "Error al cargar especialidades: " + e.getMessage()
            );
        }
    }

    // CARGAR DATOS DEL MÉDICO SELECCIONADO

    private void cargarDatosMedico() {

        txtDni.setText(medicoEditar.getDni());
        txtNombres.setText(medicoEditar.getNombres());
        txtApellidoPaterno.setText(
            medicoEditar.getApellidoPaterno()
        );
        txtApellidoMaterno.setText(
            medicoEditar.getApellidoMaterno()
        );
        txtCmp.setText(medicoEditar.getCmp());

        cboSexo.setSelectedItem(medicoEditar.getSexo());

        LocalDate fecha = medicoEditar.getFechaNacimiento();

        if (fecha != null) {
            spFechaNacimiento.setValue(
                java.sql.Date.valueOf(fecha)
            );
        }
    }

    // OBTENER ESPECIALIDADES SELECCIONADAS

    private List<Especialidad> obtenerEspecialidades() {

        List<Especialidad> seleccionadas = new ArrayList<>();

        for (int i = 0; i < checksEspecialidades.size(); i++) {

            if (checksEspecialidades.get(i).isSelected()) {

                seleccionadas.add(
                    especialidadesDisponibles.get(i)
                );
            }
        }

        return seleccionadas;
    }

    // VALIDAR Y GUARDAR

    private void guardarMedico() {

        String dni = txtDni.getText().trim();
        String nombres = txtNombres.getText().trim();
        String paterno = txtApellidoPaterno.getText().trim();
        String materno = txtApellidoMaterno.getText().trim();
        String cmp = txtCmp.getText().trim();

        String sexo = (String) cboSexo.getSelectedItem();

        // VALIDACIONES

        if (dni.isEmpty() || nombres.isEmpty()
                || paterno.isEmpty() || materno.isEmpty()
                || cmp.isEmpty()) {

            Mensajes.advertencia(
                this,
                "Complete todos los campos obligatorios"
            );

            return;
        }

        if (!dni.matches("\\d{8}")) {

            Mensajes.advertencia(
                this,
                "El DNI debe contener exactamente 8 números"
            );

            return;
        }

        if (obtenerEspecialidades().isEmpty()) {

            Mensajes.advertencia(
                this,
                "Seleccione al menos una especialidad"
            );

            return;
        }

        try {

            Date fechaSeleccionada =
                (Date) spFechaNacimiento.getValue();

            LocalDate fechaNacimiento =
                new java.sql.Date(
                    fechaSeleccionada.getTime()
                ).toLocalDate();

            if (fechaNacimiento.isAfter(LocalDate.now())) {

                Mensajes.advertencia(
                    this,
                    "La fecha de nacimiento no puede ser futura"
                );

                return;
            }

            Medico medico = new Medico(
                dni,
                nombres,
                paterno,
                materno,
                fechaNacimiento,
                sexo,
                cmp
            );

            medico.setEspecialidades(obtenerEspecialidades());

            boolean correcto;

            if (medicoEditar == null) {

                medico.setActivo(true);

                MedicoDao.registrar(medico);
                correcto = true;

            } else {

                medico.setIdMedico(
                    medicoEditar.getIdMedico()
                );

                medico.setActivo(
                    medicoEditar.isActivo()
                );

                correcto = MedicoDao.actualizar(medico);
            }

            if (correcto) {

                Mensajes.informar(
                    this,
                    medicoEditar == null
                        ? "Médico registrado correctamente"
                        : "Médico actualizado correctamente"
                );

                dispose();

            } else {

                Mensajes.advertencia(
                    this,
                    "No se pudo guardar el médico"
                );
            }

        } catch (SQLException e) {

            Mensajes.error(
                this,
                "Error al guardar médico: " + e.getMessage()
            );

        } catch (IllegalArgumentException e) {

            Mensajes.error(
                this,
                "Verifique los datos ingresados: " + e.getMessage()
            );
        }
    }
}
