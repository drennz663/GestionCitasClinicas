
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import conexion.Conexion;
import modelo.Consultorio;

public class ConsultorioDAO {

    public static List<Consultorio> listarConsultorios() throws SQLException {
        List<Consultorio> consultorios = new ArrayList<>();

        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_ListarConsultorios}");
                ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                Consultorio consultorio = new Consultorio(
                        rs.getString("Nombre"),
                        rs.getString("Distrito"),
                        rs.getString("Direccion"));
                consultorio.setIdConsultorio(rs.getInt("IdConsultorio"));
                consultorios.add(consultorio);
            }
        }
        return consultorios;
    }

    public static void registrar(Consultorio c) throws SQLException {
        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_RegistrarConsultorio(?,?,?)}")) {
            cs.setString(1, c.getNombre());
            cs.setString(2, c.getDistrito());
            cs.setString(3, c.getDireccion());
            cs.execute();
        }
    }

    public static void modificar(Consultorio c) throws SQLException {
        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_ModificarConsultorio(?,?,?,?)}")) {
            cs.setInt(1, c.getIdConsultorio());
            cs.setString(2, c.getNombre());
            cs.setString(3, c.getDistrito());
            cs.setString(4, c.getDireccion());
            cs.execute();
        }
    }
}
