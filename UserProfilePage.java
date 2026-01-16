package ui;

import models.User;
import services.UserService;
import services.AuthService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

/**
 * Page de profil utilisateur
 * Permet à l'utilisateur de voir et modifier ses informations personnelles
 */
public class UserProfilePage extends JDialog {
    
    private User currentUser;
    private UserService userService;
    private AuthService authService;
    
    // Composants pour les informations personnelles
    private JTextField usernameField;
    private JTextField emailField;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField departmentField;
    private JTextField niveauField;
    
    // Composants pour le changement de mot de passe
    private JPasswordField currentPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    
    // Photo de profil
    private JLabel photoLabel;
    private String selectedPhotoPath;
    private static final int PHOTO_SIZE = 150;
    
    public UserProfilePage(Frame parent, User user) {
        super(parent, "Mon Profil", true);
        this.currentUser = user;
        this.userService = UserService.getInstance();
        this.authService = AuthService.getInstance();
        this.selectedPhotoPath = user.getProfilePicture();
        
        initComponents();
        loadUserData();
        
        setSize(800, 700);
        setLocationRelativeTo(parent);
        setResizable(false);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // Panel principal avec scroll
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);
        
        // Titre
        JLabel titleLabel = new JLabel("Mon Profil");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Section Photo de profil
        mainPanel.add(createPhotoPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Section Informations personnelles
        mainPanel.add(createPersonalInfoPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Section Changement de mot de passe
        mainPanel.add(createPasswordPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Boutons d'action
        mainPanel.add(createButtonPanel());
        
        // Scroll pane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        add(scrollPane, BorderLayout.CENTER);
    }
    
    /**
     * Créer le panel de la photo de profil
     */
    private JPanel createPhotoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Photo de profil",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14)
        ));
        panel.setMaximumSize(new Dimension(750, 250));
        
        // Label pour afficher la photo
        photoLabel = new JLabel();
        photoLabel.setPreferredSize(new Dimension(PHOTO_SIZE, PHOTO_SIZE));
        photoLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        photoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Charger la photo par défaut
        loadProfilePhoto();
        
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(photoLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Boutons pour gérer la photo
        JPanel photoButtonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        photoButtonsPanel.setBackground(Color.WHITE);
        
        JButton uploadButton = new JButton("Choisir une photo");
        uploadButton.setFont(new Font("Arial", Font.PLAIN, 12));
        uploadButton.addActionListener(e -> chooseProfilePhoto());
        
        JButton removeButton = new JButton("🗑️ Supprimer");
        removeButton.setFont(new Font("Arial", Font.PLAIN, 12));
        removeButton.addActionListener(e -> removeProfilePhoto());
        
        photoButtonsPanel.add(uploadButton);
        photoButtonsPanel.add(removeButton);
        
        panel.add(photoButtonsPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        return panel;
    }
    
    /**
     * Créer le panel des informations personnelles
     */
    private JPanel createPersonalInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Informations personnelles",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14)
        ));
        panel.setMaximumSize(new Dimension(750, 300));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);
        
        // Username (non modifiable)
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Nom d'utilisateur:"), gbc);
        
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        usernameField.setEnabled(false);
        usernameField.setBackground(new Color(240, 240, 240));
        panel.add(usernameField, gbc);
        
        // Email (non modifiable)
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Email:"), gbc);
        
        gbc.gridx = 1;
        emailField = new JTextField(20);
        emailField.setEnabled(false);
        emailField.setBackground(new Color(240, 240, 240));
        panel.add(emailField, gbc);
        
        // Prénom
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Prénom:"), gbc);
        
        gbc.gridx = 1;
        firstNameField = new JTextField(20);
        panel.add(firstNameField, gbc);
        
        // Nom
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Nom:"), gbc);
        
        gbc.gridx = 1;
        lastNameField = new JTextField(20);
        panel.add(lastNameField, gbc);
        
        // Département
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Département:"), gbc);
        
        gbc.gridx = 1;
        departmentField = new JTextField(20);
        panel.add(departmentField, gbc);
        
        // Niveau
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(new JLabel("Niveau:"), gbc);
        
        gbc.gridx = 1;
        niveauField = new JTextField(20);
        panel.add(niveauField, gbc);
        
        return panel;
    }
    
    /**
     * Créer le panel de changement de mot de passe
     */
    private JPanel createPasswordPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Changer le mot de passe",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14)
        ));
        panel.setMaximumSize(new Dimension(750, 200));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);
        
        // Mot de passe actuel
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Mot de passe actuel:"), gbc);
        
        gbc.gridx = 1;
        currentPasswordField = new JPasswordField(20);
        panel.add(currentPasswordField, gbc);
        
        // Nouveau mot de passe
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Nouveau mot de passe:"), gbc);
        
        gbc.gridx = 1;
        newPasswordField = new JPasswordField(20);
        panel.add(newPasswordField, gbc);
        
        // Confirmer nouveau mot de passe
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Confirmer:"), gbc);
        
        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField(20);
        panel.add(confirmPasswordField, gbc);
        
        // Note
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JLabel noteLabel = new JLabel("⚠️ Laissez vide si vous ne souhaitez pas changer le mot de passe");
        noteLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        noteLabel.setForeground(Color.GRAY);
        panel.add(noteLabel, gbc);
        
        return panel;
    }
    
    /**
     * Créer le panel des boutons
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panel.setBackground(Color.WHITE);
        panel.setMaximumSize(new Dimension(750, 60));
        
        // Bouton Enregistrer
        JButton saveButton = new JButton("Enregistrer les modifications");
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.setBackground(new Color(76, 175, 80));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false); // enlève le contour bleu
        saveButton.setBorderPainted(false); // enlève la bordure par défaut
        saveButton.setFocusPainted(false);
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveButton.addActionListener(e -> saveChanges());
        
        // Bouton Annuler
        JButton cancelButton = new JButton("Annuler");
        cancelButton.setFont(new Font("Arial", Font.PLAIN, 14));
        cancelButton.setBackground(new Color(220, 53, 69)); // rouge moderne
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false); // enlève le contour bleu
        cancelButton.setBorderPainted(false); // enlève la bordure par défaut
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelButton.addActionListener(e -> dispose());
        
        panel.add(saveButton);
        panel.add(cancelButton);
        
        return panel;
    }
    
    /**
     * Charger les données de l'utilisateur
     */
    private void loadUserData() {
        usernameField.setText(currentUser.getUsername());
        emailField.setText(currentUser.getEmail());
        firstNameField.setText(currentUser.getFirstName() != null ? currentUser.getFirstName() : "");
        lastNameField.setText(currentUser.getLastName() != null ? currentUser.getLastName() : "");
        departmentField.setText(currentUser.getDepartment() != null ? currentUser.getDepartment() : "");
        niveauField.setText(currentUser.getNiveau() != null ? currentUser.getNiveau() : "");
    }
    
    /**
     * Charger et afficher la photo de profil
     */
    private void loadProfilePhoto() {
        if (selectedPhotoPath != null && !selectedPhotoPath.isEmpty()) {
            try {
                File photoFile = new File(selectedPhotoPath);
                if (photoFile.exists()) {
                    BufferedImage img = ImageIO.read(photoFile);
                    Image scaledImg = img.getScaledInstance(PHOTO_SIZE, PHOTO_SIZE, Image.SCALE_SMOOTH);
                    photoLabel.setIcon(new ImageIcon(scaledImg));
                    return;
                }
            } catch (Exception e) {
                System.err.println("Erreur lors du chargement de la photo: " + e.getMessage());
            }
        }
        
        // Photo par défaut
        photoLabel.setIcon(null);
        photoLabel.setText("👤");
        photoLabel.setFont(new Font("Arial", Font.PLAIN, 80));
    }
    
    /**
     * Choisir une nouvelle photo de profil
     */
    private void chooseProfilePhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Choisir une photo de profil");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                if (f.isDirectory()) return true;
                String name = f.getName().toLowerCase();
                return name.endsWith(".jpg") || name.endsWith(".jpeg") || 
                       name.endsWith(".png") || name.endsWith(".gif");
            }
            
            @Override
            public String getDescription() {
                return "Images (*.jpg, *.jpeg, *.png, *.gif)";
            }
        });
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            
            // Vérifier la taille du fichier (max 5 MB)
            if (selectedFile.length() > 5 * 1024 * 1024) {
                JOptionPane.showMessageDialog(this,
                    "La taille du fichier ne doit pas dépasser 5 MB",
                    "Fichier trop volumineux",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Copier l'image dans le dossier du projet
            String projectDir = System.getProperty("user.dir");
            File profilePhotosDir = new File(projectDir, "profile_photos");
            
            // Créer le dossier s'il n'existe pas
            if (!profilePhotosDir.exists()) {
                profilePhotosDir.mkdirs();
            }
            
            // Générer un nom de fichier unique
            String fileName = "user_" + currentUser.getId() + "_" + 
                            System.currentTimeMillis() + 
                            getFileExtension(selectedFile.getName());
            File destFile = new File(profilePhotosDir, fileName);
            
            try {
                // Copier le fichier
                java.nio.file.Files.copy(
                    selectedFile.toPath(),
                    destFile.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );
                
                selectedPhotoPath = destFile.getAbsolutePath();
                loadProfilePhoto();
                
                JOptionPane.showMessageDialog(this,
                    "Photo chargée avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement de la photo: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Supprimer la photo de profil
     */
    private void removeProfilePhoto() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Voulez-vous vraiment supprimer votre photo de profil ?",
            "Confirmation",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            selectedPhotoPath = null;
            loadProfilePhoto();
            JOptionPane.showMessageDialog(this,
                "Photo supprimée",
                "Information",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    /**
     * Obtenir l'extension d'un fichier
     */
    private String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return (dotIndex == -1) ? "" : fileName.substring(dotIndex);
    }
    
    /**
     * Valider les données saisies
     */
    private boolean validateData() {
        // Vérifier le prénom
        if (firstNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Le prénom est obligatoire",
                "Validation",
                JOptionPane.WARNING_MESSAGE);
            firstNameField.requestFocus();
            return false;
        }
        
        // Vérifier le nom
        if (lastNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Le nom est obligatoire",
                "Validation",
                JOptionPane.WARNING_MESSAGE);
            lastNameField.requestFocus();
            return false;
        }
        
        // Si l'utilisateur veut changer le mot de passe
        String currentPassword = new String(currentPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        if (!currentPassword.isEmpty() || !newPassword.isEmpty() || !confirmPassword.isEmpty()) {
            // Vérifier que tous les champs sont remplis
            if (currentPassword.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Veuillez entrer votre mot de passe actuel",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
                currentPasswordField.requestFocus();
                return false;
            }
            
            if (newPassword.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Veuillez entrer un nouveau mot de passe",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
                newPasswordField.requestFocus();
                return false;
            }
            
            // Vérifier la longueur du mot de passe
            if (newPassword.length() < 6) {
                JOptionPane.showMessageDialog(this,
                    "Le mot de passe doit contenir au moins 6 caractères",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
                newPasswordField.requestFocus();
                return false;
            }
            
            // Vérifier que les mots de passe correspondent
            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(this,
                    "Les mots de passe ne correspondent pas",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
                confirmPasswordField.requestFocus();
                return false;
            }
            
            // Vérifier l'ancien mot de passe
            if (!currentPassword.equals(currentUser.getPassword())) {
                JOptionPane.showMessageDialog(this,
                    "Le mot de passe actuel est incorrect",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
                currentPasswordField.requestFocus();
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Enregistrer les modifications
     */
    private void saveChanges() {
        if (!validateData()) {
            return;
        }
        
        // Mettre à jour les informations de l'utilisateur
        currentUser.setFirstName(firstNameField.getText().trim());
        currentUser.setLastName(lastNameField.getText().trim());
        currentUser.setDepartment(departmentField.getText().trim());
        currentUser.setNiveau(niveauField.getText().trim());
        currentUser.setProfilePicture(selectedPhotoPath);
        
        // Changer le mot de passe si demandé
        String newPassword = new String(newPasswordField.getPassword());
        if (!newPassword.isEmpty()) {
            currentUser.setPassword(newPassword);
        }
        
        // Enregistrer dans la base de données
        boolean success = userService.updateProfile(currentUser);
        
        if (success) {
            JOptionPane.showMessageDialog(this,
                "✅ Profil mis à jour avec succès !",
                "Succès",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Réinitialiser les champs de mot de passe
            currentPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");
            
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "❌ Erreur lors de la mise à jour du profil",
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Méthode principale pour tester l'interface
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Créer un utilisateur de test
            User testUser = new User(1, "test.user", "test@ihec.ucar.tn", "password", models.User.UserRole.STUDENT);
            testUser.setFirstName("Test");
            testUser.setLastName("User");
            testUser.setDepartment("Test Department");
            testUser.setNiveau("3ème année");
            
            JFrame frame = new JFrame();
            UserProfilePage dialog = new UserProfilePage(frame, testUser);
            dialog.setVisible(true);
        });
    }
}
