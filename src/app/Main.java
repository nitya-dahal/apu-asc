package app;

import ui.LoginFrame;

import javax.swing.*;
import java.io.File;

/**
 * APU Automotive Service Center
 * Main entry point — run this class to start the application.
 */
public class Main {

    public static void main(String[] args) {
        // Ensure data directory and required files exist before anything launches
        initDataFiles();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            new LoginFrame().setVisible(true);
        });
    }

    /**
     * Creates the data/ folder and any missing data files so the app
     * never crashes on a fresh clone or first run.
     */
    private static void initDataFiles() {
        File dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        String[] requiredFiles = {
            "data/users.txt",
            "data/appointments.txt",
            "data/payments.txt",
            "data/receipts.txt",
            "data/feedback.txt",
            "data/comments.txt",
            "data/prices.txt"
        };

        for (String path : requiredFiles) {
            File f = new File(path);
            if (!f.exists()) {
                try {
                    f.createNewFile();
                } catch (Exception e) {
                    System.err.println("Warning: Could not create " + path + " -> " + e.getMessage());
                }
            }
        }
    }
}
