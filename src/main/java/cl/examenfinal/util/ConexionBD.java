package cl.examenfinal.util;

import java.sql.*;

public class ConexionBD {
    private static final String URL =
            "jdbc:mysql://localhost:3306/bicilog?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USUARIO = "bicilog_app";
    private static final String CLAVE = "Bicilog2026";

    private ConexionBD() {
    }

    /**

     @return una conexión abierta a la base de datos. Quien la utiliza debe cerrarla.
     @throws SQLException si no es posible conectarse.*/
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);}
}

