package coolbox.app.demo.forms;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import coolbox.app.demo.forms.other.MultiSelectComboField;
import java.util.Arrays;
import net.miginfocom.swing.MigLayout;
import val.modal.ModalDialog;
import val.modal.Toast;
import val.modal.component.SimpleModalBorder;
import val.modal.toast.option.ToastBorderStyle;
import val.modal.toast.option.ToastLocation;
import val.modal.toast.option.ToastOption;
import val.modal.toast.option.ToastStyle;
import coolbox.app.demo.model.ModelProfile;
import coolbox.app.demo.sample.csv.CSVDataReader;
import coolbox.app.demo.sample.csv.ResponseCSV;
import coolbox.app.demo.simple.InputFormAdminProductos;
import coolbox.app.demo.system.Form;
import coolbox.app.demo.utils.table.ProductoFilterRenderer;
import coolbox.app.demo.utils.SystemForm;
import coolbox.app.demo.utils.table.CheckBoxTableHeaderRenderer;
import coolbox.app.demo.utils.table.TableHeaderAlignment;
import coolbox.app.demo.utils.table.TableProfileCellRenderer;
import val.modal.option.Location;
import val.modal.option.Option;
import raven.swingpack.JPagination;
import raven.swingpack.JMultiSelectComboBox;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.IOException;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@SystemForm(name = "Tabla de productos", description = "componente para listar los productos", tags = {"list"})
public class FormAdminProductos extends Form {

    private final ExecutorService imageLoader = Executors.newFixedThreadPool(4);

    public FormAdminProductos() {
        init();
    }

    private void init() {
        setLayout(new MigLayout("fillx,wrap", "[fill]", "[][fill,grow]"));
        add(createInfo("Administrar Productos", "Es una lista ordenada donde puedes ver y organizar todo lo que vendes. Desde esta tabla puedes revisar qué artículos tienes disponibles, buscar uno en específico o hacer cambios rápidos en la información de tus productos.", 1));
        add(createProductTable(), "gapx 7 7");
    }

    @Override
    public void formInit() {
        try {
            data = CSVDataReader.load(getClass().getResourceAsStream("/coolbox/app/demo/data/productos.csv"));
            buildColumnIndex(data.getColumns());
            customTable.setModel(buildTableModel());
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
        return new DefaultTableModel(buildColumns(), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class;
                if (columnIndex == 2) return ModelProfile.class;
                return super.getColumnClass(columnIndex);
            }
        };
    }

    private Object[] buildColumns() {
        return new Object[]{
            "SELECT", "ID", "ITEM", "CATEGORÍA", "PRECIO", "STOCK TOTAL", "COLOR", "DESCUENTO", "ESTADO"
        };
    }

    private void buildColumnIndex(String[] header) {
        columnIndex = new java.util.HashMap<>();
        for (int i = 0; i < header.length; i++) {
            columnIndex.put(header[i].trim().toLowerCase(), i);
        }
    }

    private String getCol(String[] row, String name) {
        Integer idx = columnIndex.get(name.toLowerCase());
        if (idx == null || idx >= row.length) return "";
        return row[idx].trim();
    }

    private void showData(int page) {
        if (data == null) return;

        ResponseCSV res = data.getData(page, limit);
        lbTotalPage.setText(DecimalFormat.getInstance().format(res.getTotal()));
        pagination.getModel().setPageRange(res.getPage(), res.getPageSize());

        DefaultTableModel model = (DefaultTableModel) customTable.getModel();
        model.setRowCount(0);

        int rowNumber = (page - 1) * limit + 1;
        for (String[] row : res.getData()) {
                String nombre      = getCol(row, "item");
                String marca       = getCol(row, "marca");
                String categoria   = getCol(row, "categoria");
                String precio      = getCol(row, "precio");
                String stock       = getCol(row, "stock total");
                String color       = getCol(row, "color");
                String descripcion = getCol(row, "descripcion");
                String descuento   = getCol(row, "descuento");
                String fecha       = getCol(row, "ultima modificacion");
                String estado      = getCol(row, "estado");
                String imageUrl    = getCol(row, "imagen");

            ModelProfile profile = new ModelProfile(null, nombre, marca);
            int currentRow = model.getRowCount();

            model.addRow(new Object[]{
                false, rowNumber++, profile, categoria, precio, stock, color, descuento, estado
            });
            if (!imageUrl.isEmpty()) {
                final int targetRow = currentRow;
                final ModelProfile targetProfile = profile;
                imageLoader.submit(() -> {
                    Icon icon = loadImageFromUrl(imageUrl);
                    if (icon != null) {
                        SwingUtilities.invokeLater(() -> {
                            targetProfile.setIcon(icon);
                            model.fireTableCellUpdated(targetRow, 2);
                        });
                    }
                });
            }
        }
    }

    private Icon loadImageFromUrl(String imageUrl) {
        try {
            URL url = new URL(imageUrl);
            ImageIcon raw = new ImageIcon(url);
            if (raw.getIconWidth() <= 0) return null;
            Image scaled = raw.getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            System.err.println("No se pudo cargar imagen: " + imageUrl + " — " + e.getMessage());
            return null;
        }
    }

    private Component createProductTable() {
        JPanel panel = new JPanel(new MigLayout("fillx,wrap,insets 15 0 10 0", "[fill]", "[][][fill,grow][]"));

        customTable = new JTable(buildTableModel());

        JScrollPane scrollPane = new JScrollPane(customTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        applyColumnConfig();
        applyTableStyles(scrollPane);

        JLabel title = new JLabel("Productos");
        title.putClientProperty(FlatClientProperties.STYLE, "font:bold +2");

        panel.add(title, "gapx 20");
        panel.add(createHeaderAction());
        panel.add(scrollPane);
        panel.add(createPaginationFooter());
        panel.putClientProperty(FlatClientProperties.STYLE, "arc:10;background:$Table.background;");

        return panel;
    }

    private void applyColumnConfig() {
        if (customTable.getColumnCount() < 9) return;

        customTable.getColumnModel().getColumn(0).setMaxWidth(50);
        customTable.getColumnModel().getColumn(1).setMaxWidth(55);
        customTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        customTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        customTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        customTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        customTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        customTable.getColumnModel().getColumn(7).setPreferredWidth(130);
        customTable.getColumnModel().getColumn(8).setPreferredWidth(90);

        customTable.getTableHeader().setReorderingAllowed(false);
        customTable.setDefaultRenderer(ModelProfile.class, new TableProfileCellRenderer(customTable));

        java.util.Set<Integer> centeredCols = new java.util.HashSet<>(
                java.util.Arrays.asList(1, 3, 4, 5, 6, 7, 8));

        DefaultTableCellRenderer truncatingRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(centeredCols.contains(column) ? SwingConstants.CENTER : SwingConstants.LEADING);
                if (value instanceof String) setToolTipText((String) value);
                return this;
            }
        };
        customTable.setDefaultRenderer(Object.class, truncatingRenderer);
        customTable.setDefaultRenderer(String.class, truncatingRenderer);

        customTable.getColumnModel().getColumn(0).setHeaderRenderer(new CheckBoxTableHeaderRenderer(customTable, 0));
        customTable.getTableHeader().setDefaultRenderer(new TableHeaderAlignment(customTable) {
            @Override
            protected int getAlignment(int column) {
                return centeredCols.contains(column) ? SwingConstants.CENTER : SwingConstants.LEADING;
            }
        });
    }

    private void applyTableStyles(JScrollPane scrollPane) {
        customTable.getTableHeader().putClientProperty(FlatClientProperties.STYLE,
                "height:30;hoverBackground:null;pressedBackground:null;separatorColor:$TableHeader.background;");
        customTable.putClientProperty(FlatClientProperties.STYLE,
                "rowHeight:60;showHorizontalLines:true;intercellSpacing:0,1;" +
                "cellFocusColor:$TableHeader.hoverBackground;" +
                "selectionBackground:$TableHeader.hoverBackground;" +
                "selectionInactiveBackground:$TableHeader.hoverBackground;" +
                "selectionForeground:$Table.foreground;");
        scrollPane.getVerticalScrollBar().putClientProperty(FlatClientProperties.STYLE,
                "trackArc:$ScrollBar.thumbArc;trackInsets:3,3,3,3;thumbInsets:3,3,3,3;background:$Table.background;");
    }

private Component createHeaderAction() {
    JPanel panel = new JPanel(
            new MigLayout(
                    "insets 5 20 5 20",
                    "[fill,230]push[fill,230][][][]"
            )
    );

    JTextField txtSearch = new JTextField();
    txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar...");
    txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON,
            new FlatSVGIcon("coolbox/app/demo/icons/search.svg", 0.4f));

    filterCombo = new MultiSelectComboField<>(
            "Filtrar por:",
            Arrays.asList(ProductoFilterRenderer.Categoria.values())
    );
    
    @SuppressWarnings("unchecked")
    JMultiSelectComboBox<ProductoFilterRenderer.Categoria> raw =
            (JMultiSelectComboBox<ProductoFilterRenderer.Categoria>) (JMultiSelectComboBox<?>) filterCombo;
    ProductoFilterRenderer.apply(raw);
    
    JButton cmdCreate = new JButton("Agregar nuevo producto");
    JButton cmdEdit = new JButton("Editar");
    JButton cmdDelete = new JButton("Eliminar");
    JButton cmdLimpiarFiltro = new JButton("Limpiar filtro");

    cmdCreate.addActionListener(e -> showModal("Agregar nuevo producto"));
    cmdEdit.addActionListener(e -> showModal("Editar producto"));

    cmdLimpiarFiltro.addActionListener(e -> {
        txtSearch.setText("");
        filterCombo.resetToPlaceholder();
        showFiltroLimpiadoToast();
    });

    panel.add(txtSearch);
    panel.add(filterCombo);
    panel.add(cmdLimpiarFiltro);
    panel.add(cmdCreate);
    panel.add(cmdEdit);
    panel.add(cmdDelete);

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

    private void showFiltroLimpiadoToast() {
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

        Toast.show(this, Toast.Type.SUCCESS, "Filtro limpiado correctamente", option);
    }

    private void showModal(String title) {
        Option option = ModalDialog.createOption();
        option.getLayoutOption()
                .setSize(-1, 1f)
                .setLocation(Location.TRAILING, Location.TOP)
                .setAnimateDistance(0.7f, 0);
        ModalDialog.showModal(this, new SimpleModalBorder(
                new InputFormAdminProductos(), title, SimpleModalBorder.YES_NO_OPTION,
                (controller, action) -> { }), option);
    }

    private CSVDataReader data;
    private final int limit = 50;
    private JPagination pagination;
    private JTable customTable;
    private JLabel lbTotalPage;
    private java.util.Map<String, Integer> columnIndex;
    private MultiSelectComboField<ProductoFilterRenderer.Categoria> filterCombo;
}