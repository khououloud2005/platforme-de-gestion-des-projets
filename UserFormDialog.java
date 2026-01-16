package ui;

import models.User;
import models.User.UserRole;
import services.AdminService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import static models.User.UserRole.ADMIN;
import static models.User.UserRole.PROFESSOR;
import static models.User.UserRole.STUDENT;

/**
 * Dialogue pour ajouter ou modifier un utilisateur
 */
public class UserFormDialog extends JDialog {
    private AdminService adminService;
    private User user;
    private boolean isEditMode;
    private boolean success = false;
    
    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JComboBox<String> roleCombo;
    private JComboBox<String> niveauCombo;
    
    private final Color PRIMARY_COLOR = new Color(79, 70, 229);
    private final Color SUCCESS_COLOR = new Color(34, 197, 94);
    private final Color DANGER_COLOR = new Color(239, 68, 68);
    private final Color TEXT_PRIMARY = new Color(30, 41, 59);
    
    public UserFormDialog(Frame parent, User user, AdminService adminService) {
        super(parent, user == null ? "Ajouter un Utilisateur" : "Modifier l'Utilisateur", true);
        this.adminService = adminService;
        this.user = user;
        this.isEditMode = (user != null);
        
        initializeUI();
        if (isEditMode) {
            fillFormWithUserData();
        }
    }
    
    private void initializeUI() {
        setSize(600, 750);  // Augmenté de 700 à 750
        setLocationRelativeTo(getParent());
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        // Titre
        JLabel titleLabel = new JLabel(isEditMode ? "Modifier l'Utilisateur" : " Nouvel Utilisateur");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_PRIMARY);
        
        // Formulaire avec scroll
        JPanel formPanel = createFormPanel();
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        // Boutons
        JPanel buttonPanel = createButtonPanel();
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);  // Changé : formPanel → scrollPane
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);
        
        // Nom d'utilisateur
        addFormField(panel, gbc, 0, "Nom d'utilisateur *");
        usernameField = createTextField();
        gbc.gridy = 1;
        panel.add(usernameField, gbc);
        
        // Email
        addFormField(panel, gbc, 2, "Email *");
        emailField = createTextField();
        gbc.gridy = 3;
        panel.add(emailField, gbc);
        
        // Mot de passe
        addFormField(panel, gbc, 4, isEditMode ? "Nouveau mot de passe (laisser vide pour ne pas changer)" : "Mot de passe *");
        passwordField = new JPasswordField();
        stylePasswordField(passwordField);
        gbc.gridy = 5;
        panel.add(passwordField, gbc);
        
        // Confirmation mot de passe
        addFormField(panel, gbc, 6, "Confirmer le mot de passe");
        confirmPasswordField = new JPasswordField();
        stylePasswordField(confirmPasswordField);
        gbc.gridy = 7;
        panel.add(confirmPasswordField, gbc);
        
        // Prénom
        addFormField(panel, gbc, 8, "Prénom *");
        firstNameField = createTextField();
        gbc.gridy = 9;
        panel.add(firstNameField, gbc);
        
        // Nom
        addFormField(panel, gbc, 10, "Nom *");
        lastNameField = createTextField();
        gbc.gridy = 11;
        panel.add(lastNameField, gbc);
        
        // Rôle
        addFormField(panel, gbc, 12, "Rôle *");
        String[] roles = {"Étudiant", "Professeur", "Administrateur"};
        roleCombo = new JComboBox<>(roles);
        roleCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleCombo.setPreferredSize(new Dimension(0, 40));
        gbc.gridy = 13;
        panel.add(roleCombo, gbc);
        
        // Niveau
        addFormField(panel, gbc, 14, "Niveau *");
        String[] niveaux = {"1lig", "2BI", "3BI", "1LSG", "2LSG", "3Mkg", "3Mgmt", "3Fin", "M1", "M2", "Doctorat", "administration", "Professeur"};
        niveauCombo = new JComboBox<>(niveaux);
        niveauCombo.setEditable(true);
        niveauCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        niveauCombo.setPreferredSize(new Dimension(0, 40));
        gbc.gridy = 15;
        panel.add(niveauCombo, gbc);
               
        return panel;
    }
    
    private void addFormField(JPanel panel, GridBagConstraints gbc, int gridy, String labelText) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = gridy;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(15, 0, 5, 0);
        panel.add(label, gbc);
    }
    
    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(0, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
            BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        return field;
    }
    
    private void stylePasswordField(JPasswordField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(0, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
            BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panel.setBackground(Color.WHITE);
        
        JButton cancelBtn = createStyledButton("Annuler", DANGER_COLOR);
        cancelBtn.addActionListener(e -> dispose());
        
        JButton saveBtn = createStyledButton(isEditMode ? "Modifier" : "Ajouter", SUCCESS_COLOR);
        saveBtn.addActionListener(e -> saveUser());
        
        panel.add(cancelBtn);
        panel.add(saveBtn);
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.brighter());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void fillFormWithUserData() {
        usernameField.setText(user.getUsername());
        emailField.setText(user.getEmail());
        firstNameField.setText(user.getFirstName());
        lastNameField.setText(user.getLastName());
        niveauCombo.setSelectedItem(user.getDepartment());
        
        switch (user.getRole()) {
            case STUDENT:
                roleCombo.setSelectedIndex(0);
                break;
            case PROFESSOR:
                roleCombo.setSelectedIndex(1);
                break;
            case ADMIN:
                roleCombo.setSelectedIndex(2);
                break;
        }
    }
    
    private void saveUser() {
        // Validation
        if (!validateForm()) {
            return;
        }
        
        User userToSave;
        if (isEditMode) {
            userToSave = user;
        } else {
            userToSave = new User();
        }
        
        userToSave.setUsername(usernameField.getText().trim());
        userToSave.setEmail(emailField.getText().trim());
        userToSave.setFirstName(firstNameField.getText().trim());
        userToSave.setLastName(lastNameField.getText().trim());
        userToSave.setDepartment((String) niveauCombo.getSelectedItem());
        
        // Rôle
        String selectedRole = (String) roleCombo.getSelectedItem();
        switch (selectedRole) {
            case "Étudiant":
                userToSave.setRole(UserRole.STUDENT);
                break;
            case "Professeur":
                userToSave.setRole(UserRole.PROFESSOR);
                break;
            case "Administrateur":
                userToSave.setRole(UserRole.ADMIN);
                break;
        }
        
        // Mot de passe
        String password = new String(passwordField.getPassword());
        if (!password.isEmpty()) {
            userToSave.setPassword(password);
        }
        // Sauvegarder
        boolean result;
        if (isEditMode) {
            result = adminService.updateUser(userToSave);
        } else {
            result = adminService.addUser(userToSave);
        }
        
        if (result) {
            success = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "Erreur: Le nom d'utilisateur ou l'email existe déjà.",
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validateForm() {
        // Vérifier les champs obligatoires
        if (usernameField.getText().trim().isEmpty()) {
            showError("Le nom d'utilisateur est obligatoire.");
            return false;
        }
        
        if (emailField.getText().trim().isEmpty()) {
            showError("L'email est obligatoire.");
            return false;
        }
        
        // Validation email
        if (!isValidEmail(emailField.getText().trim())) {
        showError("L'email doit suivre le format:\nprénom.nom.année@ihec.ucar.tn");
        return false;
        }
        
        if (firstNameField.getText().trim().isEmpty()) {
            showError("Le prénom est obligatoire.");
            return false;
        }
        
        if (lastNameField.getText().trim().isEmpty()) {
            showError("Le nom est obligatoire.");
            return false;
        }
        
        String selectedNiveau = (String) niveauCombo.getSelectedItem();
        if (selectedNiveau == null || selectedNiveau.trim().isEmpty()) {
            showError("Le niveau est obligatoire.");
            return false;
        }
        
        // Validation mot de passe (seulement si renseigné ou mode création)
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        if (!isEditMode && password.isEmpty()) {
            showError("Le mot de passe est obligatoire.");
            return false;
        }
        
        if (!password.isEmpty()) {
            if (password.length() < 6) {
                showError("Le mot de passe doit contenir au moins 6 caractères.");
                return false;
            }
            
            if (!password.equals(confirmPassword)) {
                showError("Les mots de passe ne correspondent pas.");
                return false;
            }
        }
        
        return true;
    }
    
    private boolean isValidEmail(String email) {
        String regex = "^[a-z]+\\.[a-z]+\\.\\d{4}@ihec\\.ucar\\.tn";
        return email.toLowerCase().matches(regex);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this,
            message,
            "Erreur de validation",
            JOptionPane.ERROR_MESSAGE);
    }
    
    public boolean isSuccess() {
        return success;
    }
}
