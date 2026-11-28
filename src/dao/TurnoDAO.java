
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
}
