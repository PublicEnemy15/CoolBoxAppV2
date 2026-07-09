package coolbox.app.demo.forms;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import net.miginfocom.swing.MigLayout;
import coolbox.app.demo.sample.csv.CSVDataReader;
import coolbox.app.demo.sample.csv.ResponseCSV;
import coolbox.app.demo.system.Form;
import coolbox.app.demo.utils.SystemForm;
import coolbox.app.demo.utils.table.ButtonTableCellRenderer;
import coolbox.app.demo.utils.table.TableHeaderAlignment;
import raven.swingpack.JPagination;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@SystemForm(name = "Ventas", description = "tabla de ventas", tags = {"list"})
public class FormAdminVentas extends Form {

    private static final Object[] COLUMNS = {
        "ID BOLETA", "FECHA", "VENDEDOR", "SUBTOTAL", "IMPUESTO", "TOTAL COBRADO", "GANANCIA NETA", "DETALLE"
    };
    private static final Set<Integer> CENTERED_COLS = new HashSet<>(Arrays.asList(0, 3, 4, 5, 6, 7));

    private CSVDataReader data;
    private final int limit = 50;
    private JPagination pagination;
    private JTable table;
    private JLabel lbTotalPage;

    public FormAdminVentas() {
        init();
    }

    private void init() {
        setLayout(new MigLayout("fillx,wrap", "[fill]", "[][fill,grow]"));
        add(createInfo("Administrar ventas", "Básicamente, es como tu registro o cuaderno de notas digital de todo lo que has vendido. Te muestra una lista clara de cada venta para que puedas revisar rápidamente que se vendio, cuándo, cuánto pagó en total y quien lo vendio.", 1));
        add(createSalesTable(), "gapx 7 7");
    }

    @Override
    public void formInit() {
        try {
            data = CSVDataReader.load(getClass().getResourceAsStream("/coolbox/app/demo/data/ventas.csv"));
            table.setModel(buildTableModel());
            applyColumnConfig();
            formRefresh();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public void formRefresh() {
        showData(pagination.getSelectedPage());
    }

    private DefaultTableModel buildTableModel() {
        return new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return super.getColumnClass(columnIndex);
            }
        };
    }

    private void showData(int page) {
        if (data == null) return;
        ResponseCSV res = data.getData(page, limit);
        lbTotalPage.setText(DecimalFormat.getInstance().format(res.getTotal()));
        pagination.getModel().setPageRange(res.getPage(), res.getPageSize());

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (String[] row : res.getData()) {
            model.addRow(new Object[]{
                row.length > 0 ? row[0] : "",
                row.length > 1 ? row[1] : "",
                row.length > 2 ? row[2] : "",
                row.length > 3 ? row[3] : "",
                row.length > 4 ? row[4] : "",
                row.length > 5 ? row[5] : "",
                row.length > 6 ? row[6] : "",
                "Ver detalle"
            });
        }
    }

    private Component createSalesTable() {
        JPanel panel = new JPanel(new MigLayout("fillx,wrap,insets 15 0 10 0", "[fill]", "[][][fill,grow][]"));

        table = new JTable(buildTableModel());
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        applyColumnConfig();
        applyTableStyles(scrollPane);

        JLabel title = new JLabel("Ventas");
        title.putClientProperty(FlatClientProperties.STYLE, "font:bold +2");

        panel.add(title, "gapx 20");
        panel.add(createHeaderAction());
        panel.add(scrollPane);
        panel.add(createPaginationFooter());
        panel.putClientProperty(FlatClientProperties.STYLE, "arc:10;background:$Table.background;");
        return panel;
    }

    private void applyColumnConfig() {
        if (table.getColumnCount() < 8) return;

        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setPreferredWidth(110);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);
        table.getColumnModel().getColumn(7).setMaxWidth(115);
        table.getColumnModel().getColumn(7).setMinWidth(115);

        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer textRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(CENTERED_COLS.contains(column) ? CENTER : LEADING);
                if (value instanceof String) setToolTipText((String) value);
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, textRenderer);
        table.setDefaultRenderer(String.class, textRenderer);

        ButtonTableCellRenderer[] btnDetalleRef = new ButtonTableCellRenderer[1];
        btnDetalleRef[0] = new ButtonTableCellRenderer("Ver detalle", e -> {
            int row = btnDetalleRef[0].getClickedRow();
            if (row >= 0) {
                String idBoleta = table.getValueAt(row, 0).toString();
                JOptionPane.showMessageDialog(FormAdminVentas.this, "Detalle de boleta: " + idBoleta, "Ver detalle", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        ButtonTableCellRenderer btnDetalle = btnDetalleRef[0];
        table.getColumnModel().getColumn(7).setCellRenderer(btnDetalle);
        table.getColumnModel().getColumn(7).setCellEditor(btnDetalle);

        table.getTableHeader().setDefaultRenderer(new TableHeaderAlignment(table) {
            @Override
            protected int getAlignment(int column) {
                return CENTERED_COLS.contains(column) ? SwingConstants.CENTER : SwingConstants.LEADING;
            }
        });
    }

    private void applyTableStyles(JScrollPane scrollPane) {
        table.getTableHeader().putClientProperty(FlatClientProperties.STYLE,
                "height:30;hoverBackground:null;pressedBackground:null;separatorColor:$TableHeader.background;");
        table.putClientProperty(FlatClientProperties.STYLE,
                "rowHeight:40;showHorizontalLines:true;intercellSpacing:0,1;" +
                "cellFocusColor:$TableHeader.hoverBackground;" +
                "selectionBackground:$TableHeader.hoverBackground;" +
                "selectionInactiveBackground:$TableHeader.hoverBackground;" +
                "selectionForeground:$Table.foreground;");
        scrollPane.getVerticalScrollBar().putClientProperty(FlatClientProperties.STYLE,
                "trackArc:$ScrollBar.thumbArc;trackInsets:3,3,3,3;thumbInsets:3,3,3,3;background:$Table.background;");
    }

    private Component createHeaderAction() {
        JPanel panel = new JPanel(new MigLayout("insets 5 20 5 20", "[fill,230]"));
        JTextField txtSearch = new JTextField();
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar...");
        txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON,
                new FlatSVGIcon("coolbox/app/demo/icons/search.svg", 0.4f));
        panel.add(txtSearch);
        panel.putClientProperty(FlatClientProperties.STYLE, "background:null;");
        return panel;
    }

    private Component createPaginationFooter() {
        pagination = new JPagination(11, 1, 1);
        pagination.addChangeListener(e -> showData(pagination.getSelectedPage()));
        pagination.putClientProperty(FlatClientProperties.STYLE, "background:null;");
        lbTotalPage = new JLabel("0");
        JPanel panel = new JPanel(new MigLayout("insets 5 15 5 15", "[][]push[]"));
        panel.add(new JLabel("Total:"));
        panel.add(lbTotalPage);
        panel.add(pagination);
        panel.putClientProperty(FlatClientProperties.STYLE, "background:null;");
        return panel;
    }

    private JPanel createInfo(String title, String description, int level) {
        JPanel panel = new JPanel(new MigLayout("fillx,wrap", "[fill]"));
        JLabel lbTitle = new JLabel(title);
        JTextPane text = new JTextPane();
        text.setText(description);
        text.setEditable(false);
        text.setBorder(BorderFactory.createEmptyBorder());
        lbTitle.putClientProperty(FlatClientProperties.STYLE, "font:bold +" + (4 - level));
        panel.add(lbTitle);
        panel.add(text, "width 500");
        return panel;
    }

}