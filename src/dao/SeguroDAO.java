
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import conexion.Conexion;
import modelo.Seguro;

public class SeguroDAO {

    public static List<Seguro> listar() throws SQLException {
        List<Seguro> seguros = new ArrayList<>();
        String sql = "{call USP_ListarSeguros}";

        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall(sql);
                ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                Seguro seguro = new Seguro(rs.getString("NombreSeguro"));
                seguro.setIdSeguro(rs.getInt("IdSeguro"));
                seguros.add(seguro);
            }
        }
        return seguros;
    }
}
