package coolbox.app.demo.forms.other;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;
import val.extras.AvatarIcon;
import coolbox.app.demo.model.ModelProduct;
import java.awt.Component;

import javax.swing.*;
import java.util.function.Consumer;

public class Card extends JPanel {

    private final ModelProduct product;
    private final Consumer<ModelProduct> event;

    public Card(ModelProduct product, Consumer<ModelProduct> event) {
        this.product = product;
        this.event = event;
        init();
    }

    private void init() {
        putClientProperty(FlatClientProperties.STYLE, "" +
                "arc:30;" +
                "[light]background:darken($Panel.background,3%);" +
                "[dark]background:lighten($Panel.background,3%);");
        setLayout(new MigLayout("", "[][]push[]", "fill"));

        panelHeader = createHeader();
        panelBody = createBody();
        quantitySelector = new QuantitySelector(1);

        add(panelHeader);
        add(panelBody);
        add(quantitySelector, "aligny center");
    }
public void refreshIcon() {
    Icon icon = product.getIcon();
    ImageIcon imageIcon = (icon instanceof ImageIcon) ? (ImageIcon) icon : null;
    Component[] components = panelHeader.getComponents();
    if (components.length > 0 && components[0] instanceof JLabel) {
        ((JLabel) components[0]).setIcon(new AvatarIcon(imageIcon, 130, 130, 20));
    }
}

    private JPanel createHeader() {
        JPanel header = new JPanel(new MigLayout("fill,insets 0", "[fill]", "[top]"));
        header.putClientProperty(FlatClientProperties.STYLE, "" +
                "background:null");

        Icon icon = product.getIcon();
        ImageIcon imageIcon = (icon instanceof ImageIcon) ? (ImageIcon) icon : null;
        JLabel label = new JLabel(new AvatarIcon(imageIcon, 130, 130, 20));
        header.add(label);
        return header;
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new MigLayout("wrap", "[150]", "[][][][][]push[]"));
        body.putClientProperty(FlatClientProperties.STYLE, "" +
                "background:null");

        JLabel title = new JLabel(product.getNombre());
        title.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold +1;");

        JLabel lbId = new JLabel("ID: " + product.getId());
        lbId.putClientProperty(FlatClientProperties.STYLE, "" +
                "[light]foreground:tint($Label.foreground,30%);" +
                "[dark]foreground:shade($Label.foreground,30%)");

        JLabel lbMarca = new JLabel("Marca: " + product.getMarca());
        lbMarca.putClientProperty(FlatClientProperties.STYLE, "" +
                "[light]foreground:tint($Label.foreground,30%);" +
                "[dark]foreground:shade($Label.foreground,30%)");

        JLabel lbColor = new JLabel("Color: " + product.getColor());
        lbColor.putClientProperty(FlatClientProperties.STYLE, "" +
                "[light]foreground:tint($Label.foreground,30%);" +
                "[dark]foreground:shade($Label.foreground,30%)");

        JButton button = new JButton("Eliminar");
        button.addActionListener(e -> event.accept(product));
        button.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc:999;" +
                "margin:3,25,3,25;" +
                "borderWidth:1;" +
                "focusWidth:0;" +
                "innerFocusWidth:0;" +
                "background:null;");

        body.add(title);
        body.add(lbId);
        body.add(lbMarca);
        body.add(lbColor);
        body.add(button);
        return body;
    }

    private JPanel panelHeader;
    private JPanel panelBody;
    private QuantitySelector quantitySelector;
}