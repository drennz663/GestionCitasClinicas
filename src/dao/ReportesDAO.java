
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import conexion.Conexion;

public class ReportesDAO {

	// REPORTE GENERAL DE RECETAS
	public static List<String> listarRecetas() throws SQLException {
		List<String> lista = new ArrayList<>();

		try (Connection cn = Conexion.conectar();
				CallableStatement cs = cn.prepareCall("{call USP_ReporteRecetas}");
				ResultSet rs = cs.executeQuery()) {

			while (rs.next()) {
				String texto = "Receta N° " + rs.getInt("IdReceta") + "\nPaciente: " + rs.getString("Paciente")
						+ "\nFecha: " + rs.getDate("FechaReceta") + "\nMedicamento: " + rs.getString("Descripcion")
						+ "\nDosis: " + rs.getString("Dosis") + "\nFrecuencia: " + rs.getString("Frecuencia")
						+ "\nDuracion: " + rs.getInt("Duracion") + " dias";

				lista.add(texto);
			}
		}
		return lista;
	}

	// REPORTE GENERAL DE HISTORIALES
	public static List<String> listarHistoriales() throws SQLException {
		List<String> lista = new ArrayList<>();

		try (Connection cn = Conexion.conectar();
				CallableStatement cs = cn.prepareCall("{call USP_ListarHistorial}");
				ResultSet rs = cs.executeQuery()) {

			while (rs.next()) {
				String texto = "Historial N° " + rs.getInt("IdHistorial") + "\nPaciente: " + rs.getString("Nombres")
						+ "\nFecha de creacion: " + rs.getTimestamp("FechaCreacion") + "\nTipo de sangre: "
						+ rs.getString("TipoSangre") + "\nAntecedentes: " + rs.getString("Antecedentes");

				lista.add(texto);
			}
		}
		return lista;
	}
	// REPORTE DE DIAGNOSTICOS MAS FRECUENTES
	public static List<String> listarDiagnosticosFrecuentes() throws SQLException {
	    List<String> lista = new ArrayList<>();

	    try (Connection cn = Conexion.conectar();
	         CallableStatement cs = cn.prepareCall("{call USP_ReporteDiagnosticosFrecuentes}");
	         ResultSet rs = cs.executeQuery()) {

	        while (rs.next()) {
	            lista.add(String.format("%-35.35s %10d",
	                    rs.getString("Descripcion"),
	                    rs.getInt("Cantidad")));
	        }
	    }
	    return lista;
	}
}
