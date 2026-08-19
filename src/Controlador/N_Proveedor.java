
package Controlador;

import Modelo.M_Proveedor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Clase N_Proveedor para manejar las operaciones CRUD de proveedores.
 * Conexión a MySQL (PHPMyAdmin).
 */
public class N_Proveedor {
    private Conexion SQL = new Conexion();
    private Connection cn = SQL.conectar();
    String sql = "";

    public DefaultTableModel mostrar(String buscar) {
        DefaultTableModel modelo;
        String[] titulos = {"ID", "Razon Social", "Ruc", "Telefono", "Direccion"};
        modelo = new DefaultTableModel(null, titulos);
        String[] registro = new String[5];

        sql = "SELECT * FROM proveedor WHERE razonsocial LIKE ?";
        try {
            PreparedStatement pst = cn.prepareStatement(sql);
            pst.setString(1, "%" + buscar + "%");
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                registro[0] = rs.getString("idproveedor");
                registro[1] = rs.getString("razonsocial");
                registro[2] = rs.getString("ruc");
                registro[3] = rs.getString("telefono");
                registro[4] = rs.getString("direccion");
                modelo.addRow(registro);
            }
            return modelo;
        } catch (Exception e) {
            JOptionPane.showConfirmDialog(null, e);
            return null;
        }
    }

    public boolean insertar(M_Proveedor dts) {
        sql = "INSERT INTO proveedor (idproveedor, razonsocial, ruc, telefono, direccion) VALUES (?, ?, ?, ?, ?)";
        try {
            PreparedStatement pst = cn.prepareStatement(sql);
            pst.setString(1, dts.getIdprovedor());
            pst.setString(2, dts.getRazonsocial());
            pst.setString(3, dts.getRuc());
            pst.setString(4, dts.getTelefono());
            pst.setString(5, dts.getDireccion());

            int n = pst.executeUpdate();
            return n != 0;
        } catch (Exception e) {
            JOptionPane.showConfirmDialog(null, e);
            return false;
        }
    }

    public boolean editar(M_Proveedor dts) {
        sql = "UPDATE proveedor SET razonsocial = ?, ruc = ?, telefono = ?, direccion = ? WHERE idproveedor = ?";
        try {
            PreparedStatement pst = cn.prepareStatement(sql);
            pst.setString(1, dts.getRazonsocial());
            pst.setString(2, dts.getRuc());
            pst.setString(3, dts.getTelefono());
            pst.setString(4, dts.getDireccion());
            pst.setString(5, dts.getIdprovedor());

            int n = pst.executeUpdate();
            return n != 0;
        } catch (Exception e) {
            JOptionPane.showConfirmDialog(null, e);
            return false;
        }
    }

    public boolean eliminar(M_Proveedor dts) {
        sql = "DELETE FROM proveedor WHERE idproveedor = ?";
        try {
            PreparedStatement pst = cn.prepareStatement(sql);
            pst.setString(1, dts.getIdprovedor());

            int n = pst.executeUpdate();
            return n != 0;
        } catch (Exception e) {
            JOptionPane.showConfirmDialog(null, e);
            return false;
        }
    }

    public int generarIdProveedor() {
        sql = "SELECT MAX(idproveedor) AS id FROM proveedor";
        int cod = 0;

        try {
            Statement st = cn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            if (rs.next()) {
                cod = rs.getInt("id") + 1;
            }
        } catch (SQLException el) {
            JOptionPane.showMessageDialog(null, "error sql: " + el.getMessage());
        }
        return cod;
    }
}

