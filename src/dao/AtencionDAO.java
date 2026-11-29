
package dao;

import java.sql.*;
import conexion.Conexion;
import modelo.*;

public class AtencionDAO {

    // REGISTRAR ATENCION, DIAGNOSTICOS Y RECETA
    public static void registrar(Atencion atencion, Receta receta) throws SQLException {
        try (Connection cn = Conexion.conectar()) {
            cn.setAutoCommit(false);
            //RF-26 
            try {
                CallableStatement cs = cn.prepareCall("{call USP_RegistrarAtencion(?,?,?,?)}");
                cs.setInt(1, atencion.getCita().getIdCita());
                cs.setDate(2, Date.valueOf(atencion.getFechaAtencion()));
                //RF-27
                cs.setString(3, atencion.getMotivo());
                cs.registerOutParameter(4, Types.INTEGER);
                cs.execute();

                int id = cs.getInt(4);
                cs.close();

                if (id <= 0) throw new SQLException("No se pudo registrar la atencion");
                atencion.setIdAtencion(id);
                //RF-32
                for (Diagnostico d : atencion.getDiagnosticos()) {
                    cs = cn.prepareCall("{call USP_AgregarDiagnosticoAtencion(?,?)}");
                    cs.setInt(1, id);
                    cs.setInt(2, d.getIdDiagnostico());
                    cs.execute();
                    cs.close();
                }

                if (receta != null && !receta.getDetalles().isEmpty()) {
                    receta.setAtencion(atencion);      // AJUSTAR si tu Receta no tiene este setter
                    RecetaDAO.insertar(cn, receta);
                }


                cn.commit();

            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    // OBTENER ATENCION POR CITA
    public static Atencion obtenerPorCita(Cita cita) throws SQLException {
        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall("{call USP_ObtenerAtencionPorCita(?)}")) {

            cs.setInt(1, cita.getIdCita());

            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    Atencion a = new Atencion(
                        cita,
                        rs.getDate("FechaAtencion").toLocalDate(),
                        rs.getString("Motivo")
                    );

                    a.setIdAtencion(rs.getInt("IdAtencion"));
                    return a;
                }
            }
        }
        return null;
    }
}
