package Vista;

import Controlador.N_Reporte;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.MessageFormat;
import javax.swing.JButton;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

public class FrmReporte extends JInternalFrame {

    private final String tipo;
    private final String titulo;
    private final JTable tabla = new JTable();
    private final JTextField txtBuscar = new JTextField(24);

    public FrmReporte(String tipo, String titulo) {
        super(titulo, true, true, true, true);
        this.tipo = tipo;
        this.titulo = titulo;
        construir();
        cargar();
    }

    private void construir() {
        setSize(1100, 620);
        setLayout(new BorderLayout(8, 8));

        JPanel superior = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 18f));

        JButton btnBuscar = new JButton("Buscar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnImprimir = new JButton("Imprimir");

        superior.add(lblTitulo);
        superior.add(new JLabel("   Filtro:"));
        superior.add(txtBuscar);
        superior.add(btnBuscar);
        superior.add(btnActualizar);
        superior.add(btnImprimir);

        tabla.setAutoCreateRowSorter(true);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        add(superior, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> cargar());
        btnActualizar.addActionListener(e -> {
            txtBuscar.setText("");
            cargar();
        });
        btnImprimir.addActionListener(e -> imprimir());
        txtBuscar.addActionListener(e -> cargar());
    }

    private void cargar() {
        tabla.setModel(new N_Reporte().obtener(tipo, txtBuscar.getText()));
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            int ancho = 120;
            String nombre = tabla.getColumnName(i).toLowerCase();
            if (nombre.contains("cliente") || nombre.contains("proveedor")
                    || nombre.contains("empleado") || nombre.contains("direccion")
                    || nombre.contains("producto")) {
                ancho = 190;
            }
            tabla.getColumnModel().getColumn(i).setPreferredWidth(ancho);
        }
    }

    private void imprimir() {
        try {
            tabla.print(
                    JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat(titulo),
                    new MessageFormat("Página {0}")
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Imprimir", JOptionPane.ERROR_MESSAGE);
        }
    }
}
