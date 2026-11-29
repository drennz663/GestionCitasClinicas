
package vista;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import javax.swing.*;
import util.Iconos;

public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;
    private final Color azul = new Color(25, 70, 100);
    private final JTabbedPane pestanas = new JTabbedPane();
    private final List<Supplier<? extends JPanel>> modulos = new ArrayList<>();
    private final Set<Integer> modulosCargados = new HashSet<>();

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
        pestanas.setFont(new Font("SansSerif", Font.BOLD, 13));
        pestanas.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);

        registrarModulo("Inicio", "house", PanelInicio::new);
        registrarModulo("Consultorios", "building-2", PanelConsultorios::new);
        registrarModulo("Medicos", "stethoscope", PanelMedicos::new);
        registrarModulo("Medicamentos", "pill", PanelMedicamentos::new);
        registrarModulo("Diagnosticos", "clipboard-plus", PanelDiagnosticos::new);
        registrarModulo("Pacientes", "users", PanelPacientes::new);
        registrarModulo("Historial", "file-heart", PanelHistorial::new);
        registrarModulo("Citas", "calendar-check", PanelCitas::new);
        registrarModulo("Reportes", "file-text", PanelReportes::new);

        add(pestanas, BorderLayout.CENTER);
        pestanas.addChangeListener(e -> cargarModuloSeleccionado());
        cargarModuloSeleccionado();
    }

    private void registrarModulo(String titulo, String icono, Supplier<? extends JPanel> constructor) {
        JPanel pendiente = new JPanel(new BorderLayout());
        pendiente.add(new JLabel("Selecciona esta pestaña para cargar el módulo", SwingConstants.CENTER),
                BorderLayout.CENTER);
        pestanas.addTab(titulo, Iconos.cargar(icono), pendiente);
        modulos.add(constructor);
    }

    private void cargarModuloSeleccionado() {
        int indice = pestanas.getSelectedIndex();
        if (indice < 0 || modulosCargados.contains(indice))
            return;

        JPanel modulo = modulos.get(indice).get();
        modulosCargados.add(indice);
        pestanas.setComponentAt(indice, modulo);
    }
}
