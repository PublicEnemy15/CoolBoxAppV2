package coolbox.app.demo.utils;

import java.awt.Font;

public class AppFonts {

    public static Font TITLE;
    public static Font NORMAL;

    static {
        try {

            TITLE = Font.createFont(
                Font.TRUETYPE_FONT,
                AppFonts.class.getResourceAsStream("/coolbox/app/demo/font/DotArray.ttf")
            ).deriveFont(Font.BOLD, 32f);


            NORMAL = Font.createFont(
                Font.TRUETYPE_FONT,
                AppFonts.class.getResourceAsStream("/coolbox/app/demo/font/ProtoMono.ttf")
            ).deriveFont(Font.PLAIN, 13f);


        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}