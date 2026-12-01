package uz.inha.library.client;

import com.formdev.flatlaf.FlatLightLaf;
import uz.inha.library.client.ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Font;

/** Client'ni ishga tushirish. */
public class ClientMain {

    public static void main(String[] args) {
        // macOS: menyu ekranning yuqori qatorida chiqadi
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("apple.awt.application.name", "Kutubxona");

        FlatLightLaf.setup();
        // proyektor/monitorda yaxshi ko'rinishi uchun shriftni kattaroq qilamiz
        Font base = UIManager.getFont("defaultFont");
        UIManager.put("defaultFont", base.deriveFont(15f));
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("TabbedPane.tabHeight", 40);

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
