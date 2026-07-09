package coolbox.app.demo.forms.other;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;

public class ComboField extends JPanel {

    private final JComboBox<String> comboBox;

    public ComboField(String title) {
        setOpaque(false);
        setLayout(new MigLayout("wrap,fillx,insets 0", "[fill]"));

        if (title != null && !title.isBlank()) {
            JLabel lbTitle = new JLabel(title);
            lbTitle.putClientProperty(FlatClientProperties.STYLE, "font:bold +1;");
            add(lbTitle, "gapy 0 4");
        }

        comboBox = new JComboBox<>();
        add(comboBox, "growx");
    }

    public void addItem(String item) {
        comboBox.addItem(item);
    }

    public String getSelectedItem() {
        return (String) comboBox.getSelectedItem();
    }

    public void setSelectedItem(String item) {
        comboBox.setSelectedItem(item);
    }

    public JComboBox<String> getComboBox() {
        return comboBox;
    }
}