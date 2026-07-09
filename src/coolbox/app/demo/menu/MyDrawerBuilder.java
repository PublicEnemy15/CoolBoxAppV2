package coolbox.app.demo.menu;


import coolbox.app.demo.forms.FormDashboard;
import coolbox.app.demo.forms.FormSetting;
import coolbox.app.demo.forms.FormAdminProductos;
import coolbox.app.demo.forms.FormAdminVentas;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import val.extras.AvatarIcon;
import coolbox.app.demo.Demo;
import coolbox.app.demo.forms.FormInput;
import coolbox.app.demo.forms.FormReportes;
import coolbox.app.demo.forms.FormResponsiveLayout1;
import coolbox.app.demo.model.ModelUser;
import coolbox.app.demo.system.AllForms;
import coolbox.app.demo.system.Form;
import coolbox.app.demo.system.FormManager;
import val.modal.drawer.DrawerPanel;
import val.modal.drawer.item.Item;
import val.modal.drawer.item.MenuItem;
import val.modal.drawer.menu.MenuOption;
import val.modal.drawer.menu.MenuStyle;
import val.modal.drawer.renderer.DrawerStraightDotLineStyle;
import val.modal.drawer.simple.SimpleDrawerBuilder;
import val.modal.drawer.simple.footer.LightDarkButtonFooter;
import val.modal.drawer.simple.footer.SimpleFooterData;
import val.modal.drawer.simple.header.SimpleHeader;
import val.modal.drawer.simple.header.SimpleHeaderData;
import val.modal.option.Option;
import val.modal.utils.FlatLafStyleUtils;

import javax.swing.*;
import java.util.Arrays;

public class MyDrawerBuilder extends SimpleDrawerBuilder {

    private static MyDrawerBuilder instance;
    private ModelUser user;

    public static MyDrawerBuilder getInstance() {
        if (instance == null) {
            instance = new MyDrawerBuilder();
        }
        return instance;
    }

    public ModelUser getUser() {
        return user;
    }

    public void setUser(ModelUser user) {
        boolean updateMenuItem = this.user == null || this.user.getRole() != user.getRole();

        this.user = user;

        // set user to menu validation
        MyMenuValidation.setUser(user);

        // setup drawer header
        SimpleHeader header = (SimpleHeader) getHeader();
        SimpleHeaderData data = header.getSimpleHeaderData();
        AvatarIcon icon = (AvatarIcon) data.getIcon();
        String iconName = user.getRole() == ModelUser.Role.ADMIN ? "coolboxmarkadmin.svg" : "coolboxmark.svg";

        icon.setIcon(new FlatSVGIcon("coolbox/app/demo/drawer/image/" + iconName, 100, 100));
        data.setTitle(user.getUserName());
        data.setDescription(user.getMail());
        header.setSimpleHeaderData(data);

        if (updateMenuItem) {
            rebuildMenu();
        }
    }

    private MyDrawerBuilder() {
        super(createSimpleMenuOption());
        LightDarkButtonFooter lightDarkButtonFooter = (LightDarkButtonFooter) getFooter();
        lightDarkButtonFooter.addModeChangeListener(isDarkMode -> {
            // event for light dark mode changed
        });
    }

    @Override
    public SimpleHeaderData getSimpleHeaderData() {
        AvatarIcon icon = new AvatarIcon(new FlatSVGIcon("coolbox/app/demo/drawer/image/coolboxmarkadmin.svg", 100, 100), 50, 50, 3.5f);
        icon.setType(AvatarIcon.Type.ROUND);
        icon.setBorder(0, 6);

        changeAvatarIconBorderColor(icon);

        UIManager.addPropertyChangeListener(evt -> {
            if (evt.getPropertyName().equals("lookAndFeel")) {
                changeAvatarIconBorderColor(icon);
            }
        });

        return new SimpleHeaderData()
                .setIcon(icon)
                .setTitle("Admin")
                .setDescription("admin@gmail.com");
    }

    private void changeAvatarIconBorderColor(AvatarIcon icon) {
        icon.setBorderColor(new AvatarIcon.BorderColor(UIManager.getColor("Component.accentColor"), 0.7f));
    }

    @Override
    public SimpleFooterData getSimpleFooterData() {
        return new SimpleFooterData()
                .setTitle("Swing Modal Dialog")
                .setDescription("Version " + Demo.DEMO_VERSION);
    }

    @Override
    public Option createOption() {
        Option option = super.createOption();
        option.setOpacity(0.3f);
        return option;
    }

    public static MenuOption createSimpleMenuOption() {
        // create simple menu option
        MenuOption simpleMenuOption = new MenuOption();

        MenuItem[] items = new MenuItem[]{
                new Item.Label("MAIN"),
                new Item("Dashboard", "dashboard.svg", FormDashboard.class),
                new Item.Label("MENU"),
                new Item("Area de administracion", "forms.svg")
                        .subMenu("Administrar Productos", FormAdminProductos.class)
                        .subMenu("Administrar Ventas", FormAdminVentas.class)
                        .subMenu("Administrar Nomina", FormInput.class),
                new Item("Area de Staff", "components.svg")
                        .subMenu("Punto de Venta", FormResponsiveLayout1.class),
                new Item("Area de Notificaciones", "pack.svg")
                        .subMenu("Reportes", FormReportes.class),
                new Item("TestMenu1", "email.svg")
                        .subMenu("Inbox")
                        
                        .subMenu(
                                new Item("Group Read")
                                        .subMenu("Read 1")
                                        .subMenu("Read 2")
                                        .subMenu(
                                                new Item("Group Item")
                                                        .subMenu("Item 1")
                                                        .subMenu("Item 2")
                                                        .subMenu("Item 3")
                                                        .subMenu("Item 4")
                                                        .subMenu("Item 5")
                                                        .subMenu("Item 6")
                                        )
                                        .subMenu("Read 3")
                                        .subMenu("Read 4")
                                        .subMenu("Read 5")
                        )
                        .subMenu("Compost"),
                new Item("TestMenu2", "chat.svg"),
                new Item("TestMenu3", "calendar.svg"),
                new Item.Label("Otros"),
                new Item("TestMenu1", "plugin.svg")
                        .subMenu("Plugin 1")
                        .subMenu("Plugin 2")
                        .subMenu("Plugin 3"),
                new Item("Configuracion", "setting.svg", FormSetting.class),
                new Item("About", "about.svg"),
                new Item("Logout", "logout.svg")
        };

        simpleMenuOption.setMenuStyle(new MenuStyle() {

            @Override
            public void styleMenuItem(JButton menu, int[] index, boolean isMainItem) {
                boolean isTopLevel = index.length == 1;
                if (isTopLevel) {
                    // adjust item menu at the top level because it's contain icon
                    menu.putClientProperty(FlatClientProperties.STYLE, "" +
                            "margin:-1,0,-1,0;");
                }
            }

            @Override
            public void styleMenu(JComponent component) {
                component.putClientProperty(FlatClientProperties.STYLE, getDrawerBackgroundStyle());
            }
        });

        simpleMenuOption.getMenuStyle().setDrawerLineStyleRenderer(new DrawerStraightDotLineStyle());
        simpleMenuOption.setMenuValidation(new MyMenuValidation());

        simpleMenuOption.addMenuEvent((action, index) -> {
            System.out.println("Drawer menu selected " + Arrays.toString(index));
            Class<?> itemClass = action.getItem().getItemClass();
            int i = index[0];
            if (i == 9) {
                action.consume();
                FormManager.showAbout();
                return;
            } else if (i == 10) {
                action.consume();
                FormManager.logout();
                return;
            }
            if (itemClass == null || !Form.class.isAssignableFrom(itemClass)) {
                action.consume();
                return;
            }
            Class<? extends Form> formClass = (Class<? extends Form>) itemClass;
            FormManager.showForm(AllForms.getForm(formClass));
        });

        simpleMenuOption.setMenus(items)
                .setBaseIconPath("coolbox/app/demo/drawer/icon")
                .setIconScale(0.45f);

        return simpleMenuOption;
    }

    @Override
    public int getOpenDrawerAt() {
        return 1000;
    }

    @Override
    public boolean openDrawerAtScale() {
        return false;
    }

    @Override
    public void build(DrawerPanel drawerPanel) {
        drawerPanel.putClientProperty(FlatClientProperties.STYLE, getDrawerBackgroundStyle());
        FlatLafStyleUtils.appendStyle(drawerPanel, "border:0,0,0,1,$Separator.foreground;");
    }

    private static String getDrawerBackgroundStyle() {
        return "background:$Menu.background;";
    }
}
