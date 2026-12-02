import controller.LibraryController;
import model.LibraryManager;
import util.FileManager;
import view.LoginFrame;

import javax.swing.*;

/**
 * Main entry point for the Digital Library Management System (Java Swing + OOP + MVC).
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            FileManager fileManager = new FileManager();
            LibraryManager libraryManager = new LibraryManager(fileManager);
            LibraryController controller = new LibraryController(libraryManager);

            LoginFrame loginFrame = new LoginFrame(controller);
            loginFrame.setVisible(true);
        });
    }
}
