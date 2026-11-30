
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import conexion.Conexion;
import modelo.Especialidad;

public class EspecialidadDao {

	// LISTAR
	public static List<Especialidad> listar() throws SQLException {

		List<Especialidad> lista = new ArrayList<>();

		String sql = """
				SELECT IdEspecialidad, Descripcion
				FROM ESPECIALIDAD
				ORDER BY Descripcion
				""";

		try (Connection cn = Conexion.conectar();
				PreparedStatement ps = cn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				Especialidad e = new Especialidad(rs.getString("Descripcion"));
				e.setIdEspecialidad(rs.getInt("IdEspecialidad"));
				lista.add(e);
			}
		}

		return lista;
	}

	// REGISTRAR
	public static boolean registrar(String descripcion) throws SQLException {

		String sql = "INSERT INTO ESPECIALIDAD (Descripcion) VALUES (?)";

		try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

			ps.setString(1, descripcion.trim());
			return ps.executeUpdate() > 0;
		}
	}

	// MODIFICAR
	public static boolean modificar(int id, String descripcion) throws SQLException {

		String sql = """
				UPDATE ESPECIALIDAD
				SET Descripcion = ?
				WHERE IdEspecialidad = ?
				""";

		try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

			ps.setString(1, descripcion.trim());
			ps.setInt(2, id);

			return ps.executeUpdate() > 0;
		}
	}

	// ELIMINAR
	public static boolean eliminar(int id) throws SQLException {

		String sql = "DELETE FROM ESPECIALIDAD WHERE IdEspecialidad = ?";

		try (Connection cn = Conexion.conectar(); PreparedStatement ps = cn.prepareStatement(sql)) {

			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		}
	}
}
