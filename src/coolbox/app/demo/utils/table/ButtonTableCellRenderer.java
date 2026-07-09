package coolbox.app.demo.utils.table;

import javax.swing.*;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.EventObject;

public class ButtonTableCellRenderer extends AbstractCellEditor implements TableCellRenderer, TableCellEditor {

    private final JButton renderButton;
    private final JButton editButton;
    private int clickedRow = -1;

    public ButtonTableCellRenderer(String label, ActionListener onClick) {
        renderButton = createButton(label);
        editButton = createButton(label);
        editButton.addActionListener(e -> {
            onClick.actionPerformed(e);
            fireEditingStopped();
        });
    }

    private JButton createButton(String label) {
        JButton btn = new JButton(label);
        btn.setMargin(new Insets(2, 8, 2, 8));
        btn.setFocusPainted(false);
        return btn;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        return wrapInPanel(renderButton, table, isSelected);
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
        clickedRow = row;
        return wrapInPanel(editButton, table, true);
    }

    private JPanel wrapInPanel(JButton btn, JTable table, boolean isSelected) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
        panel.add(btn);
        return panel;
    }

    @Override
    public Object getCellEditorValue() {
        return null;
    }

    @Override
    public boolean isCellEditable(EventObject e) {
        return true;
    }

    public int getClickedRow() {
        return clickedRow;
    }
}