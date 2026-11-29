
package vista;

import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.*;
import dao.*;
import dao.DiagnosticoDAO.AtencionResumen;
import interfaces.Consultable;
import interfaces.Reporteable;
import modelo.*;
import util.Iconos;
import util.Mensajes;
import java.time.format.DateTimeFormatter;

public class PanelReportes extends JPanel implements Reporteable {

	private static final long serialVersionUID = 1L;

	private JComboBox<String> cbReporte = new JComboBox<>(new String[] { "Pacientes", "Medicos", "Citas",
			"Atenciones medicas", "Diagnosticos", "Recetas medicas", "Historiales clinicos", "Estadisticas de citas",
			"Diagnosticos mas frecuentes", "Atenciones por medico" });

	private JTextArea txtReporte = new JTextArea();

	public PanelReportes() {
		setLayout(new BorderLayout(10, 15));
		setBackground(new Color(235, 246, 252));
		setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

		JLabel titulo = new JLabel("GESTION DE REPORTES");
		titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
		titulo.setForeground(new Color(25, 70, 100));

		cbReporte.setPreferredSize(new Dimension(230, 30));
		JButton btnGenerar = new JButton("Generar reporte", Iconos.cargar("file-text"));
		JButton btnImprimir = new JButton("Imprimir", Iconos.cargar("printer"));

		JPanel opciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
		opciones.setOpaque(false);
		opciones.add(new JLabel("Tipo de reporte:"));
		opciones.add(cbReporte);
		opciones.add(btnGenerar);
		opciones.add(btnImprimir);

		JPanel superior = new JPanel(new BorderLayout(0, 10));
		superior.setOpaque(false);
		superior.add(titulo, BorderLayout.NORTH);
		superior.add(opciones, BorderLayout.SOUTH);
		add(superior, BorderLayout.NORTH);

		txtReporte.setEditable(false);
		txtReporte.setFont(new Font("Monospaced", Font.PLAIN, 13));
		txtReporte.setMargin(new Insets(20, 20, 20, 20));
		txtReporte.setText("Seleccione un tipo de reporte y presione Generar reporte.");

		JScrollPane scroll = new JScrollPane(txtReporte);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		add(scroll, BorderLayout.CENTER);

		btnGenerar.addActionListener(e -> {
			String tipo = (String) cbReporte.getSelectedItem();
			btnGenerar.setEnabled(false);
			txtReporte.setText("Generando reporte...");

			SwingWorker<String, Void> worker = new SwingWorker<>() {
				@Override
				protected String doInBackground() throws Exception {
					return generarReporte(tipo);
				}

				@Override
				protected void done() {
					try {
						txtReporte.setText(get());
						txtReporte.setCaretPosition(0);
					} catch (Exception ex) {
						txtReporte.setText("");
						Mensajes.error(PanelReportes.this, "Error: " + ex.getMessage());
					} finally {
						btnGenerar.setEnabled(true);
					}
				}
			};
			worker.execute();
		});

		btnImprimir.addActionListener(e -> {
			try {
				txtReporte.print();
			} catch (Exception ex) {
				Mensajes.error(this, "Error al imprimir: " + ex.getMessage());
			}
		});
	}

	@Override
	public String generarReporte() {
		try {
			return generarReporte((String) cbReporte.getSelectedItem());
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	private String generarReporte(String tipo) throws Exception {
		switch (tipo) {
		case "Pacientes":
			return reportePacientes();
		case "Medicos":
			return reporteMedicos();
		case "Citas":
			return reporteCitas();
		case "Atenciones medicas":
			return reporteAtenciones();
		case "Diagnosticos":
			return reporteDiagnosticos();
		case "Recetas medicas":
			return reporteRecetas();
		case "Historiales clinicos":
			return reporteHistoriales();
		case "Estadisticas de citas":
			return reporteEstadisticasCitas();
		case "Diagnosticos mas frecuentes":
			return reporteDiagnosticosFrecuentes();
		case "Atenciones por medico":
			return reporteAtencionesPorMedico();
		default:
			return "Seleccione un reporte";
		}
	}

	// REPORTE DE PACIENTES
	private String reportePacientes() throws Exception {
		List<Paciente> pacientes = PacienteDAO.listar();
		StringBuilder texto = encabezado("REPORTE GENERAL DE PACIENTES", pacientes.size());

		for (Paciente p : pacientes) {
			Consultable consultable = p;
			texto.append(consultable.mostrarInformacion());
			texto.append("\n----------------------------------------\n\n");
		}
		return texto.toString();
	}

	// REPORTE DE MEDICOS
	private String reporteMedicos() throws Exception {
		List<Medico> medicos = MedicoDao.listar();
		StringBuilder texto = encabezado("REPORTE GENERAL DE MEDICOS", medicos.size());

		for (Medico m : medicos) {
			Consultable consultable = m;
			texto.append(consultable.mostrarInformacion());
			texto.append("\n----------------------------------------\n\n");
		}
		return texto.toString();
	}

	// REPORTE DE CITAS
	private String reporteCitas() throws Exception {
		List<Cita> citas = CitaDAO.listar();
		StringBuilder texto = encabezado("REPORTE GENERAL DE CITAS", citas.size());

		for (Cita c : citas) {
			texto.append("Cita N° ").append(c.getIdCita()).append("\n");
			texto.append("Paciente: ").append(c.getPaciente().getNombreCompleto()).append("\n");
			texto.append("Medico: ").append(c.getMedico().getNombreCompleto()).append("\n");
			texto.append("Consultorio: ").append(c.getConsultorio().getNombre()).append("\n");
			texto.append("Fecha: ").append(c.getFecha()).append("\n");
			texto.append("Hora: ").append(c.getHora()).append("\n");
			texto.append("Estado: ").append(c.getEstado()).append("\n");
			texto.append("----------------------------------------\n\n");
		}
		return texto.toString();
	}

	// REPORTE DE ATENCIONES MEDICAS
	private String reporteAtenciones() throws Exception {
		List<AtencionResumen> atenciones = DiagnosticoDAO.listarAtenciones();
		StringBuilder texto = encabezado("REPORTE GENERAL DE ATENCIONES", atenciones.size());

		for (AtencionResumen a : atenciones) {
			texto.append("Atencion N° ").append(a.idAtencion()).append("\n");
			texto.append("Paciente: ").append(a.paciente()).append("\n");
			texto.append("DNI: ").append(a.dni()).append("\n");
			texto.append("Fecha: ").append(a.fecha()).append("\n");
			texto.append("Motivo: ").append(a.motivo()).append("\n");
			texto.append("----------------------------------------\n\n");
		}
		return texto.toString();
	}

	// REPORTE DE DIAGNOSTICOS
	private String reporteDiagnosticos() throws Exception {
		List<Diagnostico> diagnosticos = DiagnosticoDAO.listar();
		StringBuilder texto = encabezado("REPORTE GENERAL DE DIAGNOSTICOS", diagnosticos.size());

		for (Diagnostico d : diagnosticos) {
			texto.append("ID: ").append(d.getIdDiagnostico()).append("\n");
			texto.append("Descripcion: ").append(d.getDescripcion()).append("\n");
			texto.append("Tipo: ").append(d.getTipoDiagnostico()).append("\n");
			texto.append("----------------------------------------\n\n");
		}
		return texto.toString();
	}

	// REPORTE DE RECETAS
	private String reporteRecetas() throws Exception {
		List<String> recetas = ReportesDAO.listarRecetas();
		StringBuilder texto = encabezado("REPORTE GENERAL DE RECETAS", recetas.size());

		for (String r : recetas) {
			texto.append(r).append("\n");
			texto.append("----------------------------------------\n\n");
		}
		return texto.toString();
	}

	// REPORTE DE HISTORIALES
	private String reporteHistoriales() throws Exception {
		List<String> historiales = ReportesDAO.listarHistoriales();
		StringBuilder texto = encabezado("REPORTE GENERAL DE HISTORIALES", historiales.size());

		for (String h : historiales) {
			texto.append(h).append("\n");
			texto.append("----------------------------------------\n\n");
		}
		return texto.toString();
	}

	private String reporteEstadisticasCitas() throws Exception {
		List<Cita> citas = CitaDAO.listar();
		int programadas = 0, confirmadas = 0, atendidas = 0;
		int canceladas = 0, noAsistio = 0;

		for (Cita c : citas) {
			String estado = c.getEstado().toString();

			if (estado.equals("PROGRAMADA"))
				programadas++;
			else if (estado.equals("CONFIRMADA"))
				confirmadas++;
			else if (estado.equals("ATENDIDA"))
				atendidas++;
			else if (estado.equals("CANCELADA"))
				canceladas++;
			else if (estado.equals("NO ASISTIO"))
				noAsistio++;
		}

		int total = citas.size();
		StringBuilder texto = encabezado("ESTADISTICAS DE CITAS", total);

		texto.append("Programadas: ").append(programadas).append("\n");
		texto.append("Confirmadas: ").append(confirmadas).append("\n");
		texto.append("Atendidas: ").append(atendidas).append("\n");
		texto.append("Canceladas: ").append(canceladas).append("\n");
		texto.append("No asistieron: ").append(noAsistio).append("\n");

		if (total > 0) {
			texto.append("\nPORCENTAJES\n");
			texto.append("----------------------------------------\n");
			texto.append(String.format("Atendidas: %.2f%%\n", atendidas * 100.0 / total));
			texto.append(String.format("Canceladas: %.2f%%\n", canceladas * 100.0 / total));
			texto.append(String.format("No asistieron: %.2f%%\n", noAsistio * 100.0 / total));
		}

		return texto.toString();
	}

	private String reporteDiagnosticosFrecuentes() throws Exception {
		List<String> diagnosticos = ReportesDAO.listarDiagnosticosFrecuentes();
		StringBuilder texto = encabezado("DIAGNOSTICOS MAS FRECUENTES", diagnosticos.size());

		texto.append("DIAGNOSTICO                            VECES\n");
		texto.append("-------------------------------------------\n");

		for (String diagnostico : diagnosticos) {
			texto.append(diagnostico).append("\n");
		}

		if (diagnosticos.isEmpty()) {
			texto.append("No existen diagnosticos registrados.\n");
		}

		return texto.toString();
	}

	private String reporteAtencionesPorMedico() throws Exception {
		List<Cita> citas = CitaDAO.listar();
		java.util.Map<String, Integer> conteo = new java.util.HashMap<>();

		for (Cita c : citas) {
			if (c.getEstado().toString().equals("ATENDIDA")) {
				String medico = c.getMedico().getNombreCompleto();

				int cantidad = conteo.getOrDefault(medico, 0);
				conteo.put(medico, cantidad + 1);
			}
		}

		List<String> medicos = new java.util.ArrayList<>(conteo.keySet());
		medicos.sort((a, b) -> conteo.get(b).compareTo(conteo.get(a)));

		int total = 0;
		for (int cantidad : conteo.values()) {
			total += cantidad;
		}

		StringBuilder texto = encabezado("ATENCIONES POR MEDICO", total);

		for (String medico : medicos) {
			texto.append(medico).append(": ");
			texto.append(conteo.get(medico)).append(" atenciones\n");
		}

		if (medicos.isEmpty()) {
			texto.append("No existen atenciones registradas.\n");
		}

		return texto.toString();
	}

	private StringBuilder encabezado(String titulo, int total) {
		StringBuilder texto = new StringBuilder();
		texto.append(titulo).append("\n");
		texto.append("========================================\n");
		texto.append("Fecha de generacion: ")
				.append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n");
		texto.append("Total de registros: ").append(total).append("\n");
		texto.append("========================================\n\n");
		return texto;
	}

}
