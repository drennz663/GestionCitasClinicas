package dao;

import conexion.Conexion;
import modelo.HistorialClinico;
import modelo.Paciente;

import java.sql.*;
import java.util.*;

public class HistorialDAO {

    public static List<HistorialClinico> listar() throws SQLException {

        Map<Integer, HistorialClinico> mapping = new LinkedHashMap<>();

        String sql = "{call USP_ListarHistorial}";

        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall(sql);
                ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {

                int idHistorialClinico = rs.getInt("IdHistorial");

                HistorialClinico hc = mapping.get(idHistorialClinico);

                if (hc == null) {

                    // Crear objeto Paciente
                    Paciente paciente = new Paciente();
                    paciente.setDni(rs.getString("DNI"));
                    paciente.setNombres(rs.getString("Nombres"));
                    paciente.setApellidoPaterno(rs.getString("ApellidoPaterno"));
                    paciente.setApellidoMaterno(rs.getString("ApellidoMaterno"));
                    hc = new HistorialClinico(
                            paciente,
                            rs.getTimestamp("FechaCreacion").toLocalDateTime(),
                            rs.getString("Antecedentes"),
                            rs.getString("TipoSangre"));

                    hc.setIdHistorial(idHistorialClinico);

                    mapping.put(idHistorialClinico, hc);
                }
            }
        }

        return new ArrayList<>(mapping.values());
    }

    public static boolean registrar(HistorialClinico historial)
            throws SQLException {

        String sql = """
            INSERT INTO HISTORIAL_CLINICO
            (IdPaciente, FechaCreacion, Antecedentes, TipoSangre)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection cn = Conexion.conectar();
                PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, historial.getPaciente().getIdPaciente());

            ps.setTimestamp(
                    2,
                    Timestamp.valueOf(historial.getFechaCreacion()));

            ps.setString(3, historial.getAntecedentes());
            ps.setString(4, historial.getTipoSangre());

            return ps.executeUpdate() > 0;
        }
    }
}
