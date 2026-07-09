package coolbox.app.demo.utils.table;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.util.ColorFunctions;
import raven.swingpack.JMultiSelectComboBox;
import raven.swingpack.multiselect.DefaultMultiSelectItemRenderer;
import raven.swingpack.multiselect.MultiSelectCellRenderer;

import javax.swing.*;
import java.awt.*;

public class ProductoFilterRenderer extends DefaultMultiSelectItemRenderer {

    public enum Categoria {
        GAMER        ("Gamer",          "#1565C0", "#42A5F5"),
        AUDIO        ("Audio",          "#6A1B9A", "#CE93D8"),
        PERIFERICOS  ("Periféricos",    "#2E7D32", "#81C784"),
        MONITORES    ("Monitores",      "#E65100", "#FFB74D"),
        ALMACENAMIENTO("Almacenamiento","#4E342E", "#A1887F"),
        REDES        ("Redes",          "#00838F", "#80DEEA"),
        ACCESORIOS   ("Accesorios",     "#AD1457", "#F48FB1");

        private final String label;
        private final Color lightColor;
        private final Color darkColor;

        Categoria(String label, String light, String dark) {
            this.label      = label;
            this.lightColor = Color.decode(light);
            this.darkColor  = Color.decode(dark);
        }

        public Color color() {
            return FlatLaf.isLafDark() ? darkColor : lightColor;
        }

        @Override
        public String toString() { return label; }
    }

    public static void apply(JMultiSelectComboBox<Categoria> combo) {
        combo.setItemRenderer(new ProductoFilterRenderer());
        combo.setRenderer(new CategoriaCellRenderer());
    }

    private ProductoFilterRenderer() {}

    @Override
    public Component getMultiSelectItemRendererComponent(JMultiSelectComboBox<?> combo,
            Object value, boolean isPressed, boolean hasFocus, boolean removableFocus, int index) {
        super.getMultiSelectItemRendererComponent(combo, value, isPressed, hasFocus, removableFocus, index);
        if (value instanceof Categoria) setForeground(((Categoria) value).color());
        return this;
    }

    @Override
    protected Color getBackground(Object item) {
        if (item instanceof Categoria) {
            Color c = ((Categoria) item).color();
            if (option.isPressed && !option.removableFocus) return ColorFunctions.fade(c, 0.36f);
            if (option.hasFocus)                            return ColorFunctions.fade(c, 0.28f);
            return ColorFunctions.fade(c, 0.2f);
        }
        return super.getBackground(item);
    }

    @Override
    protected Color getRemovableIconColor(boolean pressed, boolean focus) {
        if (option.item instanceof Categoria) {
            Color c = ((Categoria) option.item).color();
            return pressed ? c : ColorFunctions.fade(c, 0.8f);
        }
        return super.getRemovableIconColor(pressed, focus);
    }

    private static class CategoriaCellRenderer extends MultiSelectCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Categoria) setForeground(((Categoria) value).color());
            return this;
        }
    }
}