package Controlador;

import Modelo.M_DetalleCompra;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class N_DetalleCompra {

    private Connection cn = Conexion.conectar();

    public DefaultTableModel mostrar(String buscar) {
        String[] titulos = {"ID", "ID Compra", "Producto", "Cantidad", "Precio", "Total"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);
        String sql = "SELECT d.iddetallecompra,d.idcompra,p.nombre,d.cantidad,d.precio,d.total "
                + "FROM detalle_compras d INNER JOIN productos p ON d.idproducto=p.idproducto "
                + "WHERE d.idcompra=? ORDER BY d.iddetallecompra";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setInt(1, Integer.parseInt(buscar));
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getObject(1), rs.getObject(2), rs.getObject(3),
                        rs.getObject(4), rs.getObject(5), rs.getObject(6)
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Detalle de compra", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }

    public boolean InsetarDetalleCompra(M_DetalleCompra dts) {
        String sql = "INSERT INTO detalle_compras(idcompra,idproducto,cantidad,precio,total) VALUES(?,?,?,?,?)";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setInt(1, dts.getIdcompra());
            pst.setString(2, dts.getIdproducto());
            pst.setInt(3, dts.getCantidad());
            pst.setDouble(4, dts.getPrecio());
            pst.setDouble(5, dts.getTotal());
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Detalle de compra", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
