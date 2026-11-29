package vista;

import util.Iconos;

import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.AtencionDAO;
import dao.DiagnosticoDAO;
import dao.MedicamentoDAO;
import modelo.*;
import util.Formularios;
import util.Mensajes;
import util.Tablas;

public class FormularioAtencion extends JDialog {

    private static final long serialVersionUID = 1L;

    private Cita cita;
    private boolean guardado = false;

    private JTextArea txtMotivo = new JTextArea();

    private JComboBox<Diagnostico> cbDiagnostico = new JComboBox<>();
    private DefaultListModel<Diagnostico> modeloDiagnosticos = new DefaultListModel<>();
    private JList<Diagnostico> listaDiagnosticos = new JList<>(modeloDiagnosticos);

    private JComboBox<Medicamento> cbMedicamento = new JComboBox<>();
    private JTextField txtDosis = new JTextField();
    private JTextField txtFrecuencia = new JTextField();
    private JSpinner spDuracion = new JSpinner(new SpinnerNumberModel(1, 1, 365, 1));

    private DefaultTableModel modeloReceta = new DefaultTableModel(
            new String[]{"Medicamento", "Dosis", "Frecuencia", "Duracion"}, 0
    ) {
        private static final long serialVersionUID = 1L;

        public boolean isCellEditable(int f, int c) {
            return false;
        }
    };

    private JTable tablaReceta = new JTable(modeloReceta);

    // Medicamentos agregados (la Receta y los detalles se arman al guardar)
    private static class ItemReceta {
        Medicamento medicamento;
        String dosis;
        String frecuencia;
        int duracion;

        ItemReceta(Medicamento medicamento, String dosis, String frecuencia, int duracion) {
            this.medicamento = medicamento;
            this.dosis = dosis;
            this.frecuencia = frecuencia;
            this.duracion = duracion;
        }
    }

    private List<ItemReceta> items = new ArrayList<>();

    public FormularioAtencion(Window padre, Cita cita) {

        super(padre, "Registrar atencion medica", ModalityType.APPLICATION_MODAL);
        Iconos.configurarVentana(this, "atencion");

        this.cita = cita;

        setSize(600, 750);
        setMinimumSize(new Dimension(550, 700));
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ENCABEZADO Y DATOS DE LA CITA
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBorder(BorderFactory.createEmptyBorder(20, 25, 15, 25));

        JPanel panelTitulo = new JPanel(new GridLayout(2, 1, 5, 5));

        JLabel titulo = new JLabel("Registrar atencion medica");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel descripcion = new JLabel("Complete los datos obligatorios (*)");

        panelTitulo.add(titulo);
        panelTitulo.add(descripcion);

        JTextField txtPaciente = new JTextField(cita.getPaciente().getNombreCompleto());
        JTextField txtMedico = new JTextField(cita.getMedico().getNombreCompleto());
        JTextField txtFecha = new JTextField(cita.getFecha().toString());
        JTextField txtHora = new JTextField(cita.getHora().toString());

        txtPaciente.setEditable(false);
        txtMedico.setEditable(false);
        txtFecha.setEditable(false);
        txtHora.setEditable(false);

        JPanel datos = new JPanel();
        datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));

        datos.add(Formularios.seccion("Datos de la cita"));
        datos.add(Formularios.fila("Paciente", txtPaciente, "Medico", txtMedico));
        datos.add(Formularios.fila("Fecha", txtFecha, "Hora", txtHora));

        encabezado.add(panelTitulo, BorderLayout.NORTH);
        encabezado.add(datos, BorderLayout.CENTER);

        add(encabezado, BorderLayout.NORTH);

        // PESTAÑAS
        JTabbedPane pestanas = new JTabbedPane();

        pestanas.addTab("Consulta", crearConsulta());
        pestanas.addTab("Diagnosticos", crearDiagnosticos());
        pestanas.addTab("Receta medica", crearReceta());

        JPanel panelPestanas = new JPanel(new BorderLayout());
        panelPestanas.setBorder(BorderFactory.createEmptyBorder(0, 25, 10, 25));
        panelPestanas.add(pestanas, BorderLayout.CENTER);

        add(panelPestanas, BorderLayout.CENTER);

        // BOTONES
        JButton btnCancelar = new JButton("Cancelar", Iconos.cargar("circle-x"));
        JButton btnGuardar = new JButton("Guardar atencion", Iconos.cargar("save"));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        botones.setBorder(BorderFactory.createEmptyBorder(5, 20, 10, 20));

        botones.add(btnCancelar);
        botones.add(btnGuardar);

        add(botones, BorderLayout.SOUTH);

        // EVENTOS
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> guardar());

        getRootPane().setDefaultButton(btnGuardar);

        cargarCatalogos();

        SwingUtilities.invokeLater(() -> txtMotivo.requestFocusInWindow());
    }

    // PESTAÑA CONSULTA
    private JPanel crearConsulta() {

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(Formularios.seccion("Datos de la consulta"), BorderLayout.NORTH);

        txtMotivo.setLineWrap(true);
        txtMotivo.setWrapStyleWord(true);
        txtMotivo.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel contenido = new JPanel(new BorderLayout(0, 5));
        contenido.add(new JLabel("Motivo de consulta *"), BorderLayout.NORTH);
        contenido.add(new JScrollPane(txtMotivo), BorderLayout.CENTER);

        panel.add(contenido, BorderLayout.CENTER);

        return panel;
    }

    // PESTAÑA DIAGNOSTICOS
    private JPanel crearDiagnosticos() {

        JPanel contenido = new JPanel(new BorderLayout(10, 10));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        cbDiagnostico.setRenderer((lista, valor, i, sel, foco) -> {
            JLabel lbl = (JLabel) new DefaultListCellRenderer()
                    .getListCellRendererComponent(lista, valor, i, sel, foco);

            if (valor != null)
                lbl.setText(valor.getDescripcion() + " - " + valor.getTipoDiagnostico());

            return lbl;
        });

        listaDiagnosticos.setCellRenderer((lista, valor, i, sel, foco) -> {
            JLabel lbl = (JLabel) new DefaultListCellRenderer()
                    .getListCellRendererComponent(lista, valor, i, sel, foco);

            if (valor != null)
                lbl.setText(valor.getDescripcion() + " - " + valor.getTipoDiagnostico());

            return lbl;
        });

        listaDiagnosticos.setLayoutOrientation(JList.VERTICAL);
        listaDiagnosticos.setFixedCellHeight(30);
        listaDiagnosticos.setVisibleRowCount(5);

        JPanel superior = new JPanel(new BorderLayout(8, 5));
        superior.add(Formularios.seccion("Diagnosticos de la atencion"), BorderLayout.NORTH);

        JPanel seleccion = new JPanel(new BorderLayout(8, 0));
        seleccion.add(cbDiagnostico, BorderLayout.CENTER);

        JButton btnAgregar = new JButton("Agregar", Iconos.cargar("plus"));
        seleccion.add(btnAgregar, BorderLayout.EAST);

        superior.add(seleccion, BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(5, 8));
        centro.add(new JLabel("Diagnosticos agregados"), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(listaDiagnosticos);
        scroll.setPreferredSize(new Dimension(500, 150));

        centro.add(scroll, BorderLayout.CENTER);

        JButton btnQuitar = new JButton("Quitar", Iconos.cargar("minus"));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnQuitar);

        contenido.add(superior, BorderLayout.NORTH);
        contenido.add(centro, BorderLayout.CENTER);
        contenido.add(botones, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> {
            Diagnostico d = (Diagnostico) cbDiagnostico.getSelectedItem();

            if (d == null) return;

            for (int i = 0; i < modeloDiagnosticos.size(); i++) {
                if (modeloDiagnosticos.get(i).getIdDiagnostico() == d.getIdDiagnostico()) {
                    Mensajes.advertencia(this, "El diagnostico ya fue agregado");
                    return;
                }
            }

            modeloDiagnosticos.addElement(d);
        });

        btnQuitar.addActionListener(e -> {
            int fila = listaDiagnosticos.getSelectedIndex();

            if (fila >= 0)
                modeloDiagnosticos.remove(fila);
        });

        return contenido;
    }

    // PESTAÑA RECETA MEDICA (RF-34)
    private JPanel crearReceta() {

        JPanel contenido = new JPanel(new BorderLayout(10, 10));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        cbMedicamento.setRenderer((lista, valor, i, sel, foco) -> {
            JLabel lbl = (JLabel) new DefaultListCellRenderer()
                    .getListCellRendererComponent(lista, valor, i, sel, foco);

            if (valor != null)
                lbl.setText(valor.getDescripcion());

            return lbl;
        });

        JPanel campos = new JPanel(new BorderLayout(0, 8));
        JPanel filas = new JPanel(new GridLayout(2, 1, 0, 5));

        filas.add(Formularios.fila(
                "Medicamento", cbMedicamento,
                "Duracion (dias)", spDuracion
        ));

        filas.add(Formularios.fila(
                "Dosis", txtDosis,
                "Frecuencia", txtFrecuencia
        ));

        campos.add(filas, BorderLayout.CENTER);

        Tablas.configurar(tablaReceta, new int[]{180, 120, 120, 90});

        JPanel centro = new JPanel(new BorderLayout(5, 8));
        centro.add(new JLabel("Medicamentos agregados"), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tablaReceta);
        scroll.setPreferredSize(new Dimension(500, 150));

        centro.add(scroll, BorderLayout.CENTER);

        JButton btnAgregar = new JButton("Agregar medicamento", Iconos.cargar("pill"));
        JButton btnQuitar = new JButton("Quitar", Iconos.cargar("minus"));


        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        botones.add(btnAgregar);
        botones.add(btnQuitar);

        contenido.add(campos, BorderLayout.NORTH);
        contenido.add(centro, BorderLayout.CENTER);
        contenido.add(botones, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> agregarMedicamento());

        btnQuitar.addActionListener(e -> {
            int fila = tablaReceta.getSelectedRow();

            if (fila >= 0) {
                items.remove(fila);
                modeloReceta.removeRow(fila);
            }
        });

        return contenido;
    }

    private void agregarMedicamento() {

        Medicamento m = (Medicamento) cbMedicamento.getSelectedItem();
        String dosis = txtDosis.getText().trim();
        String frecuencia = txtFrecuencia.getText().trim();
        int duracion = (int) spDuracion.getValue();

        if (m == null) {
            Mensajes.advertencia(this, "Seleccione un medicamento");
            return;
        }

        if (dosis.isEmpty() || dosis.length() > 100
                || frecuencia.isEmpty() || frecuencia.length() > 100) {
            Mensajes.advertencia(this, "Ingrese dosis y frecuencia (maximo 100 caracteres)");
            return;
        }

        for (ItemReceta it : items) {
            if (it.medicamento.getIdMedicamento() == m.getIdMedicamento()) {
                Mensajes.advertencia(this, "El medicamento ya fue agregado");
                return;
            }
        }


        items.add(new ItemReceta(m, dosis, frecuencia, duracion));

        modeloReceta.addRow(new Object[]{
                m.getDescripcion(), dosis, frecuencia, duracion + " dias"
        });

        txtDosis.setText("");
        txtFrecuencia.setText("");
        spDuracion.setValue(1);
    }

    // CARGAR DIAGNOSTICOS Y MEDICAMENTOS
    private void cargarCatalogos() {

        try {
            for (Diagnostico d : DiagnosticoDAO.listar())
                cbDiagnostico.addItem(d);

            for (Medicamento m : new MedicamentoDAO().listar())
                cbMedicamento.addItem(m);

        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar datos: " + e.getMessage());
        }
    }

    // GUARDAR ATENCION
    private void guardar() {

        try {
            String motivo = txtMotivo.getText().trim();

            if (motivo.isEmpty() || motivo.length() > 500) {
                Mensajes.advertencia(this, "Ingrese un motivo de hasta 500 caracteres");
                txtMotivo.requestFocusInWindow();
                return;
            }

            Atencion atencion = new Atencion(cita, LocalDate.now(), motivo);

            // RF-32
            for (int i = 0; i < modeloDiagnosticos.size(); i++) {
                atencion.agregarDiagnostico(modeloDiagnosticos.get(i));
            }

            // RF-34: la receta es opcional; si hay medicamentos se arma aqui
            Receta receta = null;

            if (!items.isEmpty()) {
                receta = new Receta(atencion, LocalDate.now());   // AJUSTAR al constructor real de Receta

                for (ItemReceta it : items) {
                    DetalleReceta d = new DetalleReceta(receta, it.medicamento, it.dosis, it.frecuencia, it.duracion);
                    receta.agregarDetalle(d);   // quitar esta línea si setReceta ya lo agrega a la lista
                }
            }

            AtencionDAO.registrar(atencion, receta);

            guardado = true;
            Mensajes.exito(this, "Atencion registrada correctamente");
            dispose();

        } catch (Exception e) {
            Mensajes.error(this, "Error: " + e.getMessage());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }
}