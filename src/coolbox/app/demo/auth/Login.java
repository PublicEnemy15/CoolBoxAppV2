package coolbox.app.demo.auth;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;
import coolbox.app.demo.component.LabelButton;
import coolbox.app.demo.menu.MyDrawerBuilder;
import coolbox.app.demo.model.ModelUser;
import coolbox.app.demo.system.Form;
import coolbox.app.demo.system.FormManager;

import javax.swing.*;

public class Login extends Form {

    public Login() {
        init();
    }

    private void init() {
        setLayout(new MigLayout("al center center"));
        createLogin();
    }

    private void createLogin() {
        JPanel panelLogin = new JPanel(new MigLayout());

        JPanel loginContent = new JPanel(new MigLayout("fillx,wrap,insets 35 35 25 35", "[fill,300]"));

        JLabel lbTitle = new JLabel("Bienvenido de nuevo!");
        JLabel lbDescription = new JLabel("Ingresa tus credenciales para acceder al sistema");
        lbTitle.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold +12;");

        loginContent.add(lbTitle);
        loginContent.add(lbDescription);

        JTextField txtUsername = new JTextField();
        JPasswordField txtPassword = new JPasswordField();
        JCheckBox chRememberMe = new JCheckBox("Recordarme");
        JButton cmdLogin = new JButton("Ingresar") {
            @Override
            public boolean isDefaultButton() {
                return true;
            }
        };

        // style
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ingresa tu usuario");
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ingresa tu contraseña");

        panelLogin.putClientProperty(FlatClientProperties.STYLE, "" +
                "[light]border:5,5,5,5,shade($Panel.background,10%),,20;" +
                "[dark]border:5,5,5,5,tint($Panel.background,5%),,20;" +
                "[light]background:shade($Panel.background,3%);" +
                "[dark]background:tint($Panel.background,2%);");

        loginContent.putClientProperty(FlatClientProperties.STYLE, "" +
                "background:null;");

        txtUsername.putClientProperty(FlatClientProperties.STYLE, "" +
                "margin:4,10,4,10;" +
                "arc:12;");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "" +
                "margin:4,10,4,10;" +
                "arc:12;" +
                "showRevealButton:true;");

        cmdLogin.putClientProperty(FlatClientProperties.STYLE, "" +
                "margin:4,10,4,10;" +
                "arc:12;");

        loginContent.add(new JLabel("Usuario"), "gapy 25");
        loginContent.add(txtUsername);

        loginContent.add(new JLabel("Contraseña"), "gapy 10");
        loginContent.add(txtPassword);
        loginContent.add(chRememberMe, "grow 0");
        loginContent.add(cmdLogin, "gapy 20");
        loginContent.add(createInfo());

        panelLogin.add(loginContent);
        add(panelLogin);

        // event
        cmdLogin.addActionListener(e -> {
            String userName = txtUsername.getText();
            String password = String.valueOf(txtPassword.getPassword());
            ModelUser user = getUser(userName, password);
            MyDrawerBuilder.getInstance().setUser(user);
            FormManager.login();
        });
    }

    private JPanel createInfo() {
        JPanel panelInfo = new JPanel(new MigLayout("wrap,al center", "[center]"));
        panelInfo.putClientProperty(FlatClientProperties.STYLE, "" +
                "background:null;");

        panelInfo.add(new JLabel("No recuerdas los datos de tu cuenta?"));
        panelInfo.add(new JLabel("Contacta con nosotros en"), "split 2");
        LabelButton lbLink = new LabelButton("CoolBox@info.com");

        panelInfo.add(lbLink);

        // event
        lbLink.addOnClick(() -> {

        });
        return panelInfo;
    }

    private ModelUser getUser(String user, String password) {

        // solo para testing
        // input any user and password is admin by default
        // user='staff' password='123' if we want to test validation menu for role staff

        if (user.equals("staff") && password.equals("123")) {
            return new ModelUser("Yefferson Adrian", "Yeffersin@gmail.com", ModelUser.Role.STAFF);
        }
        return new ModelUser("Gian Franco", "Oryxsiesquen@gmail.com", ModelUser.Role.ADMIN);
    }
}
