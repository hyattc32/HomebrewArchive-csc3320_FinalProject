package frontend;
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

import backend.User;
import backend.UserDAO;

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

        userDropdown.removeAllItems();

        for (User user : users) {
            userDropdown.addItem(user);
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

            if (selectedUser != null) {
                dispose();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select a user or create a new user.",
                        "No User Selected",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });

        gbc.gridy = 4;
        panel.add(continueButton, gbc);


        // Create New User button
        JButton createUserButton = new JButton("Create New User");

        createUserButton.addActionListener(e -> createNewUser());

        gbc.gridy = 5;
        panel.add(createUserButton, gbc);


        getRootPane().setDefaultButton(continueButton);

        add(panel);
    }


    // Prompts the user for a name and adds the new user to the database.
    private void createNewUser() {

        String username = JOptionPane.showInputDialog(
                this,
                "Enter your name:",
                "Create New User",
                JOptionPane.PLAIN_MESSAGE
        );

        // The user clicked Cancel.
        if (username == null) {
            return;
        }

        // Remove unnecessary whitespace.
        username = username.trim();

        // Validate the username.
        if (username.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Name cannot be empty.",
                    "Invalid Name",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (username.length() > 50) {

            JOptionPane.showMessageDialog(
                    this,
                    "Name cannot exceed 50 characters.",
                    "Invalid Name",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            // Insert the new user into the database.
            User newUser = userDAO.createUser(username);

            // Add the new user to the dropdown and select them.
            userDropdown.addItem(newUser);
            userDropdown.setSelectedItem(newUser);

            JOptionPane.showMessageDialog(
                    this,
                    "User created successfully!",
                    "User Created",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not create user:\n\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // Returns null if the dialog was closed without continuing.
    public User getSelectedUser() {
        return selectedUser;
    }
}
