package Controlador;

import Modelo.M_Categoria;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.swing.JOptionPane;

public class N_Categoria {

    private Connection cn = Conexion.conectar();

    public boolean insertar(M_Categoria dts) {
        try (PreparedStatement pst = cn.prepareStatement("INSERT INTO categoria(descripcion) VALUES(?)")) {
            pst.setString(1, dts.getNcategoria());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Categorías", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
