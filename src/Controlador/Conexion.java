package Controlador;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    static Connection conn = null;

    public static Connection conectar() {
        String url = "jdbc:mysql://localhost:3306/db_ventas"; // Update with your database URL
        String user = "root"; // Update with your MySQL username
        String password = ""; // Update with your MySQL password

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("Error loading MySQL driver: " + e.getMessage());
        }

        try {
            conn = DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            System.out.println("Connection error: " + e.getMessage());
        }

        return conn;
    }
}