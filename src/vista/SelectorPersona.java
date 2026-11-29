
package vista;

import util.Iconos;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import modelo.Persona;
import util.Tablas;

public class SelectorPersona<T extends Persona> extends JDialog {

    private static final long serialVersionUID = 1L;
    private JTextField txtBuscar = new JTextField(25);
    private DefaultTableModel modelo;
    private JTable tabla;
    private List<T> personas;
    private List<T> filtrados;
    private T seleccionado;

    public SelectorPersona(Window padre, String titulo, List<T> personas) {
        super(padre, titulo, ModalityType.APPLICATION_MODAL);
        Iconos.configurarVentana(this, "selector-persona");
        this.personas = personas;

        setSize(600, 450);
        setLocationRelativeTo(padre);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel superior = new JPanel(new BorderLayout(5, 5));
        superior.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        superior.add(lblTitulo, BorderLayout.NORTH);
        superior.add(txtBuscar, BorderLayout.CENTER);
        txtBuscar.setToolTipText("Buscar por DNI o nombres");
        add(superior, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new String[]{"DNI", "Nombres"}, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Tablas.configurar(tabla, new int[]{110, 400});

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        add(scroll, BorderLayout.CENTER);

        JButton btnCancelar = new JButton("Cancelar", Iconos.cargar("circle-x"));
        JButton btnSeleccionar = new JButton("Seleccionar", Iconos.cargar("check-circle"));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        botones.add(btnCancelar);
        botones.add(btnSeleccionar);
        add(botones, BorderLayout.SOUTH);

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                mostrarPersonas();
            }
            public void removeUpdate(DocumentEvent e) {
                mostrarPersonas();
            }
            public void changedUpdate(DocumentEvent e) {
                mostrarPersonas();
            }
        });

        btnCancelar.addActionListener(e -> dispose());
        btnSeleccionar.addActionListener(e -> seleccionar());

        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2)
                    seleccionar();
            }
        });

        mostrarPersonas();
    }

    private void mostrarPersonas() {
        filtrados = Persona.buscarPersonas(personas, txtBuscar.getText().trim());
        modelo.setRowCount(0);

        for (T p : filtrados) {
            modelo.addRow(new Object[]{p.getDni(), p.getNombreCompleto()});
        }
    }

    private void seleccionar() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro");
            return;
        }
        seleccionado = filtrados.get(tabla.convertRowIndexToModel(fila));
        dispose();
    }

    public T getSeleccionado() {
        return seleccionado;
    }
}
