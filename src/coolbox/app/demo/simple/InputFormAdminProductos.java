package coolbox.app.demo.simple;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import net.miginfocom.swing.MigLayout;
import val.modal.component.ModalBorderAction;
import val.modal.component.SimpleModalBorder;
import coolbox.app.demo.component.EmbeddedComboBox;
import coolbox.app.demo.model.ModelCategory;

import javax.swing.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class InputFormAdminProductos extends JPanel {

    public static int NEW_COUNTRY = 30;

    public InputFormAdminProductos() {
        init();
    }

    private void init() {
        setLayout(new MigLayout("fillx,wrap,insets 5 30 5 30,width 400", "[fill]", ""));
        txtIDProducto = new JTextField();

        JTextField txtNombreProducto = new JTextField();
        JTextField txtMarca = new JTextField();
        JTextField txtVariante = new JTextField();
        
        JTextField txtPrecio = new JTextField();
        txtPrecio.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "0.00");
        
        JLabel lblSol = new JLabel("S/.");
        lblSol.putClientProperty(FlatClientProperties.STYLE, "" + "border:0,8,0,0;");
        txtPrecio.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_COMPONENT, lblSol);
        setOnlyNumericFilter(txtPrecio);
        
        JTextField txtStock = new JTextField();
        JTextField txtStockMin = new JTextField();
        JTextField txtImagenURL = new JTextField();
        JComboBox<String> cmbAplicaDescuento = new JComboBox<>(new String[]{"NO", "SI"});
        JTextField txtDescAplica = new JTextField();
        comboCategoria = createEmbeddedComboBox(createCategoriaInitData(), e -> {
            ModalBorderAction borderAction = ModalBorderAction.getModalBorderAction(this);
            if (borderAction != null) {
                ModalBorderAction.getModalBorderAction(this).doAction(NEW_COUNTRY);
            }
        });

        JTextArea txtDescripcion = new JTextArea();
        txtDescripcion.setWrapStyleWord(true);
        txtDescripcion.setLineWrap(true);
        JScrollPane scroll = new JScrollPane(txtDescripcion);

        // style
        txtIDProducto.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ID PRODUCTO");
        txtNombreProducto.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "NOMBRE PRODUCTO");
        txtMarca.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "MARCA DEL PRODUCTO");
        txtStock.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "STOCK MAX");
        txtStockMin.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "STOCK MIN");
        txtDescAplica.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "COLOCAR DESC %");
        txtImagenURL.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "COLOCAR URL DE LA IMAGEN");

        // estado inicial: NO aplica descuento -> campo deshabilitado
        txtDescAplica.setEnabled(false);

        // listener: habilita/deshabilita txtDescAplica segun el combo
        cmbAplicaDescuento.addActionListener(e -> {
            boolean aplicaDescuento = "SI".equals(cmbAplicaDescuento.getSelectedItem());
            txtDescAplica.setEnabled(aplicaDescuento);
            if (!aplicaDescuento) {
                txtDescAplica.setText("");
            }
        });

        // add to panel
        add(new JLabel("Producto Info"), "gapy 5 0");
        add(txtIDProducto, "split 2");
        add(txtNombreProducto);
        add(new JLabel("MARCA"), "gapy 5 0");
        add(txtMarca);
        add(new JLabel("URL DE IMAGEN"), "gapy 5 0");
        add(txtImagenURL);
        add(new JLabel("CATEGORIA"), "gapy 5 0");
        add(comboCategoria);
        add(new JLabel("PRECIO"), "gapy 5 0");
        add(txtPrecio);
        add(new JLabel("STOCK"), "gapy 5 0");
        add(txtStock, "split 2");
        add(txtStockMin);
        add(new JLabel("APLICA DESCUENTO"), "gapy 5 0");
        add(cmbAplicaDescuento, "split 2");
        add(txtDescAplica);
        add(new JLabel("VARIANTE"), "gapy 5 0");
        add(txtVariante);


        add(new JLabel("DESCRIPCION"), "gapy 5 0");
        add(scroll, "height 150,grow,pushy");

        txtDescripcion.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                if (e.isControlDown() && e.getKeyChar() == 10) {
                    ModalBorderAction modalBorderAction = ModalBorderAction.getModalBorderAction(InputFormAdminProductos.this);
                    if (modalBorderAction != null) {
                        modalBorderAction.doAction(SimpleModalBorder.YES_OPTION);
                    }
                }
            }
        });
    }

    private void createTitle(String title) {
        JLabel lb = new JLabel(title);
        lb.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:+2");
        add(lb, "gapy 5 0");
        add(new JSeparator(), "height 2!,gapy 0 0");
    }

    private EmbeddedComboBox<ModelCategory> createEmbeddedComboBox(ModelCategory[] initData, ActionListener event) {
        EmbeddedComboBox<ModelCategory> embeddedComboBox = new EmbeddedComboBox<>(initData);
        JToolBar toolbar = new JToolBar();
        JButton button = new JButton(new FlatSVGIcon("coolbox/app/demo/icons/add.svg", 0.4f));
        button.addActionListener(event);
        toolbar.add(button);
        toolbar.addSeparator();
        embeddedComboBox.setEmbedded(toolbar);
        return embeddedComboBox;
    }

    private ModelCategory[] createCategoriaInitData() {
        return new ModelCategory[]{
                new ModelCategory("Gamer"),
                new ModelCategory("Audio"),
                new ModelCategory("Perifericos"),
                new ModelCategory("Monitores"),
                new ModelCategory("Almacenamiento"),
                new ModelCategory("Redes"),
                new ModelCategory("Accesorios")
        };
    }

    public void formOpen() {
        txtIDProducto.grabFocus();
    }

    public void newCategoriaCreated(ModelCategory categoria) {
        comboCategoria.addItem(categoria);
        comboCategoria.setSelectedItem(categoria);
    }

private void setOnlyNumericFilter(JTextField textField) {
    ((javax.swing.text.AbstractDocument) textField.getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, javax.swing.text.AttributeSet attr) throws javax.swing.text.BadLocationException {
            if (isValid(fb, offset, 0, string)) {
                super.insertString(fb, offset, string, attr);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, javax.swing.text.AttributeSet attrs) throws javax.swing.text.BadLocationException {
            if (isValid(fb, offset, length, text)) {
                super.replace(fb, offset, length, text, attrs);
            }
        }

        private boolean isValid(FilterBypass fb, int offset, int length, String text) throws javax.swing.text.BadLocationException {
            StringBuilder currentText = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
            currentText.replace(offset, offset + length, text);
            String newText = currentText.toString();
            // Permite numeros y un solo punto decimal (ej: 123, 123.45)
            return newText.matches("\\d*(\\.\\d{0,2})?");
        }
    });
}

    private JTextField txtIDProducto;
    private EmbeddedComboBox<ModelCategory> comboCategoria;
}

