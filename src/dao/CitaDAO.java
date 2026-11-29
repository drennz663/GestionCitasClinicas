
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import conexion.Conexion;
import modelo.*;

public class CitaDAO {

    public static List<Cita> listar() throws SQLException {
        List<Cita> citas = new ArrayList<>();

        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall("{call USP_ListarCitas}");
             ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                Seguro seguro = new Seguro(rs.getString("NombreSeguro"));
                seguro.setIdSeguro(rs.getInt("IdSeguro"));

                Paciente paciente = new Paciente(
                    rs.getString("DniPaciente"), rs.getString("NombresPaciente"),
                    rs.getString("PaternoPaciente"), rs.getString("MaternoPaciente"),
                    rs.getDate("FechaNacimiento").toLocalDate(), rs.getString("SexoPaciente"),
                    rs.getString("DireccionPaciente"), rs.getString("Telefono"),
                    rs.getString("Correo"), seguro
                );
                paciente.setIdPaciente(rs.getInt("IdPaciente"));

                Medico medico = new Medico(
                    rs.getString("DniMedico"), rs.getString("NombresMedico"),
                    rs.getString("PaternoMedico"), rs.getString("MaternoMedico"),
                    rs.getDate("FechaNacimientoMedico").toLocalDate(),
                    rs.getString("SexoMedico"), rs.getString("CMP")
                );
                medico.setIdMedico(rs.getInt("IdMedico"));
                medico.setActivo(rs.getBoolean("Activo"));

                Consultorio consultorio = new Consultorio(
                    rs.getString("NombreConsultorio"), rs.getString("Distrito"),
                    rs.getString("DireccionConsultorio")
                );
                consultorio.setIdConsultorio(rs.getInt("IdConsultorio"));

                Horario horario = new Horario(
                    medico, consultorio, rs.getInt("DiaSemana"),
                    rs.getTime("InicioHorario").toLocalTime(),
                    rs.getTime("FinHorario").toLocalTime()
                );
                horario.setIdHorario(rs.getInt("IdHorario"));

                Turno turno = new Turno(
                    horario, rs.getDate("Fecha").toLocalDate(),
                    rs.getTime("HoraInicio").toLocalTime(),
                    rs.getTime("HoraFin").toLocalTime(), rs.getString("EstadoTurno")
                );
                turno.setIdTurno(rs.getInt("IdTurno"));

                Cita cita = new Cita(paciente, turno, rs.getString("Estado"));
                cita.setIdCita(rs.getInt("IdCita"));
                citas.add(cita);
            }
        }
        return citas;
    }

    public static void registrar(Cita cita) throws SQLException {
        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall("{call USP_RegistrarCita(?,?,?)}")) {
            cs.setInt(1, cita.getPaciente().getIdPaciente());
            cs.setInt(2, cita.getTurno().getIdTurno());
            cs.setString(3, cita.getEstado());
            cs.execute();
        }
    }

    public static void modificar(Cita cita) throws SQLException {
        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall("{call USP_ModificarCita(?,?,?,?)}")) {
            cs.setInt(1, cita.getIdCita());
            cs.setInt(2, cita.getPaciente().getIdPaciente());
            cs.setInt(3, cita.getTurno().getIdTurno());
            cs.setString(4, cita.getEstado());
            cs.execute();
        }
    }

    public static void cancelar(int idCita, String motivo) throws SQLException {
        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall("{call USP_CancelarCita(?,?)}")) {
            cs.setInt(1, idCita);
            cs.setString(2, motivo);
            cs.execute();
        }
    }
    
    public static String obtenerMotivo(int idCita) throws SQLException {
        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall("{call USP_ObtenerMotivoCancelacion(?)}")) {

            cs.setInt(1, idCita);

            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    String motivo = rs.getString("MotivoCancelacion");
                    return motivo == null ? "" : motivo;
                }
            }
        }
        return "";
    }
    

    public static void marcarNoAsistio(int idCita) throws SQLException {
        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall("{call USP_MarcarNoAsistio(?)}")) {
            cs.setInt(1, idCita);
            cs.execute();
        }
    }
}
