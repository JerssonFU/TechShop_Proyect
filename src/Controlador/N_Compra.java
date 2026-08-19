package Controlador;

import Modelo.M_Compra;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class N_Compra {

    private Connection cn = Conexion.conectar();

    public DefaultTableModel mostrar() {
        String[] titulos = {"ID Producto", "Descripcion", "Cantidad", "Precio", "Igv", "Total"};
        return new DefaultTableModel(null, titulos);
    }

    public DefaultTableModel mostrar1(String buscar) {
        String[] titulos = {"ID Compra", "Proveedor", "Fecha", "Empleado", "Comprobante", "Numero", "Estado", "Sub Total", "Impuesto", "Total"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);
        String sql = "SELECT c.idcompra,p.razonsocial,c.fecha,CONCAT(e.nombre,' ',e.apellidos),"
                + "c.tipo_documento,c.num_documento,c.estado,c.subtotal,c.igv,c.total "
                + "FROM compras c "
                + "INNER JOIN proveedor p ON c.idproveedor=p.idproveedor "
                + "INNER JOIN usuarios u ON c.idusuario=u.idusuario "
                + "INNER JOIN empleados e ON u.idempleado=e.idempleado "
                + "WHERE p.razonsocial LIKE ? OR CONCAT(e.nombre,' ',e.apellidos) LIKE ? "
                + "OR c.num_documento LIKE ? OR c.tipo_documento LIKE ? "
                + "ORDER BY c.idcompra DESC";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            String filtro = "%" + (buscar == null ? "" : buscar.trim()) + "%";
            for (int i = 1; i <= 4; i++) {
                pst.setString(i, filtro);
            }
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object[] registro = new Object[10];
                    for (int i = 0; i < registro.length; i++) {
                        registro[i] = rs.getObject(i + 1);
                    }
                    modelo.addRow(registro);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Compras", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }

    public boolean InsertarCompra(M_Compra dts) {
        String sql = "INSERT INTO compras(fecha,hora,num_documento,tipo_documento,subtotal,igv,total,estado,idusuario,idproveedor) "
                + "VALUES(?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, Funciones.getFechaHactual());
            pst.setString(2, Funciones.getHoraHactual());
            pst.setString(3, dts.getNum_documento());
            pst.setString(4, dts.getTipo_documento());
            pst.setDouble(5, dts.getSubtotal());
            pst.setDouble(6, dts.getIgv());
            pst.setDouble(7, dts.getTotal());
            pst.setString(8, dts.getEstado());
            pst.setInt(9, dts.getIdusuario());
            pst.setString(10, dts.getIdproveedor());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Compra", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public String IdCompra() {
        try (PreparedStatement pst = cn.prepareStatement("SELECT COALESCE(MAX(idcompra),0) FROM compras");
             ResultSet rs = pst.executeQuery()) {
            return rs.next() ? rs.getString(1) : "0";
        } catch (Exception e) {
            return "0";
        }
    }

    public int Gnerarcomprobantefactura() {
        return generarCorrelativo("FACTURA");
    }

    public int Gnerarcomprobanteboleta() {
        return generarCorrelativo("BOLETA");
    }

    private int generarCorrelativo(String tipo) {
        String sql = "SELECT COALESCE(MAX(CAST(num_documento AS UNSIGNED)),0)+1 FROM compras WHERE UPPER(tipo_documento)=?";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, tipo);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 1;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Compra", JOptionPane.ERROR_MESSAGE);
            return 1;
        }
    }
}
