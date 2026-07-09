package coolbox.app.demo;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;

import val.modal.Drawer;
import coolbox.app.demo.menu.MyDrawerBuilder;
import coolbox.app.demo.system.FormManager;
import coolbox.app.demo.utils.DemoPreferences;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class Demo extends JFrame {

    public static final String DEMO_VERSION = "2.6.2-SNAPSHOT";

    public Demo() {
        init();
    }

    private void init() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getRootPane().putClientProperty(FlatClientProperties.FULL_WINDOW_CONTENT, true);
        Drawer.installDrawer(this, MyDrawerBuilder.getInstance());
        FormManager.install(this);
        setSize(new Dimension(1666, 768));
        setLocationRelativeTo(null);
    }

    private static void installCustomFont() {
        try {

            File fontFile = new File(Demo.class.getResource("/coolbox/app/demo/font/ProtoMono.ttf").getPath());
            Font ibmPlexMono = Font.createFont(Font.TRUETYPE_FONT,fontFile);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(ibmPlexMono);
            UIManager.put("defaultFont",ibmPlexMono.deriveFont(Font.PLAIN, 13f));
            
         } catch (Exception e) { e.printStackTrace();}
    }
    
    public static void main(String[] args) {
        DemoPreferences.init();
        installCustomFont();
        FlatLaf.registerCustomDefaultsSource("coolbox.app.demo.themes");
        DemoPreferences.setupLaf();
        EventQueue.invokeLater(() -> new Demo().setVisible(true));
    }
}
