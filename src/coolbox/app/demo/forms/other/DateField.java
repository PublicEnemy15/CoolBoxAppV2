package coolbox.app.demo.forms.other;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;
import raven.datetime.DatePicker;

import javax.swing.*;
import java.time.LocalDate;

public class DateField extends JPanel {

    private final JFormattedTextField dateEditor;
    private final DatePicker datePicker;

    public DateField(String title) {
        this(title, "dd/MM/yyyy");
    }

    public DateField(String title, String placeholder) {
        setOpaque(false);
        setLayout(new MigLayout("wrap,fillx,insets 0", "[fill]"));

        if (title != null && !title.isBlank()) {
            JLabel lbTitle = new JLabel(title);
            lbTitle.putClientProperty(FlatClientProperties.STYLE, "font:bold +1;");
            add(lbTitle, "gapy 0 4");
        }

        dateEditor = new JFormattedTextField();
        dateEditor.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        add(dateEditor, "growx");

        datePicker = new DatePicker();
        datePicker.setEditor(dateEditor);
    }

    public LocalDate getSelectedDate() {
        return datePicker.getSelectedDate();
    }

    public void setSelectedDate(LocalDate date) {
        datePicker.setSelectedDate(date);
    }

    public DatePicker getDatePicker() {
        return datePicker;
    }

    public JFormattedTextField getEditor() {
        return dateEditor;
    }
}