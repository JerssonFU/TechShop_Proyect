package Controlador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class N_Reporte {

    private Connection cn = Conexion.conectar();

    public DefaultTableModel obtener(String tipo, String buscar) {
        String sql;
        String filtro = "%" + (buscar == null ? "" : buscar.trim()) + "%";

        switch (tipo) {
            case "VENTAS":
                sql = "SELECT v.idventa AS ID, v.fecha AS Fecha, CONCAT(COALESCE(v.serie,''),'-',v.num_documento) AS Comprobante, "
                        + "v.tipo_documento AS Tipo, CONCAT(c.nombre,' ',c.apellidos) AS Cliente, "
                        + "CONCAT(e.nombre,' ',e.apellidos) AS Empleado, v.subtotal AS Subtotal, v.igv AS IGV, v.total AS Total "
                        + "FROM ventas v INNER JOIN clientes c ON v.idcliente=c.idcliente "
                        + "INNER JOIN usuarios u ON v.idusuario=u.idusuario "
                        + "INNER JOIN empleados e ON u.idempleado=e.idempleado "
                        + "WHERE CONCAT(c.nombre,' ',c.apellidos) LIKE ? OR v.num_documento LIKE ? "
                        + "ORDER BY v.idventa DESC";
                break;
            case "COMPRAS":
                sql = "SELECT c.idcompra AS ID, c.fecha AS Fecha, c.num_documento AS Comprobante, c.tipo_documento AS Tipo, "
                        + "p.razonsocial AS Proveedor, CONCAT(e.nombre,' ',e.apellidos) AS Empleado, "
                        + "c.subtotal AS Subtotal, c.igv AS IGV, c.total AS Total "
                        + "FROM compras c INNER JOIN proveedor p ON c.idproveedor=p.idproveedor "
                        + "INNER JOIN usuarios u ON c.idusuario=u.idusuario "
                        + "INNER JOIN empleados e ON u.idempleado=e.idempleado "
                        + "WHERE p.razonsocial LIKE ? OR c.num_documento LIKE ? ORDER BY c.idcompra DESC";
                break;
            case "PRODUCTOS":
                sql = "SELECT p.idproducto AS ID, p.serie AS Serie, p.nombre AS Producto, c.descripcion AS Categoria, "
                        + "p.prec_compra AS Precio_Compra, p.prec_venta AS Precio_Venta, p.cantidad AS Stock "
                        + "FROM productos p INNER JOIN categoria c ON p.idcategoria=c.idcategoria "
                        + "WHERE p.nombre LIKE ? OR p.serie LIKE ? ORDER BY p.nombre";
                break;
            case "CLIENTES":
                sql = "SELECT idcliente AS ID, nombre AS Nombre, apellidos AS Apellidos, dni AS DNI, ruc AS RUC, "
                        + "telefono AS Telefono, direccion AS Direccion FROM clientes "
                        + "WHERE nombre LIKE ? OR apellidos LIKE ? ORDER BY nombre";
                break;
            case "EMPLEADOS":
                sql = "SELECT idempleado AS ID, nombre AS Nombre, apellidos AS Apellidos, dni AS DNI, "
                        + "telefono AS Telefono, direccion AS Direccion FROM empleados "
                        + "WHERE nombre LIKE ? OR apellidos LIKE ? ORDER BY nombre";
                break;
            default:
                return new DefaultTableModel();
        }

        DefaultTableModel modelo = new DefaultTableModel();
        try (PreparedStatement pst = cn.prepareStatement(sql)) {
            pst.setString(1, filtro);
            pst.setString(2, filtro);
            try (ResultSet rs = pst.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int columnas = md.getColumnCount();
                for (int i = 1; i <= columnas; i++) {
                    modelo.addColumn(md.getColumnLabel(i).replace('_', ' '));
                }
                while (rs.next()) {
                    Object[] fila = new Object[columnas];
                    for (int i = 0; i < columnas; i++) {
                        fila[i] = rs.getObject(i + 1);
                    }
                    modelo.addRow(fila);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Reportes", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }
}
