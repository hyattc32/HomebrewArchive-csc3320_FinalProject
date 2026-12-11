package backend;
/**
 * Name: Chloe Hyatt
 * Class: CSC3320-112
 * Final Term Project: The Homebrew Archive
 * Date: 11/14/26
 */


import javax.swing.*;

import frontend.ChooseUserDialog;
import frontend.MainWindow;

public class Main {

    public static void main(String[] args) {

        // Start the Swing application on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {

            try {

                // Asks which existing database user is using the application.
                ChooseUserDialog userDialog = new ChooseUserDialog();

                userDialog.setVisible(true);

                User currentUser = userDialog.getSelectedUser();


                // If the dialog was closed without choosing a user, exit.
                if (currentUser == null) {
                    System.exit(0);
                    return;
                }


                // Open the main application with the selected user.
                MainWindow window = new MainWindow(currentUser);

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