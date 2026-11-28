
package vista;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;

import dao.MedicoDao;
import modelo.Medico;
import modelo.Especialidad;
import util.Iconos;
import util.Tablas;
import util.Mensajes;

public class PanelMedicos extends JPanel {

    private static final long serialVersionUID = 1L;

    private DefaultTableModel modelo;
    private JTable tabla;

    private List<Medico> medicos = new ArrayList<>();

    // BUSCADOR
    private JTextField txtBuscar = new JTextField(25) {
        private static final long serialVersionUID = 1L;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (getText().isEmpty()) {
                g.setColor(Color.GRAY);
                g.setFont(getFont());
                g.drawString(
                    "Buscar por DNI, nombres o CMP...",
                    8,
                    getHeight() / 2 + 5
                );
            }
        }
    };

    public PanelMedicos() {

        setLayout(new BorderLayout(10, 15));
        setBackground(new Color(245, 248, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // TITULO
        JLabel titulo = new JLabel("GESTION DE MEDICOS");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(new Color(25, 70, 100));

        // BUSCADOR
        JPanel buscador = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 0, 0)
        );
        buscador.setOpaque(false);

        txtBuscar.setPreferredSize(new Dimension(280, 28));
        buscador.add(txtBuscar);

        // BOTONES
        JButton btnAgregar = new JButton(
            "Agregar", Iconos.cargar("plus")
        );

        JButton btnEditar = new JButton(
            "Editar", Iconos.cargar("pencil")
        );

        JButton btnEliminar = new JButton(
            "Eliminar", Iconos.cargar("trash-2")
        );

        JButton btnRecargar = new JButton(
            Iconos.cargar("refresh-cw")
        );
        JButton btnActivar = new JButton(
        	    "Activar", Iconos.cargar("check-circle")
        	);

        btnAgregar.setPreferredSize(new Dimension(110, 28));
        btnEditar.setPreferredSize(new Dimension(100, 28));
        btnEliminar.setPreferredSize(new Dimension(110, 28));
        btnRecargar.setPreferredSize(new Dimension(42, 28));

        btnRecargar.setToolTipText("Recargar lista de médicos");

        JPanel botones = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        botones.setOpaque(false);

        botones.add(btnAgregar);
        botones.add(btnEditar);
        botones.add(btnEliminar);
        botones.add(btnActivar);
        botones.add(btnRecargar);

        // HERRAMIENTAS
        JPanel herramientas = new JPanel(
            new BorderLayout(10, 0)
        );
        herramientas.setOpaque(false);

        herramientas.add(buscador, BorderLayout.WEST);
        herramientas.add(botones, BorderLayout.EAST);

        // PANEL SUPERIOR
        JPanel superior = new JPanel(
            new BorderLayout(10, 15)
        );
        superior.setOpaque(false);

        superior.add(titulo, BorderLayout.NORTH);
        superior.add(herramientas, BorderLayout.SOUTH);

        add(superior, BorderLayout.NORTH);

        // TABLA
        String[] columnas = {
            "ID",
            "DNI",
            "Nombres",
            "Apellido Paterno",
            "Apellido Materno",
            "Fecha Nacimiento",
            "Sexo",
            "CMP",
            "Especialidades",
            "Estado"
        };

        modelo = new DefaultTableModel(columnas, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(
                int fila, int columna
            ) {
                return false;
            }
        };

        tabla = new JTable(modelo);

        int[] anchos = {
            50, 100, 140, 150, 150,
            140, 60, 100, 250, 80
        };

        Tablas.configurar(tabla, anchos);

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // EVENTOS
        btnAgregar.addActionListener(e -> agregarMedico());

        btnEditar.addActionListener(e -> editarMedico());

        btnEliminar.addActionListener(e -> eliminarMedico());

        btnRecargar.addActionListener(e -> cargarMedicos());
        
        btnActivar.addActionListener(e -> activarMedico());

        // BUSQUEDA EN TIEMPO REAL
        txtBuscar.getDocument().addDocumentListener(
            new DocumentListener() {

                public void insertUpdate(DocumentEvent e) {
                    mostrarMedicos();
                }

                public void removeUpdate(DocumentEvent e) {
                    mostrarMedicos();
                }

                public void changedUpdate(DocumentEvent e) {
                    mostrarMedicos();
                }
            }
        );

        cargarMedicos();
    }

    // CARGAR MEDICOS DESDE LA BD
    private void cargarMedicos() {

        try {
            medicos = MedicoDao.listar();
            mostrarMedicos();

        } catch (SQLException e) {
            Mensajes.error(
                this,
                "Error al cargar médicos: " + e.getMessage()
            );
        }
    }

    // MOSTRAR MEDICOS
    private void mostrarMedicos() {

        String buscar = txtBuscar.getText()
            .trim()
            .toLowerCase();

        modelo.setRowCount(0);

        for (Medico m : medicos) {

            String dni = m.getDni() == null
                ? ""
                : m.getDni().toLowerCase();

            String nombres = m.getNombres() == null
                ? ""
                : m.getNombres().toLowerCase();

            String apellidoPaterno = m.getApellidoPaterno() == null
                ? ""
                : m.getApellidoPaterno().toLowerCase();

            String apellidoMaterno = m.getApellidoMaterno() == null
                ? ""
                : m.getApellidoMaterno().toLowerCase();

            String cmp = m.getCmp() == null
                ? ""
                : m.getCmp().toLowerCase();

            String especialidades = m.getEspecialidades()
                .stream()
                .map(Especialidad::getDescripcion)
                .collect(Collectors.joining(", "));

            String especialidadesBuscar =
                especialidades.toLowerCase();

            // FILTRAR POR DNI, NOMBRES, APELLIDOS, CMP O ESPECIALIDAD
            boolean coincide =
                dni.contains(buscar)
                || nombres.contains(buscar)
                || apellidoPaterno.contains(buscar)
                || apellidoMaterno.contains(buscar)
                || cmp.contains(buscar)
                || especialidadesBuscar.contains(buscar);

            if (!coincide) {
                continue;
            }

            modelo.addRow(new Object[]{

                m.getIdMedico(),
                m.getDni(),
                m.getNombres(),
                m.getApellidoPaterno(),
                m.getApellidoMaterno(),
                m.getFechaNacimiento(),
                m.getSexo(),
                m.getCmp(),
                especialidades,
                m.isActivo() ? "Activo" : "Inactivo"
            });
        }
    }

    // AGREGAR MEDICO
    private void agregarMedico() {

        FormularioMedico formulario =
            new FormularioMedico(
                SwingUtilities.getWindowAncestor(this),
                null
            );

        formulario.setVisible(true);

        cargarMedicos();
    }

    // EDITAR MEDICO
    private void editarMedico() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {

            Mensajes.advertencia(
                this,
                "Seleccione un médico para editar"
            );

            return;
        }

        int id = (int) tabla.getValueAt(fila, 0);

        Medico seleccionado = null;

        for (Medico m : medicos) {

            if (m.getIdMedico() == id) {
                seleccionado = m;
                break;
            }
        }

        if (seleccionado == null) {

            Mensajes.error(
                this,
                "Médico no encontrado"
            );

            return;
        }

        FormularioMedico formulario =
            new FormularioMedico(
                SwingUtilities.getWindowAncestor(this),
                seleccionado
            );

        formulario.setVisible(true);

        cargarMedicos();
    }

    // ELIMINAR MEDICO
    private void eliminarMedico() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {

            Mensajes.advertencia(
                this,
                "Seleccione un médico para desactivar"
            );

            return;
        }

        int id = (int) tabla.getValueAt(fila, 0);

        Medico seleccionado = buscarMedico(id);

        if (seleccionado == null) {
            Mensajes.error(this, "Médico no encontrado");
            return;
        }

        if (!seleccionado.isActivo()) {

            Mensajes.advertencia(
                this,
                "El médico ya se encuentra inactivo"
            );

            return;
        }

        if (Mensajes.confirmar(
            this,
            "¿Desea desactivar al médico seleccionado?"
        )) {

            try {

                boolean resultado = MedicoDao.desactivar(id);

                if (resultado) {

                    Mensajes.informar(
                        this,
                        "Médico desactivado correctamente"
                    );

                    cargarMedicos();

                } else {

                    Mensajes.advertencia(
                        this,
                        "No se pudo desactivar al médico"
                    );
                }

            } catch (SQLException e) {

                Mensajes.error(
                    this,
                    "Error al desactivar médico: " + e.getMessage()
                );
            }
        }
    }
    // ACTIVAR MEDICO

    private void activarMedico() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {

            Mensajes.advertencia(
                this,
                "Seleccione un médico para activar"
            );

            return;
        }

        int id = (int) tabla.getValueAt(fila, 0);

        Medico seleccionado = buscarMedico(id);

        if (seleccionado == null) {
            Mensajes.error(this, "Médico no encontrado");
            return;
        }

        if (seleccionado.isActivo()) {

            Mensajes.advertencia(
                this,
                "El médico ya se encuentra activo"
            );

            return;
        }

        if (Mensajes.confirmar(
            this,
            "¿Desea activar nuevamente a este médico?"
        )) {

            try {

                boolean resultado = MedicoDao.activar(id);

                if (resultado) {

                    Mensajes.informar(
                        this,
                        "Médico activado correctamente"
                    );

                    cargarMedicos();

                } else {

                    Mensajes.advertencia(
                        this,
                        "No se pudo activar al médico"
                    );
                }

            } catch (SQLException e) {

                Mensajes.error(
                    this,
                    "Error al activar médico: " + e.getMessage()
                );
            }
        }
    }

    // BUSCAR MEDICO POR ID

    private Medico buscarMedico(int id) {

        for (Medico m : medicos) {

            if (m.getIdMedico() == id) {
                return m;
            }
        }

        return null;
    }

}
