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
import javax.swing.event.*;

import backend.Ability;
import backend.Homebrew;
import backend.HomebrewDAO;
import backend.User;

public class MainWindow extends JFrame {

    private final HomebrewDAO homebrewDAO = new HomebrewDAO();

    // The user selected when the application started.
    private final User currentUser;

    private DefaultListModel<Homebrew> listModel;
    private JList<Homebrew> homebrewList;

    private JTextField searchField;
    private JComboBox<String> categoryFilter;

    private JTextArea detailsArea;
    private JLabel resultCountLabel;

    private JButton editButton;
    private JButton deleteButton;
    private JButton favoriteButton;
    private JButton printButton;

    // Application colors
    private final Color BACKGROUND = new Color(18, 24, 38);
    private final Color PANEL = new Color(29, 38, 56);
    private final Color ACCENT = new Color(207, 174, 111);
    private final Color TEXT = new Color(235, 230, 218);
    private final Color MUTED = new Color(170, 180, 195);


    public MainWindow(User currentUser) throws SQLException {

        this.currentUser = currentUser;

        setTitle(
                "The Homebrew Archive - " + currentUser.getUsername()
        );

        setSize(1000, 650);
        setMinimumSize(new Dimension(750, 500));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        buildInterface();
        loadCategories();
        setupListeners();

        refreshHomebrews();
    }


    // Build the main application layout
    private void buildInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));

        mainPanel.setBackground(BACKGROUND);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );


        // ---------------- HEADER ----------------

        JPanel headerPanel = new JPanel(new BorderLayout());

        headerPanel.setBackground(BACKGROUND);

        JLabel titleLabel = new JLabel("The Homebrew Archive");

        titleLabel.setFont(new Font("Serif", Font.BOLD, 30));
        titleLabel.setForeground(ACCENT);

        JLabel subtitleLabel = new JLabel(
                "Browse and discover custom D&D content"
        );

        subtitleLabel.setForeground(MUTED);

        JPanel titleContainer = new JPanel(new GridLayout(2, 1));

        titleContainer.setBackground(BACKGROUND);

        titleContainer.add(titleLabel);
        titleContainer.add(subtitleLabel);

        headerPanel.add(titleContainer, BorderLayout.WEST);


        // Display the user selected when the application started.
        JLabel userLabel = new JLabel(
                "User: " + currentUser.getUsername()
        );

        userLabel.setForeground(TEXT);

        headerPanel.add(userLabel, BorderLayout.EAST);


        // ---------------- SEARCH AND FILTER ----------------

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        searchPanel.setBackground(BACKGROUND);

        JLabel searchLabel = new JLabel("Search:");

        searchLabel.setForeground(TEXT);

        searchField = new JTextField(22);

        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JLabel categoryLabel = new JLabel("Category:");

        categoryLabel.setForeground(TEXT);

        categoryFilter = new JComboBox<>();

        categoryFilter.setPreferredSize(new Dimension(160, 28));

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(categoryLabel);
        searchPanel.add(categoryFilter);


        // Combine header and search panel
        JPanel topPanel = new JPanel(new BorderLayout(0, 15));

        topPanel.setBackground(BACKGROUND);

        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);


        // ---------------- HOMEBREW LIST ----------------

        listModel = new DefaultListModel<>();

        homebrewList = new JList<>(listModel);

        homebrewList.setFont(new Font("SansSerif", Font.PLAIN, 15));

        homebrewList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        homebrewList.setBackground(PANEL);
        homebrewList.setForeground(TEXT);

        homebrewList.setSelectionBackground(
                new Color(75, 85, 105)
        );

        JScrollPane listScrollPane = new JScrollPane(homebrewList);

        listScrollPane.setPreferredSize(new Dimension(300, 400));

        JPanel listPanel = new JPanel(new BorderLayout(5, 10));

        listPanel.setBackground(BACKGROUND);

        JLabel listTitle = new JLabel("Homebrew Entries");

        listTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        listTitle.setForeground(ACCENT);

        resultCountLabel = new JLabel("0 entries");

        resultCountLabel.setForeground(MUTED);

        listPanel.add(listTitle, BorderLayout.NORTH);
        listPanel.add(listScrollPane, BorderLayout.CENTER);
        listPanel.add(resultCountLabel, BorderLayout.SOUTH);


        // ---------------- DETAILS PANEL ----------------

        detailsArea = new JTextArea();

        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);

        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        detailsArea.setBackground(PANEL);
        detailsArea.setForeground(TEXT);

        detailsArea.setMargin(new Insets(15, 15, 15, 15));

        detailsArea.setText(
                "Select a homebrew entry to view its details."
        );

        JScrollPane detailsScrollPane =
                new JScrollPane(detailsArea);

        JPanel detailsPanel = new JPanel(new BorderLayout(5, 10));

        detailsPanel.setBackground(BACKGROUND);

        JLabel detailsTitle = new JLabel("Homebrew Details");

        detailsTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        detailsTitle.setForeground(ACCENT);

        detailsPanel.add(detailsTitle, BorderLayout.NORTH);
        detailsPanel.add(detailsScrollPane, BorderLayout.CENTER);


        // ---------------- SPLIT PANE ----------------

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                listPanel,
                detailsPanel
        );

        splitPane.setDividerLocation(300);
        splitPane.setResizeWeight(0.3);

        splitPane.setBackground(BACKGROUND);
        splitPane.setBorder(null);


        // ---------------- ACTION BUTTONS ----------------

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );

        buttonPanel.setBackground(BACKGROUND);

        JButton addButton = new JButton("Add Homebrew");

        editButton = new JButton("Edit Selected");

        deleteButton = new JButton("Delete Selected");

        favoriteButton = new JButton("Save to Favorites");

        printButton = new JButton("Print Selected");

        styleButton(addButton);
        styleButton(editButton);
        styleButton(deleteButton);
        styleButton(favoriteButton);
        styleButton(printButton);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(favoriteButton);
        buttonPanel.add(printButton);

        updateActionButtons();


        // Add button actions

        addButton.addActionListener(e -> addHomebrew());

        editButton.addActionListener(e -> editHomebrew());

        deleteButton.addActionListener(e -> deleteHomebrew());

        favoriteButton.addActionListener(e -> saveFavorite());

        printButton.addActionListener(e -> printHomebrew());


        // ---------------- FINAL LAYOUT ----------------

        mainPanel.add(topPanel, BorderLayout.NORTH);

        mainPanel.add(splitPane, BorderLayout.CENTER);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }


    // Style the application buttons
    private void styleButton(JButton button) {

        button.setFocusPainted(false);

        button.setBackground(PANEL);
        button.setForeground(ACCENT);

        button.setFont(new Font("SansSerif", Font.BOLD, 12));

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                )
        );

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }


    // ---------------- DATABASE OPERATIONS ----------------

    // Load categories from MySQL
    private void loadCategories() throws SQLException {

        categoryFilter.addItem("All");

        List<String> categories =
                homebrewDAO.getAllCategories();

        for (String category : categories) {

            categoryFilter.addItem(category);
        }
    }


    // Retrieve homebrew entries based on search/filter values
    private void refreshHomebrews() {

        try {

            String searchText = searchField.getText().trim();

            String category =
                    (String) categoryFilter.getSelectedItem();

            if (category == null) {

                category = "All";
            }

            List<Homebrew> homebrews =
                homebrewDAO.searchHomebrews(
                searchText,
                category,
                currentUser.getUserId()
            );

            listModel.clear();

            for (Homebrew homebrew : homebrews) {

                listModel.addElement(homebrew);
            }

            resultCountLabel.setText(
                    homebrews.size() + " entries"
            );

            if (!listModel.isEmpty()) {

                homebrewList.setSelectedIndex(0);

            } else {

                detailsArea.setText(
                        "No homebrew entries found."
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not retrieve homebrew entries:\n" +
                            e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // ---------------- DISPLAY DETAILS ----------------

    private void displayHomebrewDetails() {

        Homebrew selected = homebrewList.getSelectedValue();

        if (selected == null) {

            detailsArea.setText(
                    "Select a homebrew entry to view its details."
            );

            return;
        }

        StringBuilder details = new StringBuilder();

        details.append("HOMEBREW ENTRY\n");
        details.append("==============================\n\n");

        details.append("Name: ")
                .append(selected.getName())
                .append("\n\n");

        details.append("Category: ")
                .append(selected.getCategoryName())
                .append("\n");

        details.append("Creator: ")
                .append(selected.getCreatorUsername())
                .append("\n");

        details.append("Status: ")
                .append(selected.isPublished()
                        ? "Published"
                        : "Unpublished")
                .append("\n");

        details.append("ID: ")
                .append(selected.getHomebrewId())
                .append("\n\n");

        details.append("DESCRIPTION\n");
        details.append("==============================\n");

        details.append(selected.getDescription())
                .append("\n\n");

        details.append("ABILITIES\n");
        details.append("==============================\n\n");

        if (selected.getAbilities().isEmpty()) {

            details.append("No associated abilities.");

        } else {

            for (Ability ability : selected.getAbilities()) {

                details.append("• ")
                        .append(ability.getName())
                        .append("\n");

                details.append(ability.getDescription())
                        .append("\n\n");
            }
        }

        detailsArea.setText(details.toString());

        detailsArea.setCaretPosition(0);
    }

    private void addHomebrew() {

        try {
            AddHomebrewDialog dialog =
                new AddHomebrewDialog(this, homebrewDAO.getAllCategories());

            dialog.setVisible(true);

            if (!dialog.isConfirmed()) {
                return;
            }

            homebrewDAO.addHomebrew(
                currentUser.getUserId(),
                dialog.getHomebrewName(),
                dialog.getDescription(),
                dialog.getCategory(),
                dialog.getAbilities(),
                dialog.isPublished());

            searchField.setText("");
            categoryFilter.setSelectedItem("All");

            refreshHomebrews();

            JOptionPane.showMessageDialog(
                this,
                "Your homebrew was successfully added!",
                "Homebrew Created",
                JOptionPane.INFORMATION_MESSAGE
             );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Could not save the homebrew:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }


    
    private void editHomebrew() {

        Homebrew selected = homebrewList.getSelectedValue();

        if (selected == null) {
            return;
        }

        try {

            AddHomebrewDialog dialog =
                new AddHomebrewDialog(
                        this,
                        homebrewDAO.getAllCategories(),
                        selected
                );

            dialog.setVisible(true);

            if (!dialog.isConfirmed()) {
                return;
            }

            homebrewDAO.updateHomebrew(
                selected.getHomebrewId(),
                currentUser.getUserId(),
                dialog.getHomebrewName(),
                dialog.getDescription(),
                dialog.getCategory(),
                dialog.getAbilities(),
                dialog.isPublished()
            );

            refreshHomebrews();

            JOptionPane.showMessageDialog(
                this,
                "Your homebrew was successfully updated!",
                "Homebrew Updated",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Could not update the homebrew:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }


    
    private void deleteHomebrew() {

        Homebrew selected = homebrewList.getSelectedValue();

        if (selected == null) {
            return;
        }

        if (!selected.getCreatorUsername().equals(
                currentUser.getUsername())) {

            JOptionPane.showMessageDialog(
                    this,
                    "You can only delete homebrews that you created.",
                    "Permission Denied",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete \"" +
                        selected.getName() + "\"?\n\n" +
                        "This action cannot be undone.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean deleted = homebrewDAO.deleteHomebrew(
                    selected.getHomebrewId(),
                    currentUser.getUserId()
            );

            if (deleted) {

                refreshHomebrews();

                JOptionPane.showMessageDialog(
                        this,
                        "Your homebrew was successfully deleted!",
                        "Homebrew Deleted",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "The homebrew could not be found or you do not own it.",
                        "Permission Denied",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not delete the homebrew:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // Print the currently selected homebrew entry.
        private void printHomebrew() {

            Homebrew selected = homebrewList.getSelectedValue();

            if (selected == null) {
                return;
            }

            try {

                // Open the standard print dialog.
                detailsArea.print();

            } catch (java.awt.print.PrinterException e) {

            JOptionPane.showMessageDialog(
                this,
                "Could not print the homebrew:\n" +
                        e.getMessage(),
                "Printing Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // Planned functionality

    private void saveFavorite() {

        if (homebrewList.getSelectedValue() == null) {

            return;
        }

        showNotImplemented("Save to Favorites");
    }


    // Display a message for unfinished functionality
    private void showNotImplemented(String feature) {

        JOptionPane.showMessageDialog(
                this,
                feature + " is planned for a future version.\n\n" +
                        "This functionality is not implemented yet. " +
                        "No database changes have been made.",
                "Feature Coming Soon",
                JOptionPane.INFORMATION_MESSAGE
        );
    }


    // Enable or disable buttons based on the current selection
    private void updateActionButtons() {

        Homebrew selected = homebrewList.getSelectedValue();

        boolean hasSelection = selected != null;

        boolean isOwner = hasSelection &&
                selected.getCreatorUsername().equals(
                        currentUser.getUsername()
                );

        editButton.setEnabled(isOwner);

        deleteButton.setEnabled(isOwner);

        favoriteButton.setEnabled(hasSelection);

        printButton.setEnabled(hasSelection);
    }


    // ---------------- EVENT LISTENERS ----------------

    private void setupListeners() {

        // Refresh when search text changes
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {

                        refreshHomebrews();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {

                        refreshHomebrews();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {

                        refreshHomebrews();
                    }
                }
        );


        // Refresh when category changes
        categoryFilter.addActionListener(
                e -> refreshHomebrews()
        );


        // Display details when an entry is selected
        homebrewList.addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                displayHomebrewDetails();

                updateActionButtons();
            }
        });
    }
}