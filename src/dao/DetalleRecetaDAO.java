package dao;

import conexion.Conexion;
import modelo.DetalleReceta;
import modelo.Medicamento;
import modelo.Receta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetalleRecetaDAO {

    public boolean registrar(DetalleReceta detalle) {

        String sql = """
                INSERT INTO DETALLE_RECETA
                (IdReceta, IdMedicamento, Dosis, Frecuencia, Duracion)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, detalle.getReceta().getIdReceta());
            ps.setInt(2, detalle.getMedicamento().getIdMedicamento());
            ps.setString(3, detalle.getDosis());
            ps.setString(4, detalle.getFrecuencia());
            ps.setInt(5, detalle.getDuracion());

            if (ps.executeUpdate() == 0) {
                return false;
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    detalle.setIdDetalleReceta(rs.getInt(1));
                }
            }

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<DetalleReceta> listarPorReceta(Receta receta) {

        List<DetalleReceta> detalles = new ArrayList<>();

        String sql = """
                SELECT
                    dr.IdDetalleReceta,
                    dr.IdMedicamento,
                    m.Descripcion,
                    dr.Dosis,
                    dr.Frecuencia,
                    dr.Duracion
                FROM DETALLE_RECETA dr
                INNER JOIN MEDICAMENTO m
                    ON dr.IdMedicamento = m.IdMedicamento
                WHERE dr.IdReceta = ?
                ORDER BY dr.IdDetalleReceta
                """;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, receta.getIdReceta());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Medicamento medicamento =
                            new Medicamento(rs.getString("Descripcion"));

                    medicamento.setIdMedicamento(
                            rs.getInt("IdMedicamento")
                    );

                    DetalleReceta detalle = new DetalleReceta(
                            receta,
                            medicamento,
                            rs.getString("Dosis"),
                            rs.getString("Frecuencia"),
                            rs.getInt("Duracion")
                    );

                    detalle.setIdDetalleReceta(
                            rs.getInt("IdDetalleReceta")
                    );

                    detalles.add(detalle);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return detalles;
    }
}
