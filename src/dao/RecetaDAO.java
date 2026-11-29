package dao;

import conexion.Conexion;
import modelo.DetalleReceta;
import modelo.Receta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecetaDAO {

    public static List<String> listarPorDni(String dni) throws SQLException {
        return consultar("{call USP_ListarRecetasPorDni(?)}", dni);
    }
    public static List<String> listarPorAtencion(int idAtencion) throws SQLException {
        return consultar("{call USP_ListarMedicamentosPorAtencion(?)}", idAtencion);
    }
    private static List<String> consultar(String sql, Object parametro) throws SQLException {
        List<String> lineas = new ArrayList<>();
        try (Connection con = Conexion.conectar();
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setObject(1, parametro);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lineas.add("Receta " + rs.getInt("IdReceta") + " (" + rs.getDate("FechaReceta") + "): "
                            + rs.getString("Descripcion") + " - " + rs.getString("Dosis") + ", "
                            + rs.getString("Frecuencia") + ", " + rs.getInt("Duracion") + " dias");
                }
            }
        }
        return lineas;
    }
    public static void insertar(Connection con, Receta receta) throws SQLException {

        String sqlReceta = "INSERT INTO RECETA (IdAtencion, FechaReceta) VALUES (?, ?)";
        String sqlDetalle = "INSERT INTO DETALLE_RECETA "
                + "(IdReceta, IdMedicamento, Dosis, Frecuencia, Duracion) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sqlReceta, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, receta.getAtencion().getIdAtencion());
            ps.setDate(2, Date.valueOf(receta.getFechaReceta()));

            if (ps.executeUpdate() == 0)
                throw new SQLException("No se pudo registrar la receta");

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next())
                    throw new SQLException("No se pudo recuperar el ID de la receta");
                receta.setIdReceta(rs.getInt(1));
            }
        }

        try (PreparedStatement ps = con.prepareStatement(sqlDetalle)) {
            for (DetalleReceta d : receta.getDetalles()) {
                ps.setInt(1, receta.getIdReceta());
                ps.setInt(2, d.getMedicamento().getIdMedicamento());
                ps.setString(3, d.getDosis());
                ps.setString(4, d.getFrecuencia());
                ps.setInt(5, d.getDuracion());
                ps.executeUpdate();
            }
        }
    }
    public boolean registrar(Receta receta) {

        if (receta.getDetalles().isEmpty()) {
            return false;
        }

        String sqlReceta = """
                INSERT INTO RECETA (IdAtencion, FechaReceta)
                VALUES (?, ?)
                """;

        String sqlDetalle = """
                INSERT INTO DETALLE_RECETA
                (IdReceta, IdMedicamento, Dosis, Frecuencia, Duracion)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = Conexion.conectar()) {

            con.setAutoCommit(false);

            try {

                try (PreparedStatement ps = con.prepareStatement(
                        sqlReceta, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(
                            1,
                            receta.getAtencion().getIdAtencion()
                    );

                    ps.setDate(
                            2,
                            Date.valueOf(receta.getFechaReceta())
                    );

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException(
                                "No se pudo registrar la receta"
                        );
                    }

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "No se pudo recuperar el ID de la receta"
                            );
                        }

                        receta.setIdReceta(rs.getInt(1));
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                        sqlDetalle, Statement.RETURN_GENERATED_KEYS)) {

                    for (DetalleReceta detalle : receta.getDetalles()) {

                        ps.setInt(1, receta.getIdReceta());

                        ps.setInt(
                                2,
                                detalle.getMedicamento().getIdMedicamento()
                        );

                        ps.setString(3, detalle.getDosis());
                        ps.setString(4, detalle.getFrecuencia());
                        ps.setInt(5, detalle.getDuracion());

                        if (ps.executeUpdate() == 0) {
                            throw new SQLException(
                                    "No se pudo registrar un detalle de receta"
                            );
                        }

                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) {
                                detalle.setIdDetalleReceta(rs.getInt(1));
                            }
                        }
                    }
                }

                con.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                e.printStackTrace();

                return false;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}
