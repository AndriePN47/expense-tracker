package controller;

import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import storage.FileStorage;
import ui.MainPanel;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FileStorage storage = new FileStorage();
            DataHandler handler = new DataHandler(storage);

            try {
                handler.load();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Gagal memuat data awal: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

            JFrame frame = new JFrame("Expense Tracker");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(700, 450);
            frame.setLocationRelativeTo(null); // Center on screen
            frame.add(new MainPanel(handler));
            frame.setVisible(true);
        });
    }
}
