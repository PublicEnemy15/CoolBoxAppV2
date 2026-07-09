package coolbox.app.demo.forms.other;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.util.function.IntConsumer;

public class QuantitySelector extends JPanel {

    private static final int MIN_QUANTITY = 1;
    private static final int BUTTON_SIZE = 32;

    private final JButton btnMinus;
    private final JButton btnPlus;
    private final JLabel lbQuantity;

    private int quantity;
    private IntConsumer onChange;

    public QuantitySelector(int initialQuantity) {
        this.quantity = Math.max(MIN_QUANTITY, initialQuantity);

        putClientProperty(FlatClientProperties.STYLE, "background:null;");
        setLayout(new MigLayout("insets 0, gap 8, aligny center",
                "[" + BUTTON_SIZE + "!]" + "[24!,center]" + "[" + BUTTON_SIZE + "!]",
                "[center]"));

        btnMinus = createIconButton("coolbox/app/demo/card/icons/minusbox.svg");
        btnPlus = createIconButton("coolbox/app/demo/card/icons/plusbox.svg");
        lbQuantity = new JLabel(String.valueOf(quantity), SwingConstants.CENTER);
        lbQuantity.putClientProperty(FlatClientProperties.STYLE, "font:bold;");

        btnMinus.addActionListener(e -> decrease());
        btnPlus.addActionListener(e -> increase());

        add(btnMinus, "width " + BUTTON_SIZE + "!, height " + BUTTON_SIZE + "!");
        add(lbQuantity, "growx");
        add(btnPlus, "width " + BUTTON_SIZE + "!, height " + BUTTON_SIZE + "!");

        updateState();
    }

    private JButton createIconButton(String resourcePath) {
        JButton button = new JButton(new FlatSVGIcon(resourcePath, 12, 12));
        button.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc:8;" +
                "margin:0,0,0,0;" +
                "borderWidth:1;" +
                "focusWidth:0;" +
                "innerFocusWidth:0;" +
                "background:null;" +
                "[light]borderColor:darken($Button.background,15%);" +
                "[dark]borderColor:lighten($Button.background,15%);");
        button.setFocusable(false);
        return button;
    }

    private void increase() {
        quantity++;
        refresh();
    }

    private void decrease() {
        if (quantity > MIN_QUANTITY) {
            quantity--;
            refresh();
        }
    }

    private void refresh() {
        lbQuantity.setText(String.valueOf(quantity));
        updateState();
        if (onChange != null) onChange.accept(quantity);
    }

    private void updateState() {
        btnMinus.setEnabled(quantity > MIN_QUANTITY);
    }

    public int getQuantity() {
        return quantity;
    }

    public void setOnChange(IntConsumer onChange) {
        this.onChange = onChange;
    }
}