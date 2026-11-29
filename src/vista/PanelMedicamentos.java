package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.MedicamentoDAO;
import modelo.Medicamento;
import util.Iconos;
import util.Mensajes;
import util.Tablas;

public class PanelMedicamentos extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color AZUL = new Color(25, 70, 100);
    private static final String[] COLUMNAS = {"ID", "Descripcion"};

    private JTextField txtBuscar = new JTextField();
    private DefaultTableModel modelo = crearModelo();
    private JTable tabla;
    private final MedicamentoDAO medicamentoDAO = new MedicamentoDAO();
    private List<Medicamento> medicamentos = new java.util.ArrayList<>();

    public PanelMedicamentos() {
        System.out.println("Iniciando PanelMedicamentos");

        setLayout(new BorderLayout(10, 15));
        setBackground(new Color(245, 248, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titulo = new JLabel("GESTION DE MEDICAMENTOS");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(AZUL);
        add(titulo, BorderLayout.NORTH);

        System.out.println("Creando panel de búsqueda");

        add(crearPanelBusqueda(), BorderLayout.CENTER);

        System.out.println("Ejecutando búsqueda inicial");

        buscarMedicamentos();

        System.out.println("PanelMedicamentos construido");
    }

    // RF-39: Panel de búsqueda de medicamentos por descripción

    private JPanel crearPanelBusqueda() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        txtBuscar.setPreferredSize(new Dimension(380, 30));

        JButton btnBuscar = new JButton("Buscar", Iconos.cargar("search"));
        JButton btnLimpiar = new JButton("Limpiar", Iconos.cargar("eraser"));
        JButton btnAgregar = new JButton("Añadir", Iconos.cargar("plus"));
        JButton btnEditar = new JButton("Editar", Iconos.cargar("pencil"));

        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filtro.add(util.Formularios.campo("Descripcion", txtBuscar));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 18));
        botones.add(btnBuscar);
        botones.add(btnLimpiar);
        botones.add(btnAgregar);
        botones.add(btnEditar);

        filtro.add(botones);

        tabla = new JTable(modelo);
        Tablas.configurar(tabla, new int[]{80, 520});

        panel.add(filtro, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> buscarMedicamentos());

        txtBuscar.addActionListener(e -> buscarMedicamentos());

        btnLimpiar.addActionListener(e -> {
            txtBuscar.setText("");
            buscarMedicamentos();
        });

        btnAgregar.addActionListener(e -> {
            FormularioMedicamento formulario = new FormularioMedicamento(
                    SwingUtilities.getWindowAncestor(this)
            );
            formulario.setVisible(true);
            buscarMedicamentos();
        });
        btnEditar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) {
                Mensajes.error(this, "Seleccione un medicamento para editar.");
                return;
            }
            fila = tabla.convertRowIndexToModel(fila);
            Medicamento medicamento = medicamentos.get(fila);
            FormularioMedicamento formulario = new FormularioMedicamento(
                    SwingUtilities.getWindowAncestor(this),
                    medicamento
            );
            formulario.setVisible(true);
            buscarMedicamentos();
        });
        return panel;
    }


    
    // RF-39: búsqueda

    private void buscarMedicamentos() {
        try {
            String filtro = txtBuscar.getText();
            medicamentos = medicamentoDAO.buscarMedicamentos(filtro);
            llenar(modelo, medicamentos);
        } catch (Exception e) {
            Mensajes.error(this, "Error al buscar medicamentos: " + e.getMessage());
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

    private static void llenar(DefaultTableModel modelo, List<Medicamento> lista) {
        modelo.setRowCount(0);
        for (Medicamento m : lista) {
            modelo.addRow(new Object[]{m.getIdMedicamento(), m.getDescripcion()});
        }
    }


}
