package Controlador;

import java.sql.Connection;

public class TestConection {
    public static void main(String[] args) {
        Connection conn = Conexion.conectar();
        if (conn != null) {
            System.out.println("Connection successful!");
        } else {
            System.out.println("Connection failed!");
        }
    }
}
