package dao;

import conexion.Conexion;
import modelo.Medicamento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicamentoDAO {
    public List<Medicamento> listar() {

        List<Medicamento> medicamentos = new ArrayList<>();

        String sql = """
                SELECT IdMedicamento, Descripcion
                FROM MEDICAMENTO
                ORDER BY Descripcion
                """;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Medicamento medicamento =
                        new Medicamento(rs.getString("Descripcion"));

                medicamento.setIdMedicamento(
                        rs.getInt("IdMedicamento")
                );

                medicamentos.add(medicamento);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return medicamentos;
    }

    public boolean registrar(Medicamento medicamento) {

        String sql = """
                INSERT INTO MEDICAMENTO (Descripcion)
                VALUES (?)
                """;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, medicamento.getDescripcion());

            if (ps.executeUpdate() == 0) {
                return false;
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    medicamento.setIdMedicamento(rs.getInt(1));
                }
            }

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean modificar(Medicamento medicamento) {

        String sql = """
                UPDATE MEDICAMENTO
                SET Descripcion = ?
                WHERE IdMedicamento = ?
                """;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, medicamento.getDescripcion());
            ps.setInt(2, medicamento.getIdMedicamento());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Medicamento> buscarMedicamentos(String descripcion) {
        
        List<Medicamento> medicamentos = new ArrayList<>();

        String sql = """
            SELECT IdMedicamento, Descripcion
            FROM MEDICAMENTO
            WHERE Descripcion LIKE ?
            ORDER BY Descripcion
            """;
        try (Connection con = Conexion.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {

            String filtro = descripcion == null ? "" : descripcion.trim();
            ps.setString(1, "%" + filtro + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) { 
                    Medicamento medicamento = new Medicamento(rs.getString("Descripcion"));
                    medicamento.setIdMedicamento(rs.getInt("IdMedicamento"));
                    medicamentos.add(medicamento); 
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return medicamentos;
    }

}
