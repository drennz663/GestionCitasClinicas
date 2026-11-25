
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import conexion.Conexion;
import modelo.Paciente;
import modelo.Seguro;

public class PacienteDAO {

    public static List<Paciente> listar() throws SQLException {
        List<Paciente> pacientes = new ArrayList<>();
        String sql = "{call USP_ListarPacientes}";

        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                Seguro seguro = new Seguro(rs.getString("NombreSeguro"));
                seguro.setIdSeguro(rs.getInt("IdSeguro"));

                Paciente paciente = new Paciente(
                    rs.getString("DNI"), 
                    rs.getString("Nombres"),
                    rs.getString("ApellidoPaterno"), 
                    rs.getString("ApellidoMaterno"),
                    rs.getDate("FechaNacimiento").toLocalDate(),
                    rs.getString("Sexo"), 
                    rs.getString("Direccion"),
                    rs.getString("Telefono"), 
                    rs.getString("Correo"), 
                    seguro
                );

                paciente.setIdPaciente(rs.getInt("IdPaciente"));
                pacientes.add(paciente);
            }
        }
        return pacientes;
    }
}
