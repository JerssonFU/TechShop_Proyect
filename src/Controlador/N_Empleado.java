package Controlador;

import Modelo.M_Empleado;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Clase para gestionar los empleados
 */
public class N_Empleado {
     private Conexion SQL= new Conexion();
     private Connection cn = SQL.conectar();
     String sql="";
     
     public DefaultTableModel mostrar(String buscar){
         DefaultTableModel modelo;
         
         String[] titulos = {"Codigo", "Nombre", "Apellidos", "Dni", "Telefono", "Direccion"};
         modelo = new DefaultTableModel(null, titulos);
         String[] registro = new String[6];
         
         sql = "SELECT * FROM empleados WHERE nombre LIKE '%" + buscar + "%' OR apellidos LIKE '%" + buscar + "%'";
         
         try {
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql);
             while (rs.next()) {
                registro[0] = rs.getString("idempleado");
                registro[1] = rs.getString("nombre");
                registro[2] = rs.getString("apellidos");
                registro[3] = rs.getString("dni");
                registro[4] = rs.getString("telefono");
                registro[5] = rs.getString("direccion");
                modelo.addRow(registro);
             }
             return modelo;
         } catch (Exception e) {
             JOptionPane.showMessageDialog(null, e);
             return null;
         }
     }
       
     public boolean insertar(M_Empleado dts){
         sql = "INSERT INTO empleados (idempleado, nombre, apellidos, dni, telefono, direccion) VALUES (?, ?, ?, ?, ?, ?)";
         try {
             PreparedStatement pst = cn.prepareStatement(sql);
             pst.setString(1, dts.getIdempleado());
             pst.setString(2, dts.getNombre());
             pst.setString(3, dts.getApellidos());
             pst.setString(4, dts.getDni());
             pst.setString(5, dts.getTelefono());
             pst.setString(6, dts.getDireccion());
             
             int n = pst.executeUpdate();
             return n != 0;
             
         } catch (Exception e) {
             JOptionPane.showMessageDialog(null, e);
             return false;
         }
     }
     
     public boolean editar(M_Empleado dts){
         sql = "UPDATE empleados SET nombre = ?, apellidos = ?, dni = ?, telefono = ?, direccion = ? WHERE idempleado = ?";
         try {
             PreparedStatement pst = cn.prepareStatement(sql);
             pst.setString(1, dts.getNombre());
             pst.setString(2, dts.getApellidos());
             pst.setString(3, dts.getDni());
             pst.setString(4, dts.getTelefono());
             pst.setString(5, dts.getDireccion());
             pst.setString(6, dts.getIdempleado());
             
             int n = pst.executeUpdate();
             return n != 0;
             
         } catch (Exception e) {
             JOptionPane.showMessageDialog(null, e);
             return false;
         }
     }
    
     public boolean eliminar(M_Empleado dts){
         sql = "DELETE FROM empleados WHERE idempleado = ?";
         try {
             PreparedStatement pst = cn.prepareStatement(sql);
             pst.setString(1, dts.getIdempleado());
             
             int n = pst.executeUpdate();
             return n != 0;
             
         } catch (Exception e) {
             JOptionPane.showMessageDialog(null, e);
             return false;
         }
     }

     public int generarIdEmpleado(){
         sql = "SELECT MAX(idempleado) AS id FROM empleados";
         int cod = 0;
         
         try {
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql);
             if (rs.next()) {
                 cod = rs.getInt("id") + 1;
             }
         } catch (SQLException e1) {
             JOptionPane.showMessageDialog(null, "Error SQL: " + e1.getMessage());
         }
         
         return cod;
     }  
}

