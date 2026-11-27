
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import conexion.Conexion;
import modelo.Medico;
import modelo.Especialidad;

public class MedicoDao {

    // =====================================================
    // LISTAR MEDICOS Y SUS ESPECIALIDADES
    // =====================================================
    public static List<Medico> listar() throws SQLException {

        Map<Integer, Medico> mapaMedicos = new LinkedHashMap<>();

        String sql = "{call USP_ListarMedicos}";

        try (Connection cn = Conexion.conectar();
             CallableStatement cs = cn.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {

                int idMedico = rs.getInt("IdMedico");

                Medico medico = mapaMedicos.get(idMedico);

                if (medico == null) {

                    medico = new Medico(
                        rs.getString("DNI"),
                        rs.getString("Nombres"),
                        rs.getString("ApellidoPaterno"),
                        rs.getString("ApellidoMaterno"),
                        rs.getDate("FechaNacimiento").toLocalDate(),
                        rs.getString("Sexo"),
                        rs.getString("CMP")
                    );

                    medico.setIdMedico(idMedico);
                    medico.setActivo(rs.getBoolean("Activo"));

                    mapaMedicos.put(idMedico, medico);
                }

                int idEspecialidad = rs.getInt("IdEspecialidad");

                if (!rs.wasNull()) {

                    Especialidad especialidad = new Especialidad(
                        rs.getString("DescripcionEspecialidad")
                    );

                    especialidad.setIdEspecialidad(idEspecialidad);

                    medico.agregarEspecialidad(especialidad);
                }
            }
        }

        return new ArrayList<>(mapaMedicos.values());
    }

    // =====================================================
    // REGISTRAR MEDICO
    // =====================================================
    public static int registrar(Medico medico) throws SQLException {

        String sql = """
            INSERT INTO MEDICO
            (DNI, Nombres, ApellidoPaterno, ApellidoMaterno,
             FechaNacimiento, Sexo, CMP, Activo)
            OUTPUT INSERTED.IdMedico
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection cn = Conexion.conectar()) {

            cn.setAutoCommit(false);

            try {

                int idMedico;

                try (PreparedStatement ps = cn.prepareStatement(sql)) {

                    ps.setString(1, medico.getDni());
                    ps.setString(2, medico.getNombres());
                    ps.setString(3, medico.getApellidoPaterno());
                    ps.setString(4, medico.getApellidoMaterno());
                    ps.setDate(5, Date.valueOf(medico.getFechaNacimiento()));
                    ps.setString(6, medico.getSexo());
                    ps.setString(7, medico.getCmp());
                    ps.setBoolean(8, medico.isActivo());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                "No se pudo obtener el ID del médico registrado"
                            );
                        }

                        idMedico = rs.getInt(1);
                    }
                }

                // Guardar el ID generado en el objeto
                medico.setIdMedico(idMedico);

                // Registrar las especialidades asignadas
                guardarEspecialidades(
                    cn,
                    idMedico,
                    medico.getEspecialidades()
                );

                cn.commit();

                return idMedico;

            } catch (SQLException | RuntimeException e) {

                cn.rollback();
                throw e;
            }
        }
    }

    // =====================================================
    // ACTUALIZAR MEDICO
    // =====================================================
    public static boolean actualizar(Medico medico) throws SQLException {

        String sql = """
            UPDATE MEDICO
            SET DNI = ?,
                Nombres = ?,
                ApellidoPaterno = ?,
                ApellidoMaterno = ?,
                FechaNacimiento = ?,
                Sexo = ?,
                CMP = ?,
                Activo = ?
            WHERE IdMedico = ?
            """;

        try (Connection cn = Conexion.conectar()) {

            cn.setAutoCommit(false);

            try {

                int filas;

                try (PreparedStatement ps = cn.prepareStatement(sql)) {

                    ps.setString(1, medico.getDni());
                    ps.setString(2, medico.getNombres());
                    ps.setString(3, medico.getApellidoPaterno());
                    ps.setString(4, medico.getApellidoMaterno());
                    ps.setDate(5, Date.valueOf(medico.getFechaNacimiento()));
                    ps.setString(6, medico.getSexo());
                    ps.setString(7, medico.getCmp());
                    ps.setBoolean(8, medico.isActivo());
                    ps.setInt(9, medico.getIdMedico());

                    filas = ps.executeUpdate();
                }

                if (filas == 0) {
                    cn.rollback();
                    return false;
                }

                // Reemplazar las especialidades anteriores
                guardarEspecialidades(
                    cn,
                    medico.getIdMedico(),
                    medico.getEspecialidades()
                );

                cn.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                cn.rollback();
                throw e;
            }
        }
    }

    // =====================================================
    // GUARDAR ESPECIALIDADES DEL MEDICO
    // =====================================================
    private static void guardarEspecialidades(
        Connection cn,
        int idMedico,
        List<Especialidad> especialidades
    ) throws SQLException {

        String sqlEliminar = """
            DELETE FROM MEDICO_ESPECIALIDAD
            WHERE IdMedico = ?
            """;

        try (PreparedStatement ps = cn.prepareStatement(sqlEliminar)) {

            ps.setInt(1, idMedico);
            ps.executeUpdate();
        }

        String sqlInsertar = """
            INSERT INTO MEDICO_ESPECIALIDAD
            (IdMedico, IdEspecialidad)
            VALUES (?, ?)
            """;

        try (PreparedStatement ps = cn.prepareStatement(sqlInsertar)) {

            for (Especialidad especialidad : especialidades) {

                if (especialidad.getIdEspecialidad() <= 0) {
                    throw new SQLException(
                        "La especialidad no tiene un ID válido"
                    );
                }

                ps.setInt(1, idMedico);
                ps.setInt(2, especialidad.getIdEspecialidad());

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    // =====================================================
    // DESACTIVAR MEDICO (BAJA LOGICA)
    // =====================================================
    public static boolean desactivar(int idMedico) throws SQLException {

        String sql = """
            UPDATE MEDICO
            SET Activo = 0
            WHERE IdMedico = ?
              AND Activo = 1
            """;

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idMedico);

            return ps.executeUpdate() > 0;
        }
    }

    // =====================================================
    // ACTIVAR MEDICO
    // =====================================================
    public static boolean activar(int idMedico) throws SQLException {

        String sql = """
            UPDATE MEDICO
            SET Activo = 1
            WHERE IdMedico = ?
              AND Activo = 0
            """;

        try (Connection cn = Conexion.conectar();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idMedico);

            return ps.executeUpdate() > 0;
        }
    }
}
