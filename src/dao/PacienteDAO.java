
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
                        seguro);

                paciente.setIdPaciente(rs.getInt("IdPaciente"));
                pacientes.add(paciente);
            }
        }
        return pacientes;
    }

    public static void registrar(Paciente p) throws SQLException {
        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_RegistrarPaciente(?,?,?,?,?,?,?,?,?,?)}")) {

            cs.setString(1, p.getDni());
            cs.setString(2, p.getNombres());
            cs.setString(3, p.getApellidoPaterno());
            cs.setString(4, p.getApellidoMaterno());
            cs.setDate(5, java.sql.Date.valueOf(p.getFechaNacimiento()));
            cs.setString(6, p.getSexo());
            cs.setString(7, p.getDireccion());
            cs.setString(8, p.getTelefono());
            cs.setString(9, p.getCorreo());
            cs.setInt(10, p.getSeguro().getIdSeguro());
            cs.execute();
        }
    }

    public static void modificar(Paciente p) throws SQLException {
        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_ModificarPaciente(?,?,?,?,?,?,?,?,?,?)}")) {

            cs.setInt(1, p.getIdPaciente());
            cs.setString(2, p.getNombres());
            cs.setString(3, p.getApellidoPaterno());
            cs.setString(4, p.getApellidoMaterno());
            cs.setDate(5, java.sql.Date.valueOf(p.getFechaNacimiento()));
            cs.setString(6, p.getSexo());
            cs.setString(7, p.getDireccion());
            cs.setString(8, p.getTelefono());
            cs.setString(9, p.getCorreo());
            cs.setInt(10, p.getSeguro().getIdSeguro());
            cs.execute();
        }
    }

    public static void eliminar(int idPaciente) throws SQLException {
        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_EliminarPaciente(?)}")) {

            cs.setInt(1, idPaciente);
            cs.execute();
        }
    }
}
