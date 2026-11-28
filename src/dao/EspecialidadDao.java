
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import conexion.Conexion;
import modelo.Especialidad;

public class EspecialidadDao {

    public static List<Especialidad> listar() throws SQLException {

        List<Especialidad> especialidades = new ArrayList<>();

        String sql = """
            SELECT IdEspecialidad, Descripcion
            FROM ESPECIALIDAD
            ORDER BY Descripcion
            """;

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Especialidad especialidad =
                    new Especialidad(rs.getString("Descripcion"));

                especialidad.setIdEspecialidad(
                    rs.getInt("IdEspecialidad")
                );

                especialidades.add(especialidad);
            }
        }

        return especialidades;
    }
}
