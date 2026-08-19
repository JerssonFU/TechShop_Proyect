package Controlador;

import Modelo.M_Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class N_Usuario {

    private Connection cn = Conexion.conectar();
    public int totalregistros;

    public DefaultTableModel mostrar(String buscar) {
        String[] titulos = {"ID Usuario", "Id Empleado", "Nombre", "Apellidos", "Usuario", "Password", "Acceso", "Estado"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);
        String sql = "SELECT u.idusuario,u.idempleado,e.nombre,e.apellidos,u.usuario,u.password,u.acceso,u.estado "
                + "FROM usuarios u INNER JOIN empleados e ON u.idempleado=e.idempleado "
                + "WHERE e.nombre LIKE ? OR e.apellidos LIKE ? OR u.usuario LIKE ? ORDER BY u.idusuario";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            String filtro = "%" + (buscar == null ? "" : buscar.trim()) + "%";
            pst.setString(1, filtro);
            pst.setString(2, filtro);
            pst.setString(3, filtro);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[8];
                    for (int i = 0; i < row.length; i++) row[i] = rs.getObject(i + 1);
                    modelo.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Usuarios", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }

    public boolean insertar(M_Usuario dts) {
        String sql = "INSERT INTO usuarios(idempleado,usuario,password,acceso,estado) VALUES(?,?,?,?,?)";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, dts.getIdempleado());
            pst.setString(2, dts.getUsuario());
            pst.setString(3, dts.getPassword());
            pst.setString(4, dts.getAcceso());
            pst.setString(5, dts.getEstado());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Usuarios", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean editar(M_Usuario dts) {
        String sql = "UPDATE usuarios SET usuario=?,password=?,acceso=?,estado=? WHERE idusuario=?";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, dts.getUsuario());
            pst.setString(2, dts.getPassword());
            pst.setString(3, dts.getAcceso());
            pst.setString(4, dts.getEstado());
            pst.setInt(5, dts.getIdusuario());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Usuarios", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean eliminar(M_Usuario dts) {
        try (PreparedStatement pst = cn.prepareStatement("DELETE FROM usuarios WHERE idusuario=?")) {
            pst.setInt(1, dts.getIdusuario());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Usuarios", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public DefaultTableModel logeo(String usuario, String password) {
        String[] titulos = {"ID Usuario", "Id Empleado", "Nombre", "Apellidos", "Usuario", "Password", "Acceso", "Estado"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);
        String sql = "SELECT u.idusuario,u.idempleado,e.nombre,e.apellidos,u.usuario,u.password,u.acceso,u.estado "
                + "FROM usuarios u INNER JOIN empleados e ON u.idempleado=e.idempleado "
                + "WHERE u.usuario=? AND u.password=? AND UPPER(u.estado)='SI'";
        totalregistros = 0;
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, usuario);
            pst.setString(2, password);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[8];
                    for (int i = 0; i < row.length; i++) row[i] = rs.getObject(i + 1);
                    modelo.addRow(row);
                    totalregistros++;
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Inicio de sesión", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }
}
