package org.example.pixelrent.bbdd;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/pixelrent_db?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection obtenerConexion() throws PersistenceException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new PersistenceException("No se encontro el driver JDBC de MySQL.", e);
        } catch (SQLException e) {
            throw new PersistenceException("No se pudo conectar a la base de datos MySQL.", e);
        }
    }
}
