package ui;

import models.User;
import models.User.UserRole;
import services.AdminService;
import services.AuthService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.regex.Pattern;

/**
 * Page d'inscription pour créer un nouveau compte utilisateur
 * - Support du défilement avec la molette
 * - Mode plein écran disponible
 * - Interface modernisée avec couleurs vibrantes
 * - Validation stricte du format email: prenom.nom.annee@ihec.ucar.tn
 */
public class SignUpPage extends JFrame {
    private AdminService adminService;
    private AuthService authService;
    
    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JComboBox<String> departmentComboBox;
    private JComboBox<String> roleComboBox;
    private JComboBox<String> niveauComboBox;
    private JButton signUpButton;
    private JButton backButton;
    private JLabel errorLabel;
    
    // Palette de couleurs moderne harmonisée avec LoginPage
    private final Color PRIMARY_COLOR = new Color(59, 130, 246); // Bleu moderne
    private final Color PRIMARY_HOVER = new Color(37, 99, 235); // Bleu foncé au survol
    private final Color SECONDARY_COLOR = new Color(168, 85, 247); // Violet
    private final Color ACCENT_COLOR = new Color(236, 72, 153); // Rose
    private final Color SUCCESS_COLOR = new Color(34, 197, 94); // Vert
    private final Color DANGER_COLOR = new Color(239, 68, 68); // Rouge
    private final Color WARNING_COLOR = new Color(245, 158, 11); // Ambre
    private final Color BACKGROUND_COLOR = new Color(15, 23, 42); // Bleu nuit
    private final Color CARD_COLOR = new Color(30, 41, 59); // Gris ardoise foncé
    private final Color TEXT_PRIMARY = new Color(248, 250, 252); // Blanc cassé
    private final Color TEXT_SECONDARY = new Color(148, 163, 184); // Gris clair
    private final Color BORDER_COLOR = new Color(51, 65, 85); // Bordure gris foncé
    
    public SignUpPage() {
        adminService = AdminService.getInstance();
        authService = AuthService.getInstance();
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Inscription - Plateforme Universitaire");
        setSize(650, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Permettre le redimensionnement et le plein écran
        setResizable(true);
        setMinimumSize(new Dimension(550, 800));
        
        // Ajouter raccourci clavier pour le plein écran (F11)
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_F11) {
                    toggleFullScreen();
                }
            }
        });
        
        // Panel principal avec fond dégradé
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Dégradé diagonal
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, BACKGROUND_COLOR, w, h, new Color(30, 41, 59));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        mainPanel.setBackground(BACKGROUND_COLOR);
        
        // Panel central avec scrollbar pour défilement
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        
        JPanel signUpCard = createSignUpCard();
        centerPanel.add(signUpCard);
        
        // Ajouter le JScrollPane pour le défilement avec molette
        JScrollPane scrollPane = new JScrollPane(centerPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // Vitesse de défilement
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        
        // Style de la scrollbar
        scrollPane.getVerticalScrollBar().setBackground(CARD_COLOR);
        scrollPane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = PRIMARY_COLOR;
                this.trackColor = BORDER_COLOR;
            }
            
            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }
            
            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }
            
            private JButton createZeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                return button;
            }
        });
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void toggleFullScreen() {
        GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        
        if (device.getFullScreenWindow() == this) {
            // Quitter le plein écran
            device.setFullScreenWindow(null);
            setExtendedState(JFrame.NORMAL);
        } else {
            // Activer le plein écran
            dispose();
            setUndecorated(true);
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            device.setFullScreenWindow(this);
            setVisible(true);
        }
    }
    
    private JPanel createSignUpCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 2),
            BorderFactory.createEmptyBorder(45, 45, 45, 45)
        ));
        card.setPreferredSize(new Dimension(520, 1250));
        
        // En-tête
        JPanel headerPanel = createHeaderPanel();
        headerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(headerPanel);
        card.add(Box.createVerticalStrut(35));
        
        // Formulaire
        JPanel formPanel = createFormPanel();
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(formPanel);
        
        card.add(Box.createVerticalStrut(20));
        
        // Message d'erreur
        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        errorLabel.setForeground(DANGER_COLOR);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(errorLabel);
        
        card.add(Box.createVerticalStrut(25));
        
        // Lien vers la connexion
        JPanel loginLinkPanel = createLoginLinkPanel();
        loginLinkPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(loginLinkPanel);
        
        card.add(Box.createVerticalStrut(20));
        
        // Boutons (déplacés après le lien de connexion)
        JPanel buttonsPanel = createButtonsPanel();
        buttonsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(buttonsPanel);
        
        card.add(Box.createVerticalStrut(25));
        
        return card;
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_COLOR);
        
        // Icône avec effet lumineux (sans emoji)
        JLabel iconLabel = new JLabel("") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Effet de lueur
                int size = 70;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                
                RadialGradientPaint gradient = new RadialGradientPaint(
                    getWidth() / 2f, getHeight() / 2f, size / 2f,
                    new float[]{0.0f, 1.0f},
                    new Color[]{new Color(168, 85, 247, 100), new Color(168, 85, 247, 0)}
                );
                g2d.setPaint(gradient);
                g2d.fillOval(x, y, size, size);
                
                // Dessiner un rectangle arrondi au centre (représente un document)
                g2d.setColor(SECONDARY_COLOR);
                g2d.setStroke(new BasicStroke(3));
                g2d.drawRoundRect(x + 15, y + 12, size - 30, size - 24, 8, 8);
                
                super.paintComponent(g);
            }
        };
        iconLabel.setPreferredSize(new Dimension(80, 80));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Titre
        JLabel titleLabel = new JLabel("Créer un compte");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Sous-titre coloré
        JLabel subtitleLabel = new JLabel("Rejoignez la communauté universitaire");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        panel.add(iconLabel);
        panel.add(Box.createVerticalStrut(18));
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(subtitleLabel);
        
        return panel;
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_COLOR);
        panel.setMaximumSize(new Dimension(420, 900));

        // Prénom
        firstNameField = createFormField(panel, "Prénom");
        panel.add(Box.createVerticalStrut(18));

        // Nom
        lastNameField = createFormField(panel, "Nom");
        panel.add(Box.createVerticalStrut(18));

        // Nom d'utilisateur
        usernameField = createFormField(panel, "Nom d'utilisateur");
        panel.add(Box.createVerticalStrut(18));
        
        // Email avec tooltip explicatif
        JLabel emailLabel = new JLabel("Adresse email UCAR");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        emailLabel.setForeground(TEXT_PRIMARY);
        emailLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        emailField = new JTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        emailField.setPreferredSize(new Dimension(420, 50));
        emailField.setMaximumSize(new Dimension(420, 50));
        emailField.setBackground(new Color(51, 65, 85));
        emailField.setForeground(TEXT_PRIMARY);
        emailField.setCaretColor(PRIMARY_COLOR);
        emailField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 2),
            BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));
        emailField.setToolTipText("Format requis: prenom.nom.annee@ihec.ucar.tn");
        
        // Effet focus
        emailField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                emailField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                    BorderFactory.createEmptyBorder(12, 18, 12, 18)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                emailField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 2),
                    BorderFactory.createEmptyBorder(12, 18, 12, 18)
                ));
                // Validation en temps réel
                validateEmailFormat();
            }
        });
        
        // Label d'exemple pour l'email
        JLabel emailExampleLabel = new JLabel("Exemple: jean.dupont.2023@ihec.ucar.tn");
        emailExampleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        emailExampleLabel.setForeground(TEXT_SECONDARY);
        emailExampleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        panel.add(emailLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(emailField);
        panel.add(Box.createVerticalStrut(5));
        panel.add(emailExampleLabel);
        panel.add(Box.createVerticalStrut(18));

        // Niveau
        JLabel niveauLabel = new JLabel("Niveau");
        niveauLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        niveauLabel.setForeground(TEXT_PRIMARY);
        niveauLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        String[] niveau = {"1","2","3"};
        niveauComboBox = new JComboBox<>(niveau);
        niveauComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        niveauComboBox.setPreferredSize(new Dimension(420, 50));
        niveauComboBox.setMaximumSize(new Dimension(420, 50));
        niveauComboBox.setBackground(Color.WHITE);
        niveauComboBox.setForeground(Color.BLACK);
        niveauComboBox.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));

        niveauComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setForeground(Color.BLACK);
                if (isSelected) {
                    setBackground(PRIMARY_COLOR);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(Color.BLACK);
                }
                return this;
            }
        });
        panel.add(niveauLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(niveauComboBox);
        panel.add(Box.createVerticalStrut(18));

        // Département
        JLabel departmentLabel = new JLabel("Département");
        departmentLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        departmentLabel.setForeground(TEXT_PRIMARY);
        departmentLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        String[] departments = {"Business Intelligence", "Science de gestion","Comptabilité","Finance","Marketing","Management"};
        departmentComboBox = new JComboBox<>(departments);
        departmentComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        departmentComboBox.setPreferredSize(new Dimension(420, 50));
        departmentComboBox.setMaximumSize(new Dimension(420, 50));
        departmentComboBox.setBackground(Color.WHITE);
        departmentComboBox.setForeground(Color.BLACK);
        departmentComboBox.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));

        departmentComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setForeground(Color.BLACK);
                if (isSelected) {
                    setBackground(PRIMARY_COLOR);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(Color.BLACK);
                }
                return this;
            }
        });
        panel.add(departmentLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(departmentComboBox);
        panel.add(Box.createVerticalStrut(18));

        // Rôle
        JLabel roleLabel = new JLabel("Rôle");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        roleLabel.setForeground(TEXT_PRIMARY);
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        String[] roles = {"Étudiant", "Professeur"};
        roleComboBox = new JComboBox<>(roles);
        roleComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        roleComboBox.setPreferredSize(new Dimension(420, 50));
        roleComboBox.setMaximumSize(new Dimension(420, 50));
        roleComboBox.setBackground(Color.WHITE);
        roleComboBox.setForeground(Color.BLACK);
        roleComboBox.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));

        roleComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setForeground(Color.BLACK);
                if (isSelected) {
                    setBackground(PRIMARY_COLOR);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(Color.BLACK);
                }
                return this;
            }
        });

        panel.add(roleLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(roleComboBox);
        panel.add(Box.createVerticalStrut(18));
        
        // Mot de passe
        passwordField = createPasswordField(panel, "Mot de passe");
        panel.add(Box.createVerticalStrut(18));

        // Confirmer mot de passe
        confirmPasswordField = createPasswordField(panel, "Confirmer le mot de passe");
        
        return panel;
    }
    
    private JTextField createFormField(JPanel parent, String labelText) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT_PRIMARY);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setPreferredSize(new Dimension(420, 50));
        field.setMaximumSize(new Dimension(420, 50));
        field.setBackground(new Color(51, 65, 85));
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(PRIMARY_COLOR);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 2),
            BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));
        
        // Effet focus
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                    BorderFactory.createEmptyBorder(12, 18, 12, 18)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 2),
                    BorderFactory.createEmptyBorder(12, 18, 12, 18)
                ));
            }
        });
        
        parent.add(label);
        parent.add(Box.createVerticalStrut(10));
        parent.add(field);
        
        return field;
    }
    
    private JPasswordField createPasswordField(JPanel parent, String labelText) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT_PRIMARY);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Panel pour contenir le champ et le bouton "Afficher"
        JPanel fieldPanel = new JPanel();
        fieldPanel.setLayout(new BorderLayout());
        fieldPanel.setBackground(new Color(51, 65, 85));
        fieldPanel.setPreferredSize(new Dimension(420, 50));
        fieldPanel.setMaximumSize(new Dimension(420, 50));
        fieldPanel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
        
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBackground(new Color(51, 65, 85));
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(PRIMARY_COLOR);
        field.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        
        JCheckBox showPassword = new JCheckBox("Afficher");
        showPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPassword.setForeground(TEXT_SECONDARY);
        showPassword.setBackground(new Color(51, 65, 85));
        showPassword.setFocusPainted(false);
        showPassword.setBorderPainted(false);
        showPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        showPassword.addActionListener(e -> {
            field.setEchoChar(showPassword.isSelected() ? (char) 0 : '•');
        });
        
        fieldPanel.add(field, BorderLayout.CENTER);
        fieldPanel.add(showPassword, BorderLayout.EAST);
        
        // Effet focus
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                fieldPanel.setBorder(BorderFactory.createLineBorder(PRIMARY_COLOR, 2));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                fieldPanel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
            }
        });
        
        parent.add(label);
        parent.add(Box.createVerticalStrut(10));
        parent.add(fieldPanel);
        
        return field;
    }
    
    private JPanel createButtonsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_COLOR);
        panel.setMaximumSize(new Dimension(420, 120));
        
        // Bouton S'inscrire avec dégradé
        signUpButton = new JButton("Créer mon compte") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, SECONDARY_COLOR,
                    getWidth(), 0, ACCENT_COLOR
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                g2d.setColor(getForeground());
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(getText(), x, y);
            }
        };
        signUpButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        signUpButton.setForeground(Color.WHITE);
        signUpButton.setFocusPainted(false);
        signUpButton.setBorderPainted(false);
        signUpButton.setContentAreaFilled(false);
        signUpButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signUpButton.setPreferredSize(new Dimension(420, 50));
        signUpButton.setMaximumSize(new Dimension(420, 50));
        signUpButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        signUpButton.addActionListener(e -> performSignUp());
        
        // Effet hover
        signUpButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                signUpButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                signUpButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
            }
        });
        
        // Bouton Retour
        backButton = new JButton("Retour à l'accueil");
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        backButton.setBackground(new Color(51, 65, 85));
        backButton.setForeground(TEXT_SECONDARY);
        backButton.setFocusPainted(false);
        backButton.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setPreferredSize(new Dimension(420, 45));
        backButton.setMaximumSize(new Dimension(420, 45));
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        backButton.addActionListener(e -> goBackToWelcome());
        
        backButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                backButton.setForeground(PRIMARY_COLOR);
                backButton.setBorder(BorderFactory.createLineBorder(PRIMARY_COLOR, 2));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                backButton.setForeground(TEXT_SECONDARY);
                backButton.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
            }
        });
        
        panel.add(signUpButton);
        panel.add(Box.createVerticalStrut(12));
        panel.add(backButton);
        
        return panel;
    }
    
    private JPanel createLoginLinkPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        panel.setBackground(CARD_COLOR);
        panel.setMaximumSize(new Dimension(420, 35));
        
        JLabel textLabel = new JLabel("Vous avez déjà un compte ?");
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textLabel.setForeground(TEXT_SECONDARY);
        
        JLabel linkLabel = new JLabel("Se connecter");
        linkLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        linkLabel.setForeground(PRIMARY_COLOR);
        linkLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        linkLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                goToLogin();
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                linkLabel.setForeground(ACCENT_COLOR);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                linkLabel.setForeground(PRIMARY_COLOR);
            }
        });
        
        panel.add(textLabel);
        panel.add(linkLabel);
        
        return panel;
    }
    
    /**
     * Validation en temps réel du format email
     */
    private void validateEmailFormat() {
        String email = emailField.getText().trim().toLowerCase();
        
        if (email.isEmpty()) {
            return; // Ne pas valider si le champ est vide
        }
        
        if (!isValidEmail(email)) {
            emailField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DANGER_COLOR, 2),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
            ));
        } else {
            emailField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SUCCESS_COLOR, 2),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
            ));
        }
    }
    
    private void performSignUp() {
        // Récupérer les valeurs des champs
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase(); // Convertir en minuscules
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String selectedRole = (String) roleComboBox.getSelectedItem();
        String selectedDepartment = (String) departmentComboBox.getSelectedItem();
        String selectedNiveau = (String) niveauComboBox.getSelectedItem();

        // Validation des champs
        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || 
            email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }
        
        // Validation du prénom et nom (pas de chiffres ou caractères spéciaux)
        if (!firstName.matches("[a-zA-ZÀ-ÿ\\s-]+")) {
            showError("Le prénom ne doit contenir que des lettres");
            return;
        }
        
        if (!lastName.matches("[a-zA-ZÀ-ÿ\\s-]+")) {
            showError("Le nom ne doit contenir que des lettres");
            return;
        }
        
        // Validation du nom d'utilisateur
        if (username.length() < 3) {
            showError("Le nom d'utilisateur doit contenir au moins 3 caractères");
            return;
        }
        
        // Validation de l'email avec format spécifique
        if (!isValidEmail(email)) {
            showError("Format email invalide. Utilisez: prenom.nom.annee@ihec.ucar.tn");
            return;
        }
        
        // Vérification supplémentaire: l'email doit correspondre au prénom et nom
        if (!validateEmailMatchesName(email, firstName, lastName)) {
            showError("L'email doit commencer par votre prénom et nom (ex: " + 
                     firstName.toLowerCase() + "." + lastName.toLowerCase() + ".XXXX@ihec.ucar.tn)");
            return;
        }
        
        // Validation du mot de passe
        if (password.length() < 6) {
            showError("Le mot de passe doit contenir au moins 6 caractères");
            return;
        }
        
        // Vérifier que les mots de passe correspondent
        if (!password.equals(confirmPassword)) {
            showError("Les mots de passe ne correspondent pas");
            confirmPasswordField.setText("");
            return;
        }
        
        // Créer le nouvel utilisateur
        User newUser = new User();
        newUser.setFirstName(firstName);
        newUser.setLastName(lastName);
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setPassword(password);
        newUser.setDepartment(selectedDepartment);  // ← CORRECTION : Enregistrer le département
        
        // Déterminer le rôle
        if (selectedRole.contains("Professeur")) {
            newUser.setRole(UserRole.PROFESSOR);
            newUser.setNiveau("Professeur");  // ✅ NOUVEAU CODE
        } else {
            newUser.setNiveau(selectedNiveau);
            newUser.setRole(UserRole.STUDENT);
        }
        
        // Ajouter l'utilisateur via le service
        boolean success = adminService.addUser(newUser);
        
        if (!success) {
            showError("Ce nom d'utilisateur ou email existe déjà");
            return;
        }
        
        // Inscription réussie
        showSuccess("Compte créé avec succès !");
        
        // Rediriger vers la page de connexion après 1.5 secondes
        Timer timer = new Timer(1500, e -> goToLogin());
        timer.setRepeats(false);
        timer.start();
    }
    
    /**
     * Valide le format de l'email selon le pattern: prenom.nom.annee@ihec.ucar.tn
     * @param email L'adresse email à valider
     * @return true si le format est correct, false sinon
     */
    private boolean isValidEmail(String email) {
        // Format requis: prenom.nom.annee@ihec.ucar.tn
        // - prenom: lettres uniquement (a-z)
        // - nom: lettres uniquement (a-z)
        // - annee: 4 chiffres (ex: 2023)
        // - domaine: @ihec.ucar.tn
        String emailRegex = "^[a-z]+\\.[a-z]+\\.\\d{4}@ihec\\.ucar\\.tn$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }
    
    /**
     * Vérifie que l'email correspond au prénom et nom saisis
     * @param email L'adresse email complète
     * @param firstName Le prénom saisi
     * @param lastName Le nom saisi
     * @return true si l'email correspond au prénom et nom
     */
    private boolean validateEmailMatchesName(String email, String firstName, String lastName) {
        // Extraire la partie locale de l'email (avant @)
        String[] emailParts = email.split("@");
        if (emailParts.length != 2) {
            return false;
        }
        
        String localPart = emailParts[0];
        String[] parts = localPart.split("\\.");
        
        if (parts.length != 3) {
            return false;
        }
        
        // Vérifier que le prénom et le nom correspondent (insensible à la casse)
        String emailFirstName = parts[0].toLowerCase();
        String emailLastName = parts[1].toLowerCase();
        
        // Enlever les accents et espaces pour la comparaison
        String normalizedFirstName = removeAccents(firstName.toLowerCase().replaceAll("\\s+", ""));
        String normalizedLastName = removeAccents(lastName.toLowerCase().replaceAll("\\s+", ""));
        
        return emailFirstName.equals(normalizedFirstName) && 
               emailLastName.equals(normalizedLastName);
    }
    
    /**
     * Retire les accents d'une chaîne de caractères
     * @param str La chaîne à traiter
     * @return La chaîne sans accents
     */
    private String removeAccents(String str) {
        String normalized = java.text.Normalizer.normalize(str, java.text.Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }
    
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setForeground(DANGER_COLOR);
    }
    
    private void showSuccess(String message) {
        errorLabel.setText(message);
        errorLabel.setForeground(SUCCESS_COLOR);
    }
    
    private void goToLogin() {
        // Quitter le plein écran si actif
        GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        if (device.getFullScreenWindow() == this) {
            device.setFullScreenWindow(null);
        }
        
        dispose();
        SwingUtilities.invokeLater(() -> {
            LoginPage loginPage = new LoginPage();
            loginPage.setVisible(true);
        });
    }
    
    private void goBackToWelcome() {
        // Quitter le plein écran si actif
        GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        if (device.getFullScreenWindow() == this) {
            device.setFullScreenWindow(null);
        }
        
        dispose();
        SwingUtilities.invokeLater(() -> {
            WelcomePage welcomePage = new WelcomePage();
            welcomePage.setVisible(true);
        });
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            SignUpPage signUpPage = new SignUpPage();
            signUpPage.setVisible(true);
        });
    }
}