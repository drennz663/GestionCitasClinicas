
package vista;

import java.awt.*;

import java.net.URL;
import javax.swing.*;
import util.Iconos;

public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;
    private Color azul = new Color(25, 70, 100);

    public VentanaPrincipal() {
        setTitle("Sistema de Gestion Clinica");
        setSize(1200, 700);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ENCABEZADO
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(azul);
        encabezado.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titulo = new JLabel("SISTEMA DE GESTION CLINICA");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("Administracion de pacientes y servicios medicos");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(210, 230, 240));

        encabezado.add(titulo, BorderLayout.NORTH);
        encabezado.add(subtitulo, BorderLayout.SOUTH);
        add(encabezado, BorderLayout.NORTH);

        // PESTAÑAS
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("SansSerif", Font.BOLD, 13));
        pestanas.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);

        JTabbedPane gestionConsultorios = new JTabbedPane();
        //gestionConsultorios.addTab("Consultorios", crearPanel("Gestion de Consultorios"));
        //gestionConsultorios.addTab("Horarios", crearPanel("Gestion de Horarios"));
        //gestionConsultorios.addTab("Turnos", crearPanel("Gestion de Turnos"));

        pestanas.addTab("Inicio", Iconos.cargar("house"), crearInicio());
        pestanas.addTab("Pacientes", Iconos.cargar("users"), new PanelPacientes());
        pestanas.addTab("Medicos", Iconos.cargar("stethoscope"), new PanelMedicos());
        pestanas.addTab("Citas", Iconos.cargar("calendar-check"), new PanelCitas());
        pestanas.addTab("Diagnosticos", Iconos.cargar("clipboard-plus"), new PanelDiagnosticos());
        //pestanas.addTab("Consultorios", Iconos.cargar("building-2"), gestionConsultorios);
       //pestanas.addTab("Atenciones", Iconos.cargar("clipboard-plus"), crearPanel("Gestion de Atenciones"));
        //pestanas.addTab("Historial", Iconos.cargar("file-heart"), crearPanel("Historial Clinico"));
        //pestanas.addTab("Recetas", Iconos.cargar("pill"), crearPanel("Gestion de Recetas"));

        add(pestanas, BorderLayout.CENTER);
    }

    // PANTALLA DE INICIO CON IMAGEN
    private JPanel crearInicio() {
        JPanel panel = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;
            private URL ruta = getClass().getResource("/recursos/imagenes/fondo_clinica.jpg");
            private Image imagen = ruta != null ? new ImageIcon(ruta).getImage() : null;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (imagen != null) {
                    g.drawImage(imagen, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(235, 246, 252));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        JLabel bienvenida = new JLabel("BIENVENIDO AL SISTEMA CLINICO", SwingConstants.CENTER);
        bienvenida.setFont(new Font("SansSerif", Font.BOLD, 30));
        bienvenida.setForeground(azul);

        JPanel superior = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 30));
        superior.setOpaque(false);
        superior.add(bienvenida);

        panel.add(superior, BorderLayout.NORTH);
        return panel;
    }

}
