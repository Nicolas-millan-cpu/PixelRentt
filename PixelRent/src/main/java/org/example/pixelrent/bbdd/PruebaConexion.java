package org.example.pixelrent.bbdd;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {
    public static void main(String[] args) {
        try (Connection conn = ConexionBD.obtenerConexion()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Conexion exitosa a MySQL (pixelrent_db).");
            }
        } catch (PersistenceException e) {
            System.out.println("Error de persistencia al probar conexion: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error SQL al cerrar conexion: " + e.getMessage());
        }
    }
}
