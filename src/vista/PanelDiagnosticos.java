package vista;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.DiagnosticoDAO;
import dao.DiagnosticoDAO.AtencionResumen;
import modelo.Diagnostico;
import util.Iconos;
import util.Mensajes;
import util.Tablas;

public class PanelDiagnosticos extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color AZUL = new Color(25, 70, 100);

    private static final String[] TIPOS = {"PRESUNTIVO", "DEFINITIVO", "DIFERENCIAL"};
    private static final String[] COLUMNAS = {"ID", "Descripcion", "Tipo"};

    // RF-30
    private JTextField txtDescripcion = new JTextField();
    private JComboBox<String> cboTipo = new JComboBox<>(TIPOS);
    private DefaultTableModel modeloCatalogo = crearModelo();

    // RF-33
    private JComboBox<AtencionResumen> cboAtenciones = new JComboBox<>();
    private JLabel lblDetalle = new JLabel(" ");
    private DefaultTableModel modeloAtencion = crearModelo();
    //RF - 31
    private JTable tabla;

    public PanelDiagnosticos() { 
        setLayout(new BorderLayout(10, 15));
        setBackground(new Color(245, 248, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titulo = new JLabel("GESTION DE DIAGNOSTICOS");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(AZUL);
        add(titulo, BorderLayout.NORTH);

        JTabbedPane secciones = new JTabbedPane();
        secciones.setFont(new Font("SansSerif", Font.BOLD, 12));
        secciones.addTab("Registrar diagnostico", crearPanelRegistro());
        secciones.addTab("Diagnosticos por atencion", crearPanelConsulta());
        add(secciones, BorderLayout.CENTER);

        cargarCatalogo();
        cargarAtenciones();
    }

    // registro
    private JPanel crearPanelRegistro() {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        txtDescripcion.setPreferredSize(new Dimension(380, 30));
        cboTipo.setPreferredSize(new Dimension(150, 30));

        JButton btnGuardar = new JButton("Guardar", Iconos.cargar("save"));
        JButton btnRecargar = new JButton(Iconos.cargar("refresh-cw"));
        JButton btnModificar = new JButton("Modificar", Iconos.cargar("pencil"));
        btnRecargar.setToolTipText("Recargar catalogo de diagnosticos");

        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        formulario.add(util.Formularios.campo("Descripcion", txtDescripcion));
        formulario.add(util.Formularios.campo("Tipo", cboTipo));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 18));
        botones.add(btnGuardar);
        botones.add(btnRecargar);
        botones.add(btnModificar);
        formulario.add(botones);

        JTable tabla = new JTable(modeloCatalogo);
        Tablas.configurar(tabla, new int[]{60, 500, 120});

        panel.add(formulario, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnGuardar.addActionListener(e -> registrarDiagnostico());
        txtDescripcion.addActionListener(e -> registrarDiagnostico());
        btnRecargar.addActionListener(e -> cargarCatalogo());
        btnModificar.addActionListener(e -> modificarDiagnostico());
        return panel;
    }

    private void registrarDiagnostico() {
        try {
            Diagnostico d = new Diagnostico(txtDescripcion.getText(), (String) cboTipo.getSelectedItem());
            DiagnosticoDAO.registrar(d);
            Mensajes.exito(this, "Diagnostico registrado(ID " + d.getIdDiagnostico() + ")");
            txtDescripcion.setText("");
            cargarCatalogo();
        } catch (IllegalArgumentException e) {
            Mensajes.advertencia(this, e.getMessage());
        } catch (Exception e) {
            Mensajes.error(this, "Error al registrar diagnostico: " + e.getMessage());
        }
    }

    private void cargarCatalogo() {
        try {
            llenar(modeloCatalogo, DiagnosticoDAO.listar());
        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar diagnosticos: " + e.getMessage());
        }
    }

    // ---------- RF-33: CONSULTAR POR ATENCION ----------
    private JPanel crearPanelConsulta() {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        cboAtenciones.setPreferredSize(new Dimension(520, 30));
        JButton btnConsultar = new JButton("Consultar", Iconos.cargar("search"));
        JButton btnRecargar = new JButton(Iconos.cargar("refresh-cw"));
        btnRecargar.setToolTipText("Recargar atenciones");

        JPanel selector = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));

        JPanel campoAtencion = util.Formularios.campo("Atencion", cboAtenciones);
        campoAtencion.setPreferredSize(new Dimension(550, 65));
        campoAtencion.setMaximumSize(new Dimension(550, 65));

        cboAtenciones.setPreferredSize(new Dimension(550, 30));

        selector.add(campoAtencion);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 18));
        botones.add(btnConsultar);
        botones.add(btnRecargar);
        selector.add(botones);

        lblDetalle.setFont(new Font("SansSerif", Font.ITALIC, 12));

        JPanel superior = new JPanel(new BorderLayout());
        superior.add(selector, BorderLayout.NORTH);
        superior.add(lblDetalle, BorderLayout.SOUTH);

        JTable tabla = new JTable(modeloAtencion);
        Tablas.configurar(tabla, new int[]{60, 500, 120});

        panel.add(superior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnConsultar.addActionListener(e -> consultarDiagnosticos());
        cboAtenciones.addActionListener(e -> consultarDiagnosticos());
        btnRecargar.addActionListener(e -> cargarAtenciones());
        return panel;
    }

    private void cargarAtenciones() {
        try {
            cboAtenciones.removeAllItems();
            for (AtencionResumen a : DiagnosticoDAO.listarAtenciones()) {
                cboAtenciones.addItem(a);
            }
        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar atenciones: " + e.getMessage());
        }
    }

    private void consultarDiagnosticos() {
        AtencionResumen a = (AtencionResumen) cboAtenciones.getSelectedItem();
        if (a == null) {
            modeloAtencion.setRowCount(0);
            lblDetalle.setText(" ");
            return;
        }
        try {
            List<Diagnostico> lista = DiagnosticoDAO.listarPorAtencion(a.idAtencion());
            llenar(modeloAtencion, lista);
            lblDetalle.setText("Motivo: " + a.motivo() + "  |  Diagnosticos registrados: " + lista.size());
            if (lista.isEmpty()) {
                Mensajes.informar(this, "La atencion seleccionada no tiene diagnosticos registrados");
            }
        } catch (Exception e) {
            Mensajes.error(this, "Error al consultar diagnosticos: " + e.getMessage());
        }
    }
    private static DefaultTableModel crearModelo() {
        return new DefaultTableModel(COLUMNAS, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private static void llenar(DefaultTableModel modelo, List<Diagnostico> lista) {
        modelo.setRowCount(0);
        for (Diagnostico d : lista) {
            modelo.addRow(new Object[]{d.getIdDiagnostico(), d.getDescripcion(), d.getTipoDiagnostico()});
        }
    }


    // ******* RF-31: Modificar la descripción ***********
    private void modificarDiagnostico() { 
        int fila = tabla.getSelectedRow();
        if (fila == -1) { 
            Mensajes.advertencia(this, "Seleccione un diagnostico.");
            return;
        }
        try {
            int id = (int) modeloCatalogo.getValueAt(fila, 0);
            Diagnostico d = new Diagnostico(txtDescripcion.getText(), (String) cboTipo.getSelectedItem());
            d.setIdDiagnostico(id); 

            if (DiagnosticoDAO.modificar(d)) {
                Mensajes.exito(this, "Diagnostico modificado.");
                txtDescripcion.setText("");
                cargarCatalogo(); 
            } else {
                Mensajes.advertencia(this, "No se pudo modificar el diagnostico.");
            }
        } catch (Exception e) {
            Mensajes.error(this, "Error al modificar: " + e.getMessage());
        }
    }
}
