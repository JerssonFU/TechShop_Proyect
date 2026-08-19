package Controlador;

import Modelo.M_Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class N_Producto {

    private Connection cn = Conexion.conectar();

    public DefaultTableModel mostrar(String buscar) {
        String[] titulos = {"ID", "Serie", "Nombre", "Fecha Ingreso", "Fecha Vencimiento", "Precio Compra", "Precio Venta", "Cantidad", "ID Cat", "Categoria"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);
        String sql = "SELECT p.idproducto,p.serie,p.nombre,p.f_ingreso,p.f_vencimiento,p.prec_compra,p.prec_venta,p.cantidad,p.idcategoria,c.descripcion "
                + "FROM productos p INNER JOIN categoria c ON p.idcategoria=c.idcategoria "
                + "WHERE p.nombre LIKE ? OR p.serie LIKE ? ORDER BY p.nombre";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            String filtro = "%" + (buscar == null ? "" : buscar.trim()) + "%";
            pst.setString(1, filtro);
            pst.setString(2, filtro);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[10];
                    for (int i = 0; i < row.length; i++) row[i] = rs.getObject(i + 1);
                    modelo.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Productos", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }

    public boolean insertar(M_Producto dts) {
        String sql = "INSERT INTO productos(idproducto,serie,nombre,f_ingreso,f_vencimiento,prec_compra,prec_venta,cantidad,idcategoria) VALUES(?,?,?,?,?,?,?,0,?)";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, dts.getIdproducto());
            pst.setString(2, dts.getSerie());
            pst.setString(3, dts.getNombre());
            pst.setDate(4, dts.getF_ingreso());
            pst.setDate(5, dts.getF_vencimiento());
            pst.setDouble(6, dts.getP_compra());
            pst.setDouble(7, dts.getP_venta());
            pst.setInt(8, dts.getIdcategoria());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Productos", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean editar(M_Producto dts) {
        String sql = "UPDATE productos SET serie=?,nombre=?,f_ingreso=?,f_vencimiento=?,prec_compra=?,prec_venta=?,idcategoria=? WHERE idproducto=?";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, dts.getSerie());
            pst.setString(2, dts.getNombre());
            pst.setDate(3, dts.getF_ingreso());
            pst.setDate(4, dts.getF_vencimiento());
            pst.setDouble(5, dts.getP_compra());
            pst.setDouble(6, dts.getP_venta());
            pst.setInt(7, dts.getIdcategoria());
            pst.setString(8, dts.getIdproducto());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Productos", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public boolean eliminar(M_Producto dts) {
        try (PreparedStatement pst = cn.prepareStatement("DELETE FROM productos WHERE idproducto=?")) {
            pst.setString(1, dts.getIdproducto());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Productos", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public int generarIdProducto() {
        try (Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(CAST(idproducto AS UNSIGNED)),0)+1 FROM productos")) {
            return rs.next() ? rs.getInt(1) : 1;
        } catch (Exception e) {
            return 1;
        }
    }

    public boolean disminuir(int idproducto, int cantidad) {
        try (PreparedStatement pst = cn.prepareStatement("UPDATE productos SET cantidad=cantidad-? WHERE idproducto=? AND cantidad>=?")) {
            pst.setInt(1, cantidad);
            pst.setInt(2, idproducto);
            pst.setInt(3, cantidad);
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean aumentar(int idproducto, int cantidad) {
        try (PreparedStatement pst = cn.prepareStatement("UPDATE productos SET cantidad=cantidad+? WHERE idproducto=?")) {
            pst.setInt(1, cantidad);
            pst.setInt(2, idproducto);
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            return false;
        }
    }
}
