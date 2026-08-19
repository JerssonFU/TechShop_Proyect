package Controlador;

import java.awt.Component;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.MessageFormat;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;

public class ImpresionComprobante {

    public static void imprimirVenta(int idVenta, Component parent) {
        String comprobante = construirVenta(idVenta);
        if (comprobante == null) {
            JOptionPane.showMessageDialog(parent, "No se pudo cargar el comprobante.", "Imprimir", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextArea area = new JTextArea(comprobante);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
        area.setLineWrap(false);

        try {
            boolean impreso = area.print(
                    new MessageFormat("TechShop - Comprobante de venta"),
                    null,
                    true,
                    null,
                    null,
                    true
            );
            if (!impreso) {
                return;
            }
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Imprimir", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String construirVenta(int idVenta) {
        Connection cn = Conexion.conectar();
        if (cn == null) {
            return null;
        }

        String cabecera = "SELECT v.idventa,v.fecha,v.hora,v.serie,v.num_documento,v.tipo_documento,"
                + "v.subtotal,v.igv,v.total,c.nombre,c.apellidos,c.dni,c.ruc,c.direccion,"
                + "CONCAT(e.nombre,' ',e.apellidos) AS empleado "
                + "FROM ventas v INNER JOIN clientes c ON v.idcliente=c.idcliente "
                + "INNER JOIN usuarios u ON v.idusuario=u.idusuario "
                + "INNER JOIN empleados e ON u.idempleado=e.idempleado WHERE v.idventa=?";

        String detalle = "SELECT p.nombre,d.cantidad,d.precio,d.total "
                + "FROM detalle_ventas d INNER JOIN productos p ON d.idproducto=p.idproducto "
                + "WHERE d.idvent=? ORDER BY d.iddetalleventas";

        try (PreparedStatement pc = cn.prepareStatement(cabecera)) {
            pc.setInt(1, idVenta);
            try (ResultSet rs = pc.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                String tipo = rs.getString("tipo_documento");
                String serie = rs.getString("serie");
                String numero = rs.getString("num_documento");
                String cliente = rs.getString("nombre") + " " + rs.getString("apellidos");
                String dni = rs.getString("dni");
                String ruc = rs.getString("ruc");
                String direccion = rs.getString("direccion");

                StringBuilder sb = new StringBuilder();
                sb.append("============================================================\n");
                sb.append("                         TECHSHOP\n");
                sb.append("                    RUC: 2010345673245\n");
                sb.append("                    ").append(tipo).append(" DE VENTA\n");
                sb.append("              ").append(serie).append("-").append(numero).append("\n");
                sb.append("============================================================\n");
                sb.append("Fecha: ").append(rs.getString("fecha")).append("   Hora: ").append(rs.getString("hora")).append("\n");
                sb.append("Cliente: ").append(cliente).append("\n");
                if ("FACTURA".equalsIgnoreCase(tipo)) {
                    sb.append("RUC: ").append(valor(ruc)).append("\n");
                } else {
                    sb.append("DNI: ").append(valor(dni)).append("\n");
                }
                sb.append("Direccion: ").append(valor(direccion)).append("\n");
                sb.append("Atendido por: ").append(rs.getString("empleado")).append("\n");
                sb.append("------------------------------------------------------------\n");
                sb.append(String.format("%-28s %5s %10s %10s%n", "Producto", "Cant.", "P.Unit", "Total"));
                sb.append("------------------------------------------------------------\n");

                try (PreparedStatement pd = cn.prepareStatement(detalle)) {
                    pd.setInt(1, idVenta);
                    try (ResultSet rd = pd.executeQuery()) {
                        while (rd.next()) {
                            String producto = rd.getString(1);
                            if (producto.length() > 28) {
                                producto = producto.substring(0, 28);
                            }
                            sb.append(String.format("%-28s %5d %10.2f %10.2f%n",
                                    producto,
                                    rd.getInt(2),
                                    rd.getDouble(3),
                                    rd.getDouble(4)));
                        }
                    }
                }

                sb.append("------------------------------------------------------------\n");
                sb.append(String.format("%45s %12.2f%n", "SUBTOTAL S/.", rs.getDouble("subtotal")));
                sb.append(String.format("%45s %12.2f%n", "IGV S/.", rs.getDouble("igv")));
                sb.append(String.format("%45s %12.2f%n", "TOTAL S/.", rs.getDouble("total")));
                sb.append("============================================================\n");
                sb.append("                  Gracias por su compra\n");
                sb.append("============================================================\n");
                return sb.toString();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Comprobante", JOptionPane.ERROR_MESSAGE);
            return null;
        } finally {
            try {
                cn.close();
            } catch (Exception ignored) {
            }
        }
    }

    private static String valor(String valor) {
        return valor == null || valor.trim().isEmpty() ? "-" : valor;
    }
}
