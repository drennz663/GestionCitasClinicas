
package vista;

import dao.EspecialidadDao;
import modelo.Especialidad;
import util.Iconos;
import util.Mensajes;
import util.Tablas;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormularioEspecialidades extends JDialog {

	private static final long serialVersionUID = 1L;

	private JTable tabla;
	private DefaultTableModel modelo;
	private List<Especialidad> especialidades;

	public FormularioEspecialidades(Window padre) {

		super(padre, "Gestión de especialidades", ModalityType.APPLICATION_MODAL);

		Iconos.configurarVentana(this, "medico");

		setSize(420, 450);
		setLocationRelativeTo(padre);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));

		// TITULO
		JLabel titulo = new JLabel("GESTION DE ESPECIALIDADES");
		titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
		titulo.setForeground(new Color(25, 70, 100));

		// BOTONES SUPERIORES
		JButton btnAgregar = new JButton("Agregar", Iconos.cargar("plus"));

		JButton btnRecargar = new JButton(Iconos.cargar("refresh-cw"));

		btnRecargar.setPreferredSize(new Dimension(42, 28));
		btnRecargar.setToolTipText("Recargar especialidades");

		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

		botones.add(btnAgregar);
		botones.add(btnRecargar);

		JPanel superior = new JPanel(new BorderLayout(10, 10));
		superior.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 20));

		superior.add(titulo, BorderLayout.NORTH);
		superior.add(botones, BorderLayout.SOUTH);

		add(superior, BorderLayout.NORTH);

		// TABLA
		modelo = new DefaultTableModel(new String[] { "ID", "Descripción", "" }, 0) {

			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		tabla = new JTable(modelo);
		tabla.setRowHeight(36);
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		Tablas.configurar(tabla, new int[] { 50, 350, 100 });

		// BOTONES EDITAR Y ELIMINAR EN UNA COLUMNA
		tabla.getColumnModel().getColumn(2).setCellRenderer((t, valor, seleccionado, foco, fila, columna) -> {

			JPanel panel = crearAcciones();
			panel.setBackground(seleccionado ? t.getSelectionBackground() : t.getBackground());

			return panel;
		});

		// EVENTO AL HACER CLIC EN LOS BOTONES
		tabla.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseClicked(MouseEvent e) {

				int fila = tabla.rowAtPoint(e.getPoint());
				int columna = tabla.columnAtPoint(e.getPoint());

				if (fila == -1 || columna != 2)
					return;

				int filaModelo = tabla.convertRowIndexToModel(fila);
				int id = (int) modelo.getValueAt(filaModelo, 0);

				Especialidad especialidad = buscarEspecialidad(id);

				if (especialidad == null)
					return;

				Rectangle celda = tabla.getCellRect(fila, columna, false);

				JPanel panel = crearAcciones();
				panel.setSize(celda.width, celda.height);
				panel.doLayout();

				Point punto = new Point(e.getX() - celda.x, e.getY() - celda.y);

				JButton btnEditar = (JButton) panel.getComponent(0);
				JButton btnEliminar = (JButton) panel.getComponent(1);

				if (btnEditar.getBounds().contains(punto)) {
					editarEspecialidad(especialidad);

				} else if (btnEliminar.getBounds().contains(punto)) {
					eliminarEspecialidad(especialidad);
				}
			}
		});

		JPanel centro = new JPanel(new BorderLayout());
		centro.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

		centro.add(new JScrollPane(tabla), BorderLayout.CENTER);
		add(centro, BorderLayout.CENTER);

		// BOTON CERRAR
		JButton btnCerrar = new JButton("Cerrar", Iconos.cargar("circle-x"));

		JPanel inferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

		inferior.add(btnCerrar);
		add(inferior, BorderLayout.SOUTH);

		// EVENTOS
		btnAgregar.addActionListener(e -> agregarEspecialidad());
		btnRecargar.addActionListener(e -> cargarEspecialidades());
		btnCerrar.addActionListener(e -> dispose());

		cargarEspecialidades();
	}

	// CREAR BOTONES DE ACCIONES
	private JPanel crearAcciones() {

		JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 2));

		JButton btnEditar = new JButton(Iconos.cargar("pencil"));

		JButton btnEliminar = new JButton(Iconos.cargar("trash-2"));

		btnEditar.setPreferredSize(new Dimension(32, 27));
		btnEliminar.setPreferredSize(new Dimension(32, 27));

		btnEditar.setToolTipText("Editar");
		btnEliminar.setToolTipText("Eliminar");

		panel.add(btnEditar);
		panel.add(btnEliminar);

		return panel;
	}

	// CARGAR ESPECIALIDADES
	private void cargarEspecialidades() {

		try {
			especialidades = EspecialidadDao.listar();

			modelo.setRowCount(0);

			for (Especialidad e : especialidades) {
				modelo.addRow(new Object[] { e.getIdEspecialidad(), e.getDescripcion(), "" });
			}

		} catch (SQLException e) {
			Mensajes.error(this, "Error al cargar especialidades: " + e.getMessage());
		}
	}

	// BUSCAR ESPECIALIDAD POR ID
	private Especialidad buscarEspecialidad(int id) {

		if (especialidades == null)
			return null;

		for (Especialidad e : especialidades) {
			if (e.getIdEspecialidad() == id)
				return e;
		}

		return null;
	}

	// VERIFICAR SI YA EXISTE
	private boolean existeDescripcion(String descripcion, int idActual) {

		if (especialidades == null)
			return false;

		for (Especialidad e : especialidades) {
			if (e.getIdEspecialidad() != idActual && e.getDescripcion().equalsIgnoreCase(descripcion)) {
				return true;
			}
		}

		return false;
	}

	// AGREGAR ESPECIALIDAD
	private void agregarEspecialidad() {

		String descripcion = JOptionPane.showInputDialog(this, "Nombre de la especialidad:", "Agregar especialidad",
				JOptionPane.PLAIN_MESSAGE);

		if (descripcion == null)
			return;

		descripcion = descripcion.trim();

		if (descripcion.isEmpty()) {
			Mensajes.advertencia(this, "Ingrese una especialidad");
			return;
		}

		if (existeDescripcion(descripcion, -1)) {
			Mensajes.advertencia(this, "La especialidad ya está registrada");
			return;
		}

		try {
			if (EspecialidadDao.registrar(descripcion)) {
				Mensajes.informar(this, "Especialidad registrada correctamente");
				cargarEspecialidades();
			}

		} catch (SQLException e) {
			Mensajes.error(this, "Error al registrar especialidad: " + e.getMessage());
		}
	}

	// EDITAR ESPECIALIDAD
	private void editarEspecialidad(Especialidad especialidad) {

		String descripcion = (String) JOptionPane.showInputDialog(this, "Nombre de la especialidad:",
				"Editar especialidad", JOptionPane.PLAIN_MESSAGE, null, null, especialidad.getDescripcion());

		if (descripcion == null)
			return;

		descripcion = descripcion.trim();

		if (descripcion.isEmpty()) {
			Mensajes.advertencia(this, "Ingrese una especialidad");
			return;
		}

		if (existeDescripcion(descripcion, especialidad.getIdEspecialidad())) {

			Mensajes.advertencia(this, "Ya existe una especialidad con ese nombre");
			return;
		}

		try {
			if (EspecialidadDao.modificar(especialidad.getIdEspecialidad(), descripcion)) {

				Mensajes.informar(this, "Especialidad actualizada correctamente");
				cargarEspecialidades();
			}

		} catch (SQLException e) {
			Mensajes.error(this, "Error al editar especialidad: " + e.getMessage());
		}
	}

	// ELIMINAR ESPECIALIDAD
	private void eliminarEspecialidad(Especialidad especialidad) {

		if (!Mensajes.confirmar(this, "¿Desea eliminar la especialidad " + especialidad.getDescripcion() + "?")) {
			return;
		}

		try {
			if (EspecialidadDao.eliminar(especialidad.getIdEspecialidad())) {

				Mensajes.informar(this, "Especialidad eliminada correctamente");
				cargarEspecialidades();
			}

		} catch (SQLException e) {

			if (e.getErrorCode() == 547) {
				Mensajes.advertencia(this,
						"No se puede eliminar esta especialidad " + "porque está asociada a un médico.");
			} else {
				Mensajes.error(this, "Error al eliminar especialidad: " + e.getMessage());
			}
		}
	}
}
