
package vista;

import java.util.ArrayList;
import java.util.List;
import java.awt.*;
import java.net.URL;
import javax.swing.*;
import util.Iconos;
import modelo.Receta;
import modelo.DetalleReceta;
import modelo.Medicamento;
import util.Mensajes;

public class VentanaPrincipal extends JFrame {

	private List<Atencion> atenciones = new ArrayList<>();
	private List<Receta> recetas = new ArrayList<>();
	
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
        //pestanas.addTab("Consultorios", Iconos.cargar("building-2"), gestionConsultorios);
        //pestanas.addTab("Citas", Iconos.cargar("calendar-check"), crearPanel("Gestion de Citas"));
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

   
    
  //CONSULTAR LAS ATENCIONES MEDICAS A UN PACIENTE - RF 28 

private JPanel panelRF28() {
    JPanel p = new JPanel(new FlowLayout());
    JTextField txtDni = new JTextField(10);
    JButton btn = new JButton("Buscar atenciones");

    btn.addActionListener(e -> {
        String dni = txtDni.getText().trim();
        if (!Persona.validarDNI(dni)) {
            Mensajes.advertencia(VentanaPrincipal.this, "DNI de 8 dígitos");
            return;
        }
        String res = "";
        for (Atencion a : atenciones) {
            if (a.getCita() != null && a.getCita().getPaciente() != null
                    && dni.equals(a.getCita().getPaciente().getDni())
                    && "ATENDIDA".equalsIgnoreCase(a.getCita().getEstado())) {
                res += a.getFechaAtencion() + " - " + a.getMotivo() + "\n";
            }
        }
        Mensajes.informar(VentanaPrincipal.this, res.isEmpty() ? "Sin atenciones realizadas" : res);
    });

    p.add(new JLabel("DNI:"));
    p.add(txtDni);
    p.add(btn);
    return p;
}

//Dosis, frecuencia y duración de medicamento recetado - RF36
private JPanel panelRF36() {
    JPanel p = new JPanel(new FlowLayout());
    JTextField txtMed = new JTextField(10);
    JTextField txtDosis = new JTextField(8);
    JTextField txtFreq = new JTextField(8);
    JTextField txtDur = new JTextField(8);
    JButton btn = new JButton("Guardar detalle");

    btn.addActionListener(e -> {
        if (txtMed.getText().trim().isEmpty() || txtDosis.getText().trim().isEmpty()
                || txtFreq.getText().trim().isEmpty() || txtDur.getText().trim().isEmpty()) {
            Mensajes.advertencia(VentanaPrincipal.this, "Complete todos los campos");
            return;
        }
        if (recetas.isEmpty()) {
            Mensajes.advertencia(VentanaPrincipal.this, "No hay receta activa");
            return;
        }
        Medicamento m = new Medicamento(txtMed.getText().trim());
        Receta r = recetas.get(recetas.size() - 1);
        r.agregarDetalle(new DetalleReceta(r, m, txtDosis.getText().trim(), txtFreq.getText().trim(), txtDur.getText().trim()));
        Mensajes.informar(VentanaPrincipal.this, "Detalle agregado a la receta");
    });

    p.add(new JLabel("Med:")); p.add(txtMed);
    p.add(new JLabel("Dosis:")); p.add(txtDosis);
    p.add(new JLabel("Frec:")); p.add(txtFreq);
    p.add(new JLabel("Dur:")); p.add(txtDur);
    p.add(btn);
    return p;
}
}
