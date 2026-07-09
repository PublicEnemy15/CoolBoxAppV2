
package coolbox.app.demo.component.dashboard;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class SimpleCard extends JPanel {

    public SimpleCard() {
        this("insets 15 20 15 20,fillx", "[fill]");
    }

    public SimpleCard(String layoutConstraints, String colConstraints) {
        setLayout(new MigLayout(layoutConstraints, colConstraints));
        putClientProperty(FlatClientProperties.STYLE_CLASS, "dashboardBackground");
    }

    public SimpleCard addContent(Component component, String constraints) {
        add(component, constraints);
        return this;
    }

    public SimpleCard addContent(Component component) {
        add(component);
        return this;
    }
}