package uz.inha.library.client;

import uz.inha.library.client.ui.LoginFrame;
import uz.inha.library.client.ui.Theme;

import javax.swing.SwingUtilities;

/** Client'ni ishga tushirish. */
public class ClientMain {

    public static void main(String[] args) {
        // macOS: menyu ekranning yuqori qatorida chiqadi
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("apple.awt.application.name", "Kutubxona");

        Theme.install(false);
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
