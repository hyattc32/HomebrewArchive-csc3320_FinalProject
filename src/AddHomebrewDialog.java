/**
 * Name: Chloe Hyatt
 * Class: CSC3320-112
 * Final Term Project: The Homebrew Archive
 * Date: 11/14/26
 */

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class AddHomebrewDialog extends JDialog {

    private JTextField nameField;
    private JComboBox<String> categoryCombo;
    private JTextArea descriptionArea;

    private JPanel abilitiesPanel;

    // Keeps track of the input fields for each ability.
    private List<AbilityFields> abilityFields = new ArrayList<>();

    // Tracks whether the user clicked Save.
    private boolean confirmed = false;


    public AddHomebrewDialog(Window owner, List<String> categories) {

        super(owner, "Add Homebrew", ModalityType.APPLICATION_MODAL);

        setSize(600, 650);
        setMinimumSize(new Dimension(500, 500));
        setLocationRelativeTo(owner);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        buildInterface(categories);
    }


    // ---------------- BUILD THE FORM ----------------

    private void buildInterface(List<String> categories) {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );


        // ---------------- BASIC INFORMATION ----------------

        JPanel formPanel = new JPanel();

        formPanel.setLayout(
                new BoxLayout(formPanel, BoxLayout.Y_AXIS)
        );

        // Homebrew name
        formPanel.add(new JLabel("Homebrew Name:"));

        nameField = new JTextField(30);

        formPanel.add(nameField);
        formPanel.add(Box.createVerticalStrut(10));


        // Category
        formPanel.add(new JLabel("Category:"));

        categoryCombo = new JComboBox<>(
                categories.toArray(new String[0])
        );

        formPanel.add(categoryCombo);
        formPanel.add(Box.createVerticalStrut(10));


        // Description
        formPanel.add(new JLabel("Description:"));

        descriptionArea = new JTextArea(5, 30);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JScrollPane descriptionScroll = new JScrollPane(
                descriptionArea
        );

        formPanel.add(descriptionScroll);


        // ---------------- ABILITIES ----------------

        JPanel abilitySection = new JPanel(new BorderLayout(5, 5));

        abilitySection.setBorder(
                BorderFactory.createTitledBorder("Abilities (Optional)")
        );

        abilitiesPanel = new JPanel();

        abilitiesPanel.setLayout(
                new BoxLayout(abilitiesPanel, BoxLayout.Y_AXIS)
        );

        JScrollPane abilitiesScroll = new JScrollPane(
                abilitiesPanel
        );

        abilitiesScroll.setPreferredSize(
                new Dimension(500, 200)
        );

        JButton addAbilityButton = new JButton("Add Ability");

        addAbilityButton.addActionListener(
                e -> addAbilityFields()
        );

        abilitySection.add(
                abilitiesScroll,
                BorderLayout.CENTER
        );

        abilitySection.add(
                addAbilityButton,
                BorderLayout.SOUTH
        );


        // ---------------- SAVE AND CANCEL ----------------

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(
                e -> validateAndConfirm()
        );

        cancelButton.addActionListener(
                e -> dispose()
        );

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);


        // ---------------- FINAL LAYOUT ----------------

        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(abilitySection, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }


    // ---------------- ABILITY INPUTS ----------------

    // Add another set of fields for an ability.
    private void addAbilityFields() {

        JPanel abilityPanel = new JPanel(
                new BorderLayout(5, 5)
        );

        abilityPanel.setBorder(
                BorderFactory.createEtchedBorder()
        );

        abilityPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 130)
        );


        JPanel inputPanel = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        JTextField abilityNameField = new JTextField();

        abilityNameField.setBorder(
                BorderFactory.createTitledBorder("Ability Name")
        );

        JTextArea abilityDescriptionArea = new JTextArea(3, 20);

        abilityDescriptionArea.setLineWrap(true);
        abilityDescriptionArea.setWrapStyleWord(true);

        JScrollPane abilityDescriptionScroll = new JScrollPane(
                abilityDescriptionArea
        );

        abilityDescriptionScroll.setBorder(
                BorderFactory.createTitledBorder("Ability Description")
        );

        inputPanel.add(abilityNameField);
        inputPanel.add(abilityDescriptionScroll);


        JButton removeButton = new JButton("Remove");

        abilityPanel.add(inputPanel, BorderLayout.CENTER);
        abilityPanel.add(removeButton, BorderLayout.EAST);


        AbilityFields fields = new AbilityFields(
                abilityNameField,
                abilityDescriptionArea,
                abilityPanel
        );

        abilityFields.add(fields);


        removeButton.addActionListener(e -> {

            abilityFields.remove(fields);

            abilitiesPanel.remove(abilityPanel);

            abilitiesPanel.revalidate();
            abilitiesPanel.repaint();
        });


        abilitiesPanel.add(abilityPanel);

        abilitiesPanel.revalidate();
        abilitiesPanel.repaint();
    }


    // ---------------- VALIDATION ----------------

    private void validateAndConfirm() {

        String name = nameField.getText().trim();

        String category = (String) categoryCombo.getSelectedItem();

        if (name.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a name for the homebrew.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (category == null || category.isBlank()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a category.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }


        // Make sure each added ability has both fields filled in.
        for (AbilityFields fields : abilityFields) {

            String abilityName =
                    fields.nameField.getText().trim();

            String abilityDescription =
                    fields.descriptionArea.getText().trim();

            if (abilityName.isEmpty() || abilityDescription.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please complete both fields for each ability, " +
                                "or remove the empty ability.",
                        "Incomplete Ability",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }
        }


        confirmed = true;

        dispose();
    }


    // ---------------- GETTERS ----------------

    public boolean isConfirmed() {
        return confirmed;
    }


    public String getHomebrewName() {
        return nameField.getText().trim();
    }


    public String getCategory() {
        return (String) categoryCombo.getSelectedItem();
    }


    public String getDescription() {
        return descriptionArea.getText().trim();
    }


    public List<AbilityInput> getAbilities() {

        List<AbilityInput> abilities = new ArrayList<>();

        for (AbilityFields fields : abilityFields) {

            abilities.add(
                    new AbilityInput(
                            fields.nameField.getText().trim(),
                            fields.descriptionArea.getText().trim()
                    )
            );
        }

        return abilities;
    }


    // Holds the input fields for one ability.
    private static class AbilityFields {

        private JTextField nameField;
        private JTextArea descriptionArea;
        private JPanel panel;

        public AbilityFields(JTextField nameField, JTextArea descriptionArea, JPanel panel) {
            this.nameField = nameField;
            this.descriptionArea = descriptionArea;
            this.panel = panel;
        }
    }


    // Holds the completed information for one ability.
    public static class AbilityInput {

        private String name;
        private String description;

        public AbilityInput(String name, String description) {
            this.name = name;
            this.description = description;
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }
    }
}
