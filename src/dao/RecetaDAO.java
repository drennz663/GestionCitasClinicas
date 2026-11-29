package dao;

import conexion.Conexion;
import modelo.DetalleReceta;
import modelo.Receta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecetaDAO {

    public static List<String> listarPorDni(String dni) throws SQLException {
        return consultar("{call USP_ListarRecetasPorDni(?)}", dni);
    }
    public static List<String> listarPorAtencion(int idAtencion) throws SQLException {
        return consultar("{call USP_ListarMedicamentosPorAtencion(?)}", idAtencion);
    }
    private static List<String> consultar(String sql, Object parametro) throws SQLException {
        List<String> lineas = new ArrayList<>();
        try (Connection con = Conexion.conectar();
                CallableStatement cs = con.prepareCall(sql)) {
            cs.setObject(1, parametro);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                	lineas.add(rs.getString("Descripcion") + "\n"
                	        + "  Dosis: " + rs.getString("Dosis") + "\n"
                	        + "  Frecuencia: " + rs.getString("Frecuencia") + "\n"
                	        + "  Duracion: " + rs.getInt("Duracion") + " dias");
                }
            }
        }
        return lineas;
    }

	// REGISTRAR RECETA Y MEDICAMENTOS
	public static void registrar(Connection cn, int idAtencion, Receta receta) throws SQLException {
		int idReceta;

		try (CallableStatement cs = cn.prepareCall("{call USP_RegistrarReceta(?,?,?)}")) {
			cs.setInt(1, idAtencion);
			cs.setDate(2, Date.valueOf(receta.getFechaReceta()));
			cs.registerOutParameter(3, Types.INTEGER);
			cs.execute();

			idReceta = cs.getInt(3);
			if (idReceta <= 0)
				throw new SQLException("No se pudo registrar la receta");
			receta.setIdReceta(idReceta);
		}

		for (DetalleReceta d : receta.getDetalles()) {
			try (CallableStatement cs = cn.prepareCall("{call USP_RegistrarDetalleReceta(?,?,?,?,?)}")) {
				cs.setInt(1, idReceta);
				cs.setInt(2, d.getMedicamento().getIdMedicamento());
				cs.setString(3, d.getDosis());
				cs.setString(4, d.getFrecuencia());
				cs.setInt(5, d.getDuracion());
				cs.execute();
			}
		}
	}

}
