/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author Lenovo
 */
public class Conexion {
    
    // Configura tus datos de conexión según tu base en pgAdmin4
    private static final String URL = "jdbc:postgresql://localhost:5432/Practica2DAM";
    private static final String USUARIO = "postgres"; 
    private static final String CONTRASENA = "20040522";

    public static Connection conectar() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL, USUARIO, CONTRASENA);
            System.out.println("Conexión exitosa a la base de datos PostgreSQL.");
        } catch (SQLException e) {
            System.err.println("Error al conectar: " + e.getMessage());
        }
        return conn;
    }
    
    /*public static void main(String[] args) {
        conectar();
    }*/
}
