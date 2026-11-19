/**
 * Name: Chloe Hyatt
 * Class: CSC3320-112
 * Final Term Project: The Homebrew Archive
 * Date: 11/14/26
 */


import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        // Start the Swing application
        SwingUtilities.invokeLater(() -> {

            try {

                MainWindow window = new MainWindow();

                window.setVisible(true);

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                        null,
                        "Could not start the application:\n\n" +
                                e.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );

                e.printStackTrace();
            }
        });
    }
}
