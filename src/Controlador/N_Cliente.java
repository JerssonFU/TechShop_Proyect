package Controlador;

import Modelo.M_Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class N_Cliente {

    private Connection cn = Conexion.conectar();

    public DefaultTableModel mostrar(String buscar) {
        String[] titulos = {"ID", "Nombre", "Apellidos", "DNI", "RUC", "Edad", "Sexo", "Teléfono", "Dirección"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);
        String sql = "SELECT idcliente,nombre,apellidos,dni,ruc,edad,sexo,telefono,direccion "
                + "FROM clientes WHERE dni LIKE ? OR nombre LIKE ? OR apellidos LIKE ? ORDER BY nombre";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            String filtro = "%" + (buscar == null ? "" : buscar.trim()) + "%";
            pst.setString(1, filtro);
            pst.setString(2, filtro);
            pst.setString(3, filtro);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[9];
                    for (int i = 0; i < row.length; i++) row[i] = rs.getObject(i + 1);
                    modelo.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Clientes", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }

    public boolean insertar(M_Cliente dts) {
        String sql = "INSERT INTO clientes(idcliente,nombre,apellidos,dni,ruc,edad,sexo,telefono,direccion) VALUES(?,?,?,?,?,?,?,?,?)";
        return ejecutar(dts, sql, false);
    }

    public boolean editar(M_Cliente dts) {
        String sql = "UPDATE clientes SET nombre=?,apellidos=?,dni=?,ruc=?,edad=?,sexo=?,telefono=?,direccion=? WHERE idcliente=?";
        return ejecutar(dts, sql, true);
    }

    private boolean ejecutar(M_Cliente dts, String sql, boolean editar) {
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            if (!editar) {
                pst.setString(1, dts.getCodigo());
                pst.setString(2, dts.getNombres());
                pst.setString(3, dts.getApellidos());
                pst.setString(4, dts.getDni());
                pst.setString(5, dts.getRuc());
                pst.setInt(6, dts.getEdad());
                pst.setString(7, dts.getSexo());
                pst.setString(8, dts.getTelefono());
                pst.setString(9, dts.getDireccion());
            } else {
                pst.setString(1, dts.getNombres());
                pst.setString(2, dts.getApellidos());
                pst.setString(3, dts.getDni());
                pst.setString(4, dts.getRuc());
                pst.setInt(5, dts.getEdad());
                pst.setString(6, dts.getSexo());
                pst.setString(7, dts.getTelefono());
                pst.setString(8, dts.getDireccion());
                pst.setString(9, dts.getCodigo());
            }
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Clientes", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean eliminar(M_Cliente dts) {
        try (PreparedStatement pst = cn.prepareStatement("DELETE FROM clientes WHERE idcliente=?")) {
            pst.setString(1, dts.getCodigo());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Clientes", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public int generarIdCliente() {
        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(CAST(idcliente AS UNSIGNED)),0)+1 FROM clientes")) {
            return rs.next() ? rs.getInt(1) : 1;
        } catch (Exception e) {
            return 1;
        }
    }
}
