package dao;

import java.sql.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import conexion.Conexion;
import modelo.Atencion;
import modelo.Diagnostico;

public class DiagnosticoDAO {

    public record AtencionResumen(int idAtencion, LocalDate fecha, String motivo, String dni, String paciente) {
        @Override
        public String toString() {
            return "N° " + idAtencion + " | " + fecha + " | " + paciente + " (" + dni + ")";
        }
    }

    public static void registrar(Diagnostico d) throws SQLException {
        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_RegistrarDiagnostico(?,?)}")) {

            cs.setString(1, d.getDescripcion());
            cs.setString(2, d.getTipoDiagnostico());

            boolean hayResultado = cs.execute();
            if (hayResultado) {
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs.next()) {
                        d.setIdDiagnostico(rs.getInt("IdDiagnostico"));
                    }
                }
            }
        }
    }

    // CATALOGO DE DIAGNOSTICOS
    public static List<Diagnostico> listar() throws SQLException {
        List<Diagnostico> lista = new ArrayList<>();

        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_ListarDiagnosticos}");
                ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                lista.add(armar(rs));
            }
        }
        return lista;
    }
    public static List<Diagnostico> listarPorAtencion(int idAtencion) throws SQLException {
        List<Diagnostico> lista = new ArrayList<>();

        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_ListarDiagnosticosPorAtencion(?)}")) {

            cs.setInt(1, idAtencion);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(armar(rs));
                }
            }
        }
        return lista;
    }
    public static List<AtencionResumen> listarAtenciones() throws SQLException {
        List<AtencionResumen> lista = new ArrayList<>();

        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_ListarAtencionesResumen}");
                ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                lista.add(new AtencionResumen(
                        rs.getInt("IdAtencion"),
                        rs.getDate("FechaAtencion").toLocalDate(),
                        rs.getString("Motivo"),
                        rs.getString("DNI"),
                        rs.getString("Paciente")));
            }
        }
        return lista;
    }

    private static Diagnostico armar(ResultSet rs) throws SQLException {
        Diagnostico d = new Diagnostico(
                rs.getString("Descripcion"),
                rs.getString("TipoDiagnostico"));
        d.setIdDiagnostico(rs.getInt("IdDiagnostico"));
        return d;
    }

    // Método para modificar un diagnóstico existente
    public static boolean modificar(Diagnostico d) throws SQLException {

        try (Connection cn = Conexion.conectar();
                CallableStatement cs = cn.prepareCall("{call USP_ModificarDiagnostico(?,?,?)}")) {

            cs.setString(1, d.getDescripcion());
            cs.setString(2, d.getTipoDiagnostico());
            cs.setInt(3, d.getIdDiagnostico());

            int filas = cs.executeUpdate();
            return filas > 0;
        }
    }
    
    // RF-32: ASOCIAR DIAGNOSTICOS A UNA ATENCION
    public static void agregarDiagnostico(Connection cn, Atencion atencion) throws SQLException {
        for (Diagnostico d : atencion.getDiagnosticos()) {
            try (CallableStatement cs = cn.prepareCall("{call USP_AgregarDiagnosticoAtencion(?,?)}")) {
                cs.setInt(1, atencion.getIdAtencion());
                cs.setInt(2, d.getIdDiagnostico());
                cs.execute();
            }
        }
    }
}
