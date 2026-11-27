package conexion;

public class PruebaConexion {

    public static void main(String[] args) {

        try {
            Conexion.conectar();
            System.out.println("Conexion exitosa");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}