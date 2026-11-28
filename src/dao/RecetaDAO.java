package dao;

import conexion.Conexion;
import modelo.DetalleReceta;
import modelo.Receta;

import java.sql.*;

public class RecetaDAO {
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
