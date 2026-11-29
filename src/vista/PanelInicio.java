
package vista;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.CitaDAO;
import dao.InicioDAO;
import modelo.Cita;
import util.Iconos;
import util.Mensajes;
import util.Tablas;

public class PanelInicio extends JPanel {

    private static final long serialVersionUID = 1L;

    private JLabel lblPacientes = new JLabel("0");
    private JLabel lblMedicos = new JLabel("0");
    private JLabel lblCitas = new JLabel("0");
    private JLabel lblAtenciones = new JLabel("0");

    private DefaultTableModel modelo = new DefaultTableModel(
        new String[]{"Hora", "Paciente", "Medico", "Fecha", "Estado"}, 0
    ) {
        private static final long serialVersionUID = 1L;
        public boolean isCellEditable(int f, int c) { return false; }
    };

    public PanelInicio() {
        setLayout(new BorderLayout());
        setBackground(new Color(235, 246, 252));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(new Color(235, 246, 252));

        // BIENVENIDA
        JPanel bienvenida = new JPanel(new BorderLayout());
        bienvenida.setBackground(new Color(25, 70, 100));
        bienvenida.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        bienvenida.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        // ESTADISTICAS
        JPanel tarjetas = new JPanel(new GridLayout(1, 4, 15, 0));
        tarjetas.setOpaque(false);
        tarjetas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        tarjetas.add(tarjeta("Pacientes registrados", lblPacientes));
        tarjetas.add(tarjeta("Medicos activos", lblMedicos));
        tarjetas.add(tarjeta("Citas de hoy", lblCitas));
        tarjetas.add(tarjeta("Atenciones realizadas", lblAtenciones));

        contenido.add(tarjetas);
        contenido.add(Box.createVerticalStrut(25));

        // PROXIMAS CITAS
        JLabel tituloCitas = new JLabel("PROXIMAS CITAS");
        tituloCitas.setFont(new Font("SansSerif", Font.BOLD, 17));

        JButton btnActualizar = new JButton("Actualizar", Iconos.cargar("refresh-cw"));
        btnActualizar.addActionListener(e -> cargarDatos());

        JPanel encabezadoTabla = new JPanel(new BorderLayout());
        encabezadoTabla.setOpaque(false);
        encabezadoTabla.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        encabezadoTabla.add(tituloCitas, BorderLayout.WEST);
        encabezadoTabla.add(btnActualizar, BorderLayout.EAST);

        contenido.add(encabezadoTabla);
        contenido.add(Box.createVerticalStrut(10));

        JTable tabla = new JTable(modelo);
        Tablas.configurar(tabla, new int[]{80, 200, 200, 110, 120});

        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setPreferredSize(new Dimension(800, 250));
        scrollTabla.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));
        contenido.add(scrollTabla);

        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        
        tabla.setBackground(Color.WHITE);
        scrollTabla.getViewport().setBackground(Color.WHITE);

        cargarDatos();
    }

    // TARJETA DE ESTADISTICA
    private JPanel tarjeta(String nombre, JLabel valor) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 230)),
            BorderFactory.createEmptyBorder(18, 15, 18, 15)
        ));

        JLabel titulo = new JLabel(nombre);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 12));
        titulo.setForeground(new Color(80, 90, 100));

        valor.setFont(new Font("SansSerif", Font.BOLD, 30));
        valor.setForeground(new Color(25, 70, 100));

        panel.add(titulo, BorderLayout.NORTH);
        panel.add(valor, BorderLayout.CENTER);
        return panel;
    }

    // CARGAR ESTADISTICAS Y CITAS
    private void cargarDatos() {
        try {
            int[] datos = InicioDAO.resumen();

            lblPacientes.setText(String.valueOf(datos[0]));
            lblMedicos.setText(String.valueOf(datos[1]));
            lblCitas.setText(String.valueOf(datos[2]));
            lblAtenciones.setText(String.valueOf(datos[3]));

            modelo.setRowCount(0);

            List<Cita> citas = CitaDAO.listar();
            citas.sort(Comparator.comparing(
                c -> LocalDateTime.of(c.getFecha(), c.getHora())
            ));

            LocalDateTime ahora = LocalDateTime.now();
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            int total = 0;

            for (Cita c : citas) {
                if (!c.getEstado().equals("PROGRAMADA") &&
                    !c.getEstado().equals("CONFIRMADA")) continue;

                if (LocalDateTime.of(c.getFecha(), c.getHora()).isBefore(ahora))
                    continue;

                modelo.addRow(new Object[]{
                    c.getHora(),
                    c.getPaciente().getNombreCompleto(),
                    c.getMedico().getNombreCompleto(),
                    c.getFecha().format(formato),
                    c.getEstado()
                });

                total++;
                if (total == 7) break;
            }

        } catch (Exception e) {
            Mensajes.error(this, "Error al cargar inicio: " + e.getMessage());
        }
    }
}
