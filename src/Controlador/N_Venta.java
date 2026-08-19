package Controlador;

import Modelo.M_DetalleVenta;
import Modelo.M_Venta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class N_Venta {

    private Connection cn = Conexion.conectar();

    public DefaultTableModel mostrar() {
        String[] titulos = {"ID Producto", "Descripcion", "Cantidad", "Precio", "Igv", "Total"};
        return new DefaultTableModel(null, titulos);
    }

    public DefaultTableModel mostrar1(String buscar) {
        String[] titulos = {"ID Venta", "Cliente", "Fecha", "Empleado", "Comprobante", "Numero", "Estado", "Sub Total", "Impuesto", "Total"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);
        String sql = "SELECT v.idventa, CONCAT(c.nombre,' ',c.apellidos) AS cliente, v.fecha, "
                + "CONCAT(e.nombre,' ',e.apellidos) AS empleado, v.tipo_documento, "
                + "CONCAT(COALESCE(v.serie,''), '-', v.num_documento) AS numero, v.estado, "
                + "v.subtotal, v.igv, v.total "
                + "FROM ventas v "
                + "INNER JOIN clientes c ON v.idcliente=c.idcliente "
                + "INNER JOIN usuarios u ON v.idusuario=u.idusuario "
                + "INNER JOIN empleados e ON u.idempleado=e.idempleado "
                + "WHERE CONCAT(c.nombre,' ',c.apellidos) LIKE ? "
                + "OR CONCAT(e.nombre,' ',e.apellidos) LIKE ? "
                + "OR v.num_documento LIKE ? OR v.tipo_documento LIKE ? "
                + "ORDER BY v.idventa DESC";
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
            JOptionPane.showMessageDialog(null, e.getMessage(), "Ventas", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }

    public int registrarVenta(M_Venta venta, List<M_DetalleVenta> detalles) {
        Connection conexion = null;
        try {
            conexion = Conexion.conectar();
            if (conexion == null) {
                throw new IllegalStateException("No se pudo conectar con la base de datos.");
            }
            conexion.setAutoCommit(false);

            String sqlVenta = "INSERT INTO ventas(fecha,hora,serie,num_documento,tipo_documento,subtotal,igv,total,estado,idusuario,idcliente) "
                    + "VALUES(?,?,?,?,?,?,?,?,?,?,?)";
            int idVenta;
            try (PreparedStatement pst = conexion.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                pst.setString(1, Funciones.getFechaHactual());
                pst.setString(2, Funciones.getHoraHactual());
                pst.setString(3, venta.getSerie());
                pst.setString(4, venta.getNum_documento());
                pst.setString(5, venta.getTipo_documento());
                pst.setDouble(6, venta.getSubtotal());
                pst.setDouble(7, venta.getIgv());
                pst.setDouble(8, venta.getTotal());
                pst.setString(9, venta.getEstado());
                pst.setInt(10, venta.getIdusuario());
                pst.setString(11, venta.getIdcliente());
                pst.executeUpdate();

                try (ResultSet keys = pst.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new IllegalStateException("No se pudo obtener el número de la venta.");
                    }
                    idVenta = keys.getInt(1);
                }
            }

            String sqlDetalle = "INSERT INTO detalle_ventas(idvent,idproducto,cantidad,precio,total) VALUES(?,?,?,?,?)";
            String sqlStock = "UPDATE productos SET cantidad=cantidad-? WHERE idproducto=? AND cantidad>=?";
            try (PreparedStatement det = conexion.prepareStatement(sqlDetalle);
                 PreparedStatement stock = conexion.prepareStatement(sqlStock)) {
                for (M_DetalleVenta detalle : detalles) {
                    det.setInt(1, idVenta);
                    det.setString(2, detalle.getIdproducto());
                    det.setInt(3, detalle.getCantidad());
                    det.setDouble(4, detalle.getPrecio());
                    det.setDouble(5, detalle.getTotal());
                    det.addBatch();

                    stock.setInt(1, detalle.getCantidad());
                    stock.setString(2, detalle.getIdproducto());
                    stock.setInt(3, detalle.getCantidad());
                    if (stock.executeUpdate() != 1) {
                        throw new IllegalStateException("Stock insuficiente para el producto " + detalle.getIdproducto());
                    }
                }
                det.executeBatch();
            }

            conexion.commit();
            return idVenta;
        } catch (Exception e) {
            if (conexion != null) {
                try {
                    conexion.rollback();
                } catch (Exception ignored) {
                }
            }
            JOptionPane.showMessageDialog(null, e.getMessage(), "Venta", JOptionPane.ERROR_MESSAGE);
            return -1;
        } finally {
            if (conexion != null) {
                try {
                    conexion.setAutoCommit(true);
                    conexion.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public boolean InsertarVentas(M_Venta venta) {
        try {
            String sql = "INSERT INTO ventas(fecha,hora,serie,num_documento,tipo_documento,subtotal,igv,total,estado,idusuario,idcliente) "
                    + "VALUES(?,?,?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement pst = cn.prepareStatement(sql)) {
                pst.setString(1, Funciones.getFechaHactual());
                pst.setString(2, Funciones.getHoraHactual());
                pst.setString(3, venta.getSerie());
                pst.setString(4, venta.getNum_documento());
                pst.setString(5, venta.getTipo_documento());
                pst.setDouble(6, venta.getSubtotal());
                pst.setDouble(7, venta.getIgv());
                pst.setDouble(8, venta.getTotal());
                pst.setString(9, venta.getEstado());
                pst.setInt(10, venta.getIdusuario());
                pst.setString(11, venta.getIdcliente());
                return pst.executeUpdate() > 0;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Venta", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public String IdVentas() {
        try (PreparedStatement pst = cn.prepareStatement("SELECT COALESCE(MAX(idventa),0) FROM ventas");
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
        String sql = "SELECT COALESCE(MAX(CAST(num_documento AS UNSIGNED)),0)+1 FROM ventas WHERE UPPER(tipo_documento)=?";
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, tipo);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 1;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Venta", JOptionPane.ERROR_MESSAGE);
            return 1;
        }
    }
}
