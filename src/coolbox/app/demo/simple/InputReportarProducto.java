package coolbox.app.demo.simple;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;
import raven.datetime.DatePicker;

import javax.swing.*;

public class InputReportarProducto extends JPanel {

    private JTextArea txtDescripcion;
    private JComboBox<String> cmbProblemas;
    private JTextField txtCantidad;

    public InputReportarProducto() {
        init();
    }

    private void init() {
        setLayout(new MigLayout("wrap 2,fillx,insets n 35 n 35", "[fill,200]"));

        // Informacion del Staff
        JLabel lbStaffInfo = new JLabel("Informacion del Staff");
        lbStaffInfo.putClientProperty(FlatClientProperties.STYLE, "font:bold +2;");
        add(lbStaffInfo, "gapy 10 10,span 2");

        add(new JLabel("Nombre"), "span 2");

        JTextField txtStaffName = new JTextField();
        txtStaffName.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nombre del staff");
        add(txtStaffName, "span 2,growx");

        // Informacion del reporte
        JLabel lbReportInfo = new JLabel("Informacion del reporte");
        lbReportInfo.putClientProperty(FlatClientProperties.STYLE, "font:bold +2;");
        add(lbReportInfo, "gapy 12 0,span 2");

        add(new JLabel("ID Item"), "gapy 5 0");
        add(new JLabel("Nombre del Item"), "gapy 5 0");

        JTextField txtItemId = new JTextField();
        JTextField txtItemName = new JTextField();

        txtItemId.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Coloque el ID para");
        txtItemName.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "autocompletar el campo");

        add(txtItemId);
        add(txtItemName);

        // Cantidad
        add(new JLabel("Cantidad a reportar"), "gapy 12 0,span 2");

        txtCantidad = new JTextField();
        txtCantidad.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ingrese la cantidad");
        txtCantidad.setEnabled(false);
        add(txtCantidad, "span 2,growx");

        // Fecha
        add(new JLabel("Fecha del reporte"), "gapy 12 0,span 2");

        JFormattedTextField dateEditor = new JFormattedTextField();
        DatePicker datePicker = new DatePicker();
        datePicker.setEditor(dateEditor);

        add(dateEditor, "span 2,growx");

        // Problemas frecuentes
        add(new JLabel("Problemas mas frecuentes"), "gapy 12 0,span 2");

        cmbProblemas = new JComboBox<>();
        cmbProblemas.addItem("Sin Stock");
        cmbProblemas.addItem("Producto defectuoso o dañado");
        cmbProblemas.addItem("Producto incompleto");
        cmbProblemas.addItem("Estado del empaque");

        cmbProblemas.addActionListener(e -> {
            String problema = (String) cmbProblemas.getSelectedItem();
            boolean habilitarCantidad = !"Sin Stock".equals(problema);

            txtCantidad.setEnabled(habilitarCantidad);

            if (!habilitarCantidad) {
                txtCantidad.setText("");
            }
        });

        add(cmbProblemas, "gapy n 5,span 2,growx");

        // Descripcion
        add(new JLabel("Descripcion del problema"), "gapy 12 0,span 2");

        txtDescripcion = new JTextArea();
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);

        JScrollPane scrollDescripcion = new JScrollPane(txtDescripcion);

        add(scrollDescripcion, "height 140,growx,span 2");
    }
}