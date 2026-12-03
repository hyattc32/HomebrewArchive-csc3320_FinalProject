/**
 * Name: Chloe Hyatt
 * Class: CSC3320-112
 * Final Term Project: The Homebrew Archive
 * Date: 11/14/26
 */

import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;

public class ChooseUserDialog extends JDialog {

    private final UserDAO userDAO = new UserDAO();

    private final JComboBox<User> userDropdown = new JComboBox<>();

    private User selectedUser;


    public ChooseUserDialog() throws SQLException {

        super(
                (Frame) null,
                "The Homebrew Archive - Choose User",
                true
        );

        loadUsers();
        buildInterface();

        pack();
        setResizable(false);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }


    private void loadUsers() throws SQLException {

        List<User> users = userDAO.getAllUsers();

        for (User user : users) {
            userDropdown.addItem(user);
        }

        if (users.isEmpty()) {
            throw new SQLException("No users were found in the Users table. " + "Add at least one user before starting the application.");
        }
    }


    private void buildInterface() {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridwidth = 2;


        // Title
        JLabel title = new JLabel(
                "The Homebrew Archive",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Serif", Font.BOLD, 24));

        gbc.gridy = 0;
        panel.add(title, gbc);


        // Subtitle
        JLabel subtitle = new JLabel(
                "Choose a user to continue",
                SwingConstants.CENTER
        );

        gbc.gridy = 1;
        panel.add(subtitle, gbc);


        // Dropdown label
        JLabel userLabel = new JLabel("User:");

        gbc.gridy = 2;
        panel.add(userLabel, gbc);


        // User dropdown
        userDropdown.setPreferredSize(new Dimension(220, 28));

        gbc.gridy = 3;
        panel.add(userDropdown, gbc);


        // Continue button
        JButton continueButton = new JButton("Continue");

        continueButton.addActionListener(e -> {

            selectedUser = (User) userDropdown.getSelectedItem();

            dispose();
        });

        gbc.gridy = 4;
        panel.add(continueButton, gbc);


        getRootPane().setDefaultButton(continueButton);

        add(panel);
    }


    // Returns null if the dialog was closed without continuing.
    public User getSelectedUser() {
        return selectedUser;
    }
}