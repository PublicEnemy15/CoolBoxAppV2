package coolbox.app.demo.forms;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import coolbox.app.demo.component.dashboard.SimpleCard;
import net.miginfocom.swing.MigLayout;
import coolbox.app.demo.forms.other.Card;
import coolbox.app.demo.layout.ResponsiveLayout;
import coolbox.app.demo.model.ModelProduct;
import coolbox.app.demo.sample.csv.CSVDataReader;
import coolbox.app.demo.simple.InputReportarProducto;
import coolbox.app.demo.system.Form;
import coolbox.app.demo.utils.SystemForm;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import val.modal.ModalDialog;
import val.modal.Toast;
import val.modal.component.SimpleModalBorder;
import val.modal.option.Location;
import val.modal.option.Option;
import val.modal.toast.option.ToastBorderStyle;
import val.modal.toast.option.ToastLocation;
import val.modal.toast.option.ToastOption;
import val.modal.toast.option.ToastStyle;

@SystemForm(name = "Punto de Venta", description = "Registro de ventas", tags = {"card"})
public class FormPOS extends Form {

    private final ExecutorService imageLoader = Executors.newFixedThreadPool(4);

    public FormPOS() {
        init();
    }

    private void init() {
        setLayout(new MigLayout("wrap,fill", "[fill]", "[grow 0][fill]"));
        add(createInfo());
        add(createExample(), "width 65%,split 2");
        add(createSummary(), "grow,push");
    }

    @Override
    public void formInit() {
        panelCard.removeAll();
        try {
            CSVDataReader data = CSVDataReader.load(getClass().getResourceAsStream("/coolbox/app/demo/data/productos.csv"));
            Map<String, Integer> columnIndex = buildColumnIndex(data.getColumns());

            // getData(1, Integer.MAX_VALUE) trae todas las filas de una sola página
            for (String[] row : data.getData(1, Integer.MAX_VALUE).getData()) {
                ModelProduct product = new ModelProduct(
                        getCol(row, columnIndex, "id"),
                        getCol(row, columnIndex, "item"),
                        getCol(row, columnIndex, "marca"),
                        getCol(row, columnIndex, "color"),
                        getCol(row, columnIndex, "descripcion")
                );

                Card card = new Card(product, createEventCard());
                panelCard.add(card);

                String imageUrl = getCol(row, columnIndex, "imagen");
                if (!imageUrl.isEmpty()) {
                    loadCardImageAsync(product, card, imageUrl);
                }
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        panelCard.repaint();
        panelCard.revalidate();
    }

    private Map<String, Integer> buildColumnIndex(String[] header) {
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < header.length; i++) {
            map.put(header[i].trim().toLowerCase(), i);
        }
        return map;
    }

    private String getCol(String[] row, Map<String, Integer> columnIndex, String name) {
        Integer idx = columnIndex.get(name.toLowerCase());
        if (idx == null || idx >= row.length) return "";
        return row[idx].trim();
    }

    private void loadCardImageAsync(ModelProduct product, Card card, String imageUrl) {
        imageLoader.submit(() -> {
            try {
                URL url = new URL(imageUrl);
                ImageIcon raw = new ImageIcon(url);
                if (raw.getIconWidth() <= 0) return;
                Image scaled = raw.getImage().getScaledInstance(130, 130, Image.SCALE_SMOOTH);
                Icon icon = new ImageIcon(scaled);
                SwingUtilities.invokeLater(() -> {
                    product.setIcon(icon);
                    card.refreshIcon();
                });
            } catch (Exception e) {
                System.err.println("No se pudo cargar imagen: " + imageUrl + " — " + e.getMessage());
            }
        });
    }

    private Consumer<ModelProduct> createEventCard() {
        return e -> {
            JOptionPane.showMessageDialog(this, e.getNombre());
        };
    }

    private JPanel createInfo() {
        JPanel panel = new JPanel(new MigLayout("fillx,wrap", "[fill]"));
        JLabel title = new JLabel("Punto de Venta");
        JTextPane text = new JTextPane();
        text.setText("Se listan los productos para vender");
        text.setEditable(false);
        text.setBorder(BorderFactory.createEmptyBorder());
        title.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold +3");
        panel.add(title);
        panel.add(text, "width 500");
        return panel;
    }

private Component createExample() {
    JPanel wrapper = new JPanel(new MigLayout("wrap,fillx,insets 0", "[fill]", "[grow 0][fill]"));

    wrapper.add(createFilterCard(), "growx");

    responsiveLayout = new ResponsiveLayout(ResponsiveLayout.JustifyContent.FIT_CONTENT, new Dimension(-1, -1), 10, 10);
    responsiveLayout.setColumn(1);
    panelCard = new JPanel(responsiveLayout);
    panelCard.putClientProperty(FlatClientProperties.STYLE, "" +
            "border:10,10,10,10;");

    JScrollPane scrollPane = new JScrollPane(panelCard);
    scrollPane.getHorizontalScrollBar().setUnitIncrement(10);
    scrollPane.getVerticalScrollBar().setUnitIncrement(10);
    scrollPane.getHorizontalScrollBar().putClientProperty(FlatClientProperties.STYLE, "" +
            "trackArc:$ScrollBar.thumbArc;" +
            "thumbInsets:0,0,0,0;" +
            "width:5;");
    scrollPane.getVerticalScrollBar().putClientProperty(FlatClientProperties.STYLE, "" +
            "trackArc:$ScrollBar.thumbArc;" +
            "thumbInsets:0,0,0,0;" +
            "width:5;");
    scrollPane.setBorder(new TitledBorder("Carrito de compra"));

    wrapper.add(scrollPane, "grow,push");
    return wrapper;
}

private Component createFilterCard() {
    SimpleCard card = new SimpleCard("insets 15 20 15 20,fillx", "[fill][fill][fill][fill][fill]");

    JTextField txtSearch = new JTextField();
    txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar...");
    txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON,
            new FlatSVGIcon("coolbox/app/demo/icons/search.svg", 0.4f));

    JButton btnBuscar = new JButton("Limpiar carrito");
    btnBuscar.addActionListener(e -> {
        // ejecutar búsqueda
        showCarritoLimpiadoToast();
    });

    JButton btnReportar = new JButton("Reportar un producto");
    btnReportar.addActionListener(e -> showModal());

    card.addContent(txtSearch, "width 200,aligny bottom");
    card.addContent(btnBuscar, "width 100,aligny bottom");
    card.addContent(btnReportar, "width 100,aligny bottom");
    return card;
}

private Component createSummary() {
    JPanel panel = new JPanel(new MigLayout("wrap,fillx,insets 15", "[fill]", "[fill,grow][grow 0]"));
    panel.setBorder(new TitledBorder("Resumen de compra"));

    panelResumenContent = new JPanel(new MigLayout("wrap,fillx,insets 10"));
    panelResumenContent.putClientProperty(FlatClientProperties.STYLE, "" +
            "background:$Table.background;" +
            "arc:8;");

    lbCarritoVacio = new JLabel("No hay productos en el carrito", SwingConstants.CENTER);
    lbCarritoVacio.putClientProperty(FlatClientProperties.STYLE, "foreground:$Label.disabledForeground;");
    panelResumenContent.add(lbCarritoVacio, "growx,gapy 20 20");

    JScrollPane scrollContent = new JScrollPane(panelResumenContent);
    scrollContent.setBorder(BorderFactory.createEmptyBorder());
    scrollContent.getVerticalScrollBar().setUnitIncrement(10);
    scrollContent.getVerticalScrollBar().putClientProperty(FlatClientProperties.STYLE, "" +
            "trackArc:$ScrollBar.thumbArc;" +
            "thumbInsets:0,0,0,0;" +
            "width:5;");
    panel.add(scrollContent, "grow,push");

    SimpleCard cardTotales = createTotalesCard();
    panel.add(cardTotales, "growx");

    return panel;
}

private SimpleCard createTotalesCard() {
    SimpleCard card = new SimpleCard("wrap,fillx,insets 15 20 15 20", "[]push[]");

    // Productos Total
    JLabel lbProductosTotalTitle = new JLabel("Productos Total:");
    JLabel lbProductosTotalValue = new JLabel("S/ 0.00");
    card.addContent(lbProductosTotalTitle);
    card.addContent(lbProductosTotalValue, "wrap");

    // Descuentos
    JLabel lbDescuentosTitle = new JLabel("Descuentos:");
    JLabel lbDescuentosValue = new JLabel("S/ 0.00");
    card.addContent(lbDescuentosTitle);
    card.addContent(lbDescuentosValue, "wrap");

    // Separador
    card.addContent(new JSeparator(), "growx,span 2,gapy 8 8");

    // Total (label grande)
    JLabel lbTotalTitle = new JLabel("Total:");
    JLabel lbTotalValue = new JLabel("S/ 0.00");
    lbTotalTitle.putClientProperty(FlatClientProperties.STYLE, "font:bold +4;");
    lbTotalValue.putClientProperty(FlatClientProperties.STYLE, "font:bold +4;");
    card.addContent(lbTotalTitle);
    card.addContent(lbTotalValue, "wrap");

    // Separador
    card.addContent(new JSeparator(), "growx,span 2,gapy 8 8");

    // Botones
    JButton btnOpcionPago = new JButton("Opción de pago");
    btnOpcionPago.putClientProperty(FlatClientProperties.STYLE, "font:+2;");
    btnOpcionPago.addActionListener(e -> {
        // abrir selección de método de pago
    });
    card.addContent(btnOpcionPago, "growx,span 2,height 45");

    JButton btnHacerVenta = new JButton("Hacer una venta");
    btnHacerVenta.putClientProperty(FlatClientProperties.STYLE_CLASS, "accent");
    btnHacerVenta.putClientProperty(FlatClientProperties.STYLE, "font:+2;");
    btnHacerVenta.addActionListener(e -> {
        // confirmar venta
    });
    card.addContent(btnHacerVenta, "growx,span 2,height 45,gapy 6 0");

    return card;
}

private void showCarritoLimpiadoToast() {
    ToastOption option = Toast.createOption();

    option.setAnimationEnabled(true)
            .setPauseDelayOnHover(true)
            .setAutoClose(true)
            .setCloseOnClick(false)
            .setHeavyWeight(true);

    option.getLayoutOption()
            .setLocation(ToastLocation.from(Location.CENTER, Location.TOP));

    option.getStyle()
            .setBackgroundType(ToastStyle.BackgroundType.DEFAULT)
            .setShowIcon(true)
            .setShowLabel(true)
            .setIconSeparateLine(true)
            .setShowCloseButton(true)
            .getBorderStyle()
            .setBorderType(ToastBorderStyle.BorderType.NONE);

    Toast.show(this, Toast.Type.SUCCESS, "Carrito limpiado correctamente", option);
}

private void showModal() {
    Option option = ModalDialog.createOption();
    option.getLayoutOption()
            .setSize(-1, 1f)
            .setLocation(Location.TRAILING, Location.TOP)
            .setAnimateDistance(0.7f, 0);
    ModalDialog.showModal(this, new SimpleModalBorder(
            new InputReportarProducto(), "Reportar un producto", SimpleModalBorder.YES_NO_OPTION,
            (controller, action) -> { }), option);
}

    private JPanel panelCard;
    private ResponsiveLayout responsiveLayout;
    private JPanel panelResumenContent;
    private JLabel lbCarritoVacio;
}