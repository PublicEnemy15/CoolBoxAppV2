package coolbox.app.demo.forms;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import net.miginfocom.swing.MigLayout;
import coolbox.app.demo.component.chart.themes.DefaultChartTheme;
import coolbox.app.demo.component.dashboard.CardBox;
import coolbox.app.demo.component.dashboard.SimpleCard;
import coolbox.app.demo.forms.other.ComboField;
import coolbox.app.demo.forms.other.DateField;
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
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@SystemForm(name = "Ventas", description = "tabla de ventas", tags = {"list"})
public class FormReportes extends Form {

    private static final Object[] COLUMNS = {
        "ID REPORTE", "FECHA", "STAFF", "ID PRODUCTO", "NOMBRE DEL PRODUCTO", "CANTIDAD DE ITEMS", "ID BOLETA", "DETALLE"
    };
    private static final Set<Integer> CENTERED_COLS = new HashSet<>(Arrays.asList(0, 3, 4, 5, 6, 7));

    private CSVDataReader data;
    private final int limit = 50;
    private JPagination pagination;
    private JTable table;
    private JLabel lbTotalPage;
    private CardBox cardBox;

    public FormReportes() {
        init();
    }

    private void init() {
        setLayout(new MigLayout("fillx,wrap", "[fill]", "[][][][fill,grow]"));
        add(createInfo("Centro de Reportes", "Básicamente, es como tu registro del negocio.", 1));
        add(createCard(), "gapx 7 7");
        add(createFilterCard(), "gapx 7 7");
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
        loadCardData();
    }

    private void loadCardData() {
        cardBox.setValueAt(0, "1,205", "+305 new registered", "+25%", true);
        cardBox.setValueAt(1, "$52,420.55", "less then previous month", "-5%", false);
        cardBox.setValueAt(2, "$3,180.00", "more then previous month", "+12%", true);
    }

    private Component createCard() {
        JPanel panel = new JPanel(new MigLayout("fillx", "[fill]"));
        cardBox = new CardBox();
        cardBox.addCardItem(createIcon("coolbox/app/demo/icons/dashboard/customer.svg", DefaultChartTheme.getColor(0)), "Cantidad de reportes");
        cardBox.addCardItem(createIcon("coolbox/app/demo/icons/dashboard/income.svg", DefaultChartTheme.getColor(1)), "Cantidad de items reportados");
        cardBox.addCardItem(createIcon("coolbox/app/demo/icons/dashboard/expense.svg", DefaultChartTheme.getColor(2)), "Valor del inventario reportado");
        panel.add(cardBox);
        return panel;
    }

private Component createFilterCard() {
    SimpleCard card = new SimpleCard("insets 15 20 15 20,fillx", "[fill][fill][fill][fill][fill]");

    DateField dateDesde = new DateField("Fecha desde");
    dateDesde.getDatePicker().addDateSelectionListener(evt -> {
        LocalDate fecha = dateDesde.getSelectedDate();
        // filtro fecha inicial
    });

    DateField dateHasta = new DateField("Fecha hasta");
    dateHasta.getDatePicker().addDateSelectionListener(evt -> {
        LocalDate fecha = dateHasta.getSelectedDate();
        // filtro fecha final
    });

    ComboField cmbStaff = new ComboField("Staff");
    cmbStaff.addItem("Todos");
    cmbStaff.addItem("Juan Pérez");
    cmbStaff.addItem("María López");
    cmbStaff.getComboBox().addActionListener(e -> {
        String staff = cmbStaff.getSelectedItem();
        // filtro por staff seleccionado
    });

    JButton btnBuscar = new JButton("Buscar");
    btnBuscar.putClientProperty(FlatClientProperties.STYLE_CLASS, "accent");
    btnBuscar.addActionListener(e -> {
        // ejecutar búsqueda con los filtros actuales
    });

    JButton btnExportar = new JButton("Exportar");
    btnExportar.addActionListener(e -> {
        // exportar datos filtrados
    });

    card.addContent(dateDesde, "width 250");
    card.addContent(dateHasta, "width 250");
    card.addContent(cmbStaff, "width 250");
    card.addContent(btnBuscar, "width 120,aligny bottom");
    card.addContent(btnExportar, "width 120,aligny bottom");
    return card;
}

    private Icon createIcon(String icon, Color color) {
        return new FlatSVGIcon(icon, 0.4f).setColorFilter(new FlatSVGIcon.ColorFilter(color1 -> color));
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
                JOptionPane.showMessageDialog(FormReportes.this, "Detalle de boleta: " + idBoleta, "Ver detalle", JOptionPane.INFORMATION_MESSAGE);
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