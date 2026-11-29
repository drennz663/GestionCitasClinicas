
package vista;

import java.awt.*;
import javax.swing.*;
import util.Iconos;

public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;
    private Color azul = new Color(25, 70, 100);

    public VentanaPrincipal() {
        setTitle("Sistema de Gestion Clinica");
        Iconos.configurarVentana(this, "clinica");
        setSize(1500, 850);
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


        pestanas.addTab("Inicio", Iconos.cargar("house"), new PanelInicio());
        pestanas.addTab("Pacientes", Iconos.cargar("users"), new PanelPacientes());
        pestanas.addTab("Medicos", Iconos.cargar("stethoscope"), new PanelMedicos());
        pestanas.addTab("Citas", Iconos.cargar("calendar-check"), new PanelCitas());
        pestanas.addTab("Diagnosticos", Iconos.cargar("clipboard-plus"), new PanelDiagnosticos());
        pestanas.addTab("Consultorios", Iconos.cargar("building-2"), new PanelConsultorios());
        pestanas.addTab("Historial", Iconos.cargar("file-heart"), new PanelHistorial());
        pestanas.addTab("Medicamentos",Iconos.cargar("pill"),new PanelMedicamentos());

        add(pestanas, BorderLayout.CENTER);
    }



}
