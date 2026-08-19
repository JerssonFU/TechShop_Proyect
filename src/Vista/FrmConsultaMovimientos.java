package Vista;

import Controlador.ImpresionComprobante;
import Controlador.N_Compra;
import Controlador.N_DetalleCompra;
import Controlador.N_DetalleVenta;
import Controlador.N_Venta;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.MessageFormat;
import javax.swing.JButton;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

public class FrmConsultaMovimientos extends JInternalFrame {

    public enum Tipo {
        VENTAS, COMPRAS
    }

    private final Tipo tipo;
    private final JTextField txtBuscar = new JTextField(25);
    private final JTable tabla = new JTable();

    public FrmConsultaMovimientos(Tipo tipo) {
        super(tipo == Tipo.VENTAS ? "Ventas Realizadas" : "Compras Realizadas", true, true, true, true);
        this.tipo = tipo;
        construir();
        cargar();
    }

    private void construir() {
        setSize(1100, 620);
        setLayout(new BorderLayout(8, 8));

        JPanel superior = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JLabel titulo = new JLabel(tipo == Tipo.VENTAS ? "Consulta de Ventas Realizadas" : "Consulta de Compras Realizadas");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));

        JButton btnBuscar = new JButton("Buscar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnDetalle = new JButton("Ver detalle");
        JButton btnImprimir = new JButton(tipo == Tipo.VENTAS ? "Imprimir comprobante" : "Imprimir listado");

        superior.add(titulo);
        superior.add(new JLabel("   Buscar:"));
        superior.add(txtBuscar);
        superior.add(btnBuscar);
        superior.add(btnActualizar);
        superior.add(btnDetalle);
        superior.add(btnImprimir);

        tabla.setAutoCreateRowSorter(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane scroll = new JScrollPane(tabla);

        add(superior, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> cargar());
        btnActualizar.addActionListener(e -> {
            txtBuscar.setText("");
            cargar();
        });
        btnDetalle.addActionListener(e -> mostrarDetalle());
        btnImprimir.addActionListener(e -> imprimir());

        txtBuscar.addActionListener(e -> cargar());
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    mostrarDetalle();
                }
            }
        });
    }

    private void cargar() {
        if (tipo == Tipo.VENTAS) {
            tabla.setModel(new N_Venta().mostrar1(txtBuscar.getText()));
        } else {
            tabla.setModel(new N_Compra().mostrar1(txtBuscar.getText()));
        }
        ajustarColumnas();
    }

    private void ajustarColumnas() {
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            int ancho = 110;
            String nombre = tabla.getColumnName(i).toLowerCase();
            if (nombre.contains("cliente") || nombre.contains("proveedor") || nombre.contains("empleado")) {
                ancho = 180;
            }
            tabla.getColumnModel().getColumn(i).setPreferredWidth(ancho);
        }
    }

    private Integer idSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro.");
            return null;
        }
        int modeloFila = tabla.convertRowIndexToModel(fila);
        return Integer.parseInt(tabla.getModel().getValueAt(modeloFila, 0).toString());
    }

    private void mostrarDetalle() {
        Integer id = idSeleccionado();
        if (id == null) {
            return;
        }

        JTable detalle = new JTable();
        if (tipo == Tipo.VENTAS) {
            detalle.setModel(new N_DetalleVenta().mostrar(String.valueOf(id)));
        } else {
            detalle.setModel(new N_DetalleCompra().mostrar(String.valueOf(id)));
        }
        detalle.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(detalle);
        scroll.setPreferredSize(new java.awt.Dimension(820, 300));
        JOptionPane.showMessageDialog(
                this,
                scroll,
                tipo == Tipo.VENTAS ? "Detalle de venta #" + id : "Detalle de compra #" + id,
                JOptionPane.PLAIN_MESSAGE
        );
    }

    private void imprimir() {
        if (tipo == Tipo.VENTAS) {
            Integer id = idSeleccionado();
            if (id != null) {
                ImpresionComprobante.imprimirVenta(id, this);
            }
            return;
        }

        try {
            tabla.print(
                    JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat("Compras Realizadas"),
                    new MessageFormat("Página {0}")
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Imprimir", JOptionPane.ERROR_MESSAGE);
        }
    }
}
