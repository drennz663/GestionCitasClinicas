
package dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import conexion.Conexion;
import modelo.*;

public class TurnoDAO {

    public static List<Turno> listarTurnos(Medico medico, Consultorio consultorio,
                                           LocalDate fecha, int idTurnoActual) throws SQLException {
        List<Turno> turnos = new ArrayList<>();

        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall("{call USP_ListarTurnosDisponibles(?,?,?,?)}")) {

            cs.setInt(1, medico.getIdMedico());
            cs.setInt(2, consultorio.getIdConsultorio());
            cs.setDate(3, java.sql.Date.valueOf(fecha));
            cs.setInt(4, idTurnoActual);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Horario horario = new Horario(
                        medico,
                        consultorio,
                        rs.getInt("DiaSemana"),
                        rs.getTime("InicioHorario").toLocalTime(),
                        rs.getTime("FinHorario").toLocalTime()
                    );
                    horario.setIdHorario(rs.getInt("IdHorario"));

                    Turno turno = new Turno(
                        horario,
                        fecha,
                        rs.getTime("HoraInicio").toLocalTime(),
                        rs.getTime("HoraFin").toLocalTime(),
                        rs.getString("Estado")
                    );
                    turno.setIdTurno(rs.getInt("IdTurno"));
                    turnos.add(turno);
                }
            }
        }
        return turnos;
    }
    
    public static int generar(Horario horario, LocalDate fecha, int minutos) throws SQLException {
        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall("{call USP_GenerarTurnos(?,?,?)}")) {
            cs.setInt(1, horario.getIdHorario());
            cs.setDate(2, java.sql.Date.valueOf(fecha));
            cs.setInt(3, minutos);

            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? rs.getInt("Generados") : 0;
            }
        }
    }
    
    public static List<Turno> listarPorHorario(Horario horario) throws SQLException {
        List<Turno> lista = new ArrayList<>();

        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall("{call USP_ListarTurnosHorario(?)}")) {
            cs.setInt(1, horario.getIdHorario());

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Turno t = new Turno(
                        horario,
                        rs.getDate("Fecha").toLocalDate(),
                        rs.getTime("HoraInicio").toLocalTime(),
                        rs.getTime("HoraFin").toLocalTime(),
                        rs.getString("Estado")
                    );
                    t.setIdTurno(rs.getInt("IdTurno"));
                    lista.add(t);
                }
            }
        }
        return lista;
    }
}
