
package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

//   private static final String URL =
//            "jdbc:sqlserver://localhost:1433;"
//            + "databaseName=ClinicaDB;"
//            + "encrypt=true;"
//            + "trustServerCertificate=true;";
//
//    private static final String USUARIO = "sa";
//    private static final String CLAVE = "sql";
//
//    public static Connection conectar() throws SQLException {
//        return DriverManager.getConnection(URL, USUARIO, CLAVE);
//    }

//    private static final String URL =
//            "jdbc:sqlserver://localhost:1435;"
//            + "databaseName=ClinicaDB;"
//            + "encrypt=true;"
//            + "trustServerCertificate=true;"
//            + "integratedSecurity=true;";


   private static final String URL =
            "jdbc:sqlserver://localhost\\SQLEXPRESS;"
                    + "databaseName=ClinicaDB;"
                    + "encrypt=true;"
                    + "trustServerCertificate=true;"
                    + "integratedSecurity=true;";


    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}
