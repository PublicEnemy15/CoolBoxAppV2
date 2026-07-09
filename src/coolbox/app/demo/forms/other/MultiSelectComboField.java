package coolbox.app.demo.forms.other;

import raven.swingpack.JMultiSelectComboBox;
import raven.swingpack.multiselect.MultiSelectItemEditable;
import raven.swingpack.multiselect.event.MultiSelectEvent;
import raven.swingpack.multiselect.event.MultiSelectListener;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MultiSelectComboField<T> extends JMultiSelectComboBox<Object> {

    private final Object placeholderItem;

    public MultiSelectComboField(String placeholder, List<T> items) {
        placeholderItem = placeholder;

        addItem(placeholderItem, true);
        for (T item : items) {
            addItem(item, false);
        }

        setRow(1);

        setItemEditable(new MultiSelectItemEditable() {
            @Override
            public boolean isItemAddable(Object item) {
                return true;
            }
            @Override
            public boolean isItemRemovable(Object item) {
                return item != placeholderItem;
            }
        });

        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == placeholderItem) {
                    setForeground(UIManager.getColor("Label.disabledForeground"));
                }
                return c;
            }
        });

        addEventListener(new MultiSelectListener() {
            @Override
            public void itemAdded(MultiSelectEvent event) {
                if (isSelectedItem(placeholderItem) && getSelectedItemCount() > 1) {
                    removeItem(placeholderItem);
                }
            }
            @Override public void itemRemoved(MultiSelectEvent event) { }
            @Override public void itemSelected(MultiSelectEvent event) { }
            @Override public void overflowSelected(MultiSelectEvent event) { }
        });
    }

    public void resetToPlaceholder() {
        clearSelectedItemsForce();
        if (!isItemInModel(placeholderItem)) {
            addItem(placeholderItem, true);
        } else {
            addSelectedItem(placeholderItem);
        }
    }

    private boolean isItemInModel(Object item) {
        ComboBoxModel<Object> model = getModel();
        for (int i = 0; i < model.getSize(); i++) {
            if (model.getElementAt(i) == item) return true;
        }
        return false;
    }
}