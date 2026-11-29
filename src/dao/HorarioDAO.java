
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import conexion.Conexion;
import modelo.*;

public class HorarioDAO {

    public static List<Horario> listar() throws SQLException {
        List<Horario> lista = new ArrayList<>();
        List<Medico> medicos = MedicoDao.listar();
        List<Consultorio> consultorios = ConsultorioDAO.listarConsultorios();

        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_ListarHorarios}");
                ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                Medico medico = null;
                Consultorio consultorio = null;

                for (Medico m : medicos) {
                    if (m.getIdMedico() == rs.getInt("IdMedico")) {
                        medico = m;
                        break;
                    }
                }

                for (Consultorio c : consultorios) {
                    if (c.getIdConsultorio() == rs.getInt("IdConsultorio")) {
                        consultorio = c;
                        break;
                    }
                }

                if (medico == null || consultorio == null)
                    continue;

                Horario h = new Horario(
                        medico, consultorio, rs.getInt("DiaSemana"),
                        rs.getTime("HoraInicio").toLocalTime(),
                        rs.getTime("HoraFin").toLocalTime());
                h.setIdHorario(rs.getInt("IdHorario"));
                lista.add(h);
            }
        }
        return lista;
    }

    public static int registrar(Horario h) throws SQLException {
        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_RegistrarHorario(?,?,?,?,?)}")) {
            cs.setInt(1, h.getMedico().getIdMedico());
            cs.setInt(2, h.getConsultorio().getIdConsultorio());
            cs.setInt(3, h.getDiaSemana());
            cs.setTime(4, Time.valueOf(h.getHoraInicio()));
            cs.setTime(5, Time.valueOf(h.getHoraFin()));

            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? rs.getInt("Resultado") : 0;
            }
        }
    }

    //RF-12
    public static int modificar(Horario h) throws SQLException {
        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_ModificarHorario(?,?,?,?,?,?)}")) {
            cs.setInt(1, h.getIdHorario());
            cs.setInt(2, h.getMedico().getIdMedico());
            cs.setInt(3, h.getConsultorio().getIdConsultorio());
            cs.setInt(4, h.getDiaSemana());
            cs.setTime(5, Time.valueOf(h.getHoraInicio()));
            cs.setTime(6, Time.valueOf(h.getHoraFin()));

            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? rs.getInt("Resultado") : 0;
            }
        }
    }

    public static boolean eliminar(int idHorario) throws Exception {
        String sql = "{CALL USP_EliminarHorario(?)}";

        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall(sql)) {

            cs.setInt(1, idHorario);
            return cs.executeUpdate() > 0;
        }
    }
}
