
package vista;

import dao.DiagnosticoDAO;
import dao.HistorialDAO;
import dao.RecetaDAO;
import modelo.Diagnostico;
import modelo.HistorialClinico;
import util.Iconos;
import util.Mensajes;
import util.Placeholder;
import util.Tablas;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PanelHistorial extends JPanel {

	private static final long serialVersionUID = 1L;

	private DefaultTableModel modelo;
	private JTable tabla;
	private List<HistorialClinico> hc = new ArrayList<>();

	private JTextField txtBuscar = new Placeholder(25, "Buscar DNI o paciente...");

	public PanelHistorial() {

		setLayout(new BorderLayout(10, 15));
		setBackground(new Color(245, 248, 250));
		setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

		// TITULO
		JLabel titulo = new JLabel("GESTION DE HISTORIAL");
		titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
		titulo.setForeground(new Color(25, 70, 100));

		// BUSCADOR
		txtBuscar.setPreferredSize(new Dimension(280, 28));

		// BOTONES
		JButton btnRecetas = new JButton("Recetas", Iconos.cargar("pill"));

		JButton btnResumen = new JButton("Resumen atencion", Iconos.cargar("file-text"));

		JButton btnAgregar = new JButton("Agregar", Iconos.cargar("plus"));

		JButton btnRecargar = new JButton(Iconos.cargar("refresh-cw"));

		btnRecargar.setPreferredSize(new Dimension(42, 28));
		btnRecargar.setToolTipText("Recargar historial");

		// AGRUPAR BOTONES
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		botones.setOpaque(false);

		botones.add(btnRecetas);
		botones.add(btnResumen);
		botones.add(btnAgregar);
		botones.add(btnRecargar);

		// HERRAMIENTAS
		JPanel herramientas = new JPanel(new BorderLayout(10, 0));
		herramientas.setOpaque(false);
		herramientas.add(txtBuscar, BorderLayout.WEST);
		herramientas.add(botones, BorderLayout.EAST);

		// PANEL SUPERIOR
		JPanel superior = new JPanel(new BorderLayout(10, 15));
		superior.setOpaque(false);
		superior.add(titulo, BorderLayout.NORTH);
		superior.add(herramientas, BorderLayout.SOUTH);

		add(superior, BorderLayout.NORTH);

		// TABLA
		String[] columnas = { "IDHistorial", "DNI", "Nombre completo", "Fecha", "Antecedentes", "Tipo de sangre" };

		modelo = new DefaultTableModel(columnas, 0) {

			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		tabla = new JTable(modelo);
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		Tablas.configurar(tabla, new int[] { 75, 90, 200, 130, 240, 95 });

		add(new JScrollPane(tabla), BorderLayout.CENTER);

		// EVENTOS
		btnAgregar.addActionListener(e -> {
			FormularioHistorial formulario = new FormularioHistorial(SwingUtilities.getWindowAncestor(this));

			formulario.setVisible(true);
			cargarHistorial();
		});

		btnRecargar.addActionListener(e -> cargarHistorial());

		btnRecetas.addActionListener(e -> consultarRecetas());

		btnResumen.addActionListener(e -> consultarResumen());

		txtBuscar.getDocument().addDocumentListener(new DocumentListener() {

			public void insertUpdate(DocumentEvent e) {
				mostrarHistorial();
			}

			public void removeUpdate(DocumentEvent e) {
				mostrarHistorial();
			}

			public void changedUpdate(DocumentEvent e) {
				mostrarHistorial();
			}
		});

		cargarHistorial();
	}

	// OBTENER EL HISTORIAL SELECCIONADO
	private HistorialClinico obtenerHistorialSeleccionado() {

		int fila = tabla.getSelectedRow();

		if (fila == -1) {
			Mensajes.advertencia(this, "Seleccione un paciente de la tabla");
			return null;
		}

		int id = (int) tabla.getValueAt(fila, 0);

		for (HistorialClinico historial : hc) {
			if (historial.getIdHistorial() == id) {
				return historial;
			}
		}

		return null;
	}

	// CONSULTAR RECETAS DEL PACIENTE
	private void consultarRecetas() {

		HistorialClinico historial = obtenerHistorialSeleccionado();

		if (historial == null)
			return;

		String dni = historial.getPaciente().getDni();
		String paciente = historial.getPaciente().getNombreCompleto();

		try {

			List<String> recetas = RecetaDAO.listarPorDni(dni);

			if (recetas.isEmpty()) {
				Mensajes.informar(this, "El paciente no tiene recetas registradas");
				return;
			}

			StringBuilder texto = new StringBuilder();

			texto.append("             RECETAS MEDICAS\n");
			texto.append("============================================\n\n");
			texto.append("Paciente : ").append(paciente).append("\n");
			texto.append("DNI      : ").append(dni).append("\n");
			texto.append("============================================\n\n");

			for (int i = 0; i < recetas.size(); i++) {

				texto.append("RECETA ").append(i + 1).append("\n");
				texto.append("--------------------------------------------\n");
				texto.append(recetas.get(i)).append("\n\n");
			}

			mostrarReporte("Recetas del paciente", texto.toString());

		} catch (SQLException e) {
			Mensajes.error(this, "Error al consultar recetas: " + e.getMessage());
		}
	}

	// CONSULTAR RESUMEN DE ATENCIONES
	private void consultarResumen() {

		HistorialClinico historial = obtenerHistorialSeleccionado();

		if (historial == null)
			return;

		String dni = historial.getPaciente().getDni();
		String paciente = historial.getPaciente().getNombreCompleto();

		try {

			StringBuilder texto = new StringBuilder();

			texto.append("          RESUMEN DE ATENCIONES\n");
			texto.append("============================================\n");
			texto.append("Paciente : ").append(paciente).append("\n");
			texto.append("DNI      : ").append(dni).append("\n");
			texto.append("============================================\n\n");

			int contador = 0;

			for (DiagnosticoDAO.AtencionResumen a : DiagnosticoDAO.listarAtenciones()) {

				if (!dni.equals(a.dni()))
					continue;

				contador++;

				texto.append("ATENCION ").append(contador).append("\n");
				texto.append("--------------------------------------------\n");
				texto.append("Motivo: ").append(a.motivo()).append("\n\n");

				// DIAGNOSTICOS
				texto.append("DIAGNOSTICOS:\n");

				List<Diagnostico> diagnosticos = DiagnosticoDAO.listarPorAtencion(a.idAtencion());

				if (diagnosticos.isEmpty()) {
					texto.append(" - Sin diagnosticos\n");
				} else {
					for (Diagnostico d : diagnosticos) {
						texto.append(" - ").append(d.getDescripcion()).append("\n");
					}
				}

				// MEDICAMENTOS
				texto.append("\nRECETA MEDICA:\n");

				List<String> medicamentos = RecetaDAO.listarPorAtencion(a.idAtencion());

				if (medicamentos.isEmpty()) {
					texto.append(" - Sin receta\n");
				} else {
					for (String m : medicamentos) {
						texto.append(" - ").append(m).append("\n");
					}
				}

				texto.append("\n============================================\n");
			}

			if (contador == 0) {
				Mensajes.informar(this, "El paciente no tiene atenciones registradas");
				return;
			}

			mostrarReporte("Resumen de atenciones", texto.toString());

		} catch (SQLException e) {
			Mensajes.error(this, "Error al consultar resumen: " + e.getMessage());
		}
	}

	// MOSTRAR REPORTE COMO EN VER ATENCION
	private void mostrarReporte(String titulo, String texto) {

		JTextArea area = new JTextArea(texto);

		area.setEditable(false);
		area.setFont(new Font("Monospaced", Font.PLAIN, 13));
		area.setMargin(new Insets(15, 15, 15, 15));
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setCaretPosition(0);

		JScrollPane scroll = new JScrollPane(area);
		scroll.setPreferredSize(new Dimension(650, 380));

		Mensajes.reporte(this, scroll, titulo);
	}

	// CARGAR HISTORIAL
	private void cargarHistorial() {

		try {
			hc = HistorialDAO.listar();
			mostrarHistorial();

		} catch (SQLException e) {
			Mensajes.error(this, "Error al cargar historial: " + e.getMessage());
		}
	}

	// MOSTRAR HISTORIAL EN LA TABLA
	private void mostrarHistorial() {

		String buscar = txtBuscar.getText().trim().toLowerCase();

		// RECORDAR EL PACIENTE SELECCIONADO
		int idSeleccionado = -1;

		int filaActual = tabla.getSelectedRow();

		if (filaActual != -1) {
			idSeleccionado = (int) tabla.getValueAt(filaActual, 0);
		}

		modelo.setRowCount(0);

		for (HistorialClinico historial : hc) {

			String nombreCompleto = historial.getPaciente().getNombreCompleto();

			String dni = historial.getPaciente().getDni();

			if (!nombreCompleto.toLowerCase().contains(buscar) && !dni.contains(buscar)) {
				continue;
			}

			modelo.addRow(new Object[] { historial.getIdHistorial(), dni, nombreCompleto, historial.getFechaCreacion(),
					historial.getAntecedentes(), historial.getTipoSangre() });
		}

		// RESTAURAR SELECCION SI EL PACIENTE SIGUE VISIBLE
		for (int i = 0; i < tabla.getRowCount(); i++) {

			int id = (int) tabla.getValueAt(i, 0);

			if (id == idSeleccionado) {
				tabla.setRowSelectionInterval(i, i);
				break;
			}
		}
	}
}
