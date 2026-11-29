
package dao;

import java.sql.*;
import conexion.Conexion;

public class InicioDAO {

    public static int[] resumen() throws SQLException {
        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_ResumenInicio}");
                ResultSet rs = cs.executeQuery()) {

            if (rs.next()) {
                return new int[]{
                        rs.getInt("Pacientes"),
                        rs.getInt("Medicos"),
                        rs.getInt("CitasHoy"),
                        rs.getInt("Atenciones")
                };
            }
        }
        return new int[4];
    }
}
