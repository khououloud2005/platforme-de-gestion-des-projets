package ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import models.User;
import services.AuthService;

/**
 * Page de connexion de l'application
 * Accepte: nom d'utilisateur OU email UCAR (prenom.nom.annee@ihec.ucar.tn)
 */
public class LoginPage extends JFrame {
    private AuthService authService;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton backButton;
    private JLabel errorLabel;
    
    // Palette de couleurs moderne harmonisée avec SignUpPage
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
    
    public LoginPage() {
        authService = AuthService.getInstance();
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Connexion - Plateforme de Gestion des Projets Universitaires");
        setSize(650, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Permettre le redimensionnement et le plein écran
        setResizable(true);
        setMinimumSize(new Dimension(550, 700));
        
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
        
        // Panel central avec GridBagLayout pour centrage parfait
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JPanel loginCard = createLoginCard();
        centerWrapper.add(loginCard, gbc);
        
        // Ajouter le JScrollPane pour le défilement avec molette
        JScrollPane scrollPane = new JScrollPane(centerWrapper);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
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
    
    private JPanel createLoginCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 2),
            BorderFactory.createEmptyBorder(45, 45, 45, 45)
        ));
        card.setPreferredSize(new Dimension(520, 620));
        card.setMaximumSize(new Dimension(520, 620));
        
        // Titre
        JLabel titleLabel = new JLabel("Bienvenue");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 38));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Sous-titre
        JLabel subtitleLabel = new JLabel("Plateforme de Gestion des Projets");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Espacement
        card.add(Box.createVerticalStrut(30));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(subtitleLabel);
        card.add(Box.createVerticalStrut(50));
        
        // Formulaire - Conteneur centré
        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBackground(CARD_COLOR);
        formContainer.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Champ username/email
        JLabel usernameLabel = new JLabel("Nom d'utilisateur ou Email UCAR");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        usernameLabel.setForeground(TEXT_PRIMARY);
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        usernameField = new JTextField();
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        usernameField.setPreferredSize(new Dimension(420, 50));
        usernameField.setMaximumSize(new Dimension(420, 50));
        usernameField.setBackground(new Color(51, 65, 85));
        usernameField.setForeground(TEXT_PRIMARY);
        usernameField.setCaretColor(PRIMARY_COLOR);
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 2),
            BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Effet focus
        usernameField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                usernameField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                    BorderFactory.createEmptyBorder(12, 18, 12, 18)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                usernameField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 2),
                    BorderFactory.createEmptyBorder(12, 18, 12, 18)
                ));
            }
        });
        
        formContainer.add(usernameLabel);
        formContainer.add(Box.createVerticalStrut(10));
        formContainer.add(usernameField);
        
        // Info sur le format email
        JLabel emailHintLabel = new JLabel("Ex: Eya.Mokni.2023@ihec.ucar.tn");
        emailHintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        emailHintLabel.setForeground(TEXT_SECONDARY);
        emailHintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formContainer.add(Box.createVerticalStrut(5));
        formContainer.add(emailHintLabel);
        formContainer.add(Box.createVerticalStrut(20));
        
        // Champ password avec checkbox "Afficher" comme dans SignUpPage
        JLabel passwordLabel = new JLabel("Mot de passe");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passwordLabel.setForeground(TEXT_PRIMARY);
        passwordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Panel pour contenir le champ et le checkbox "Afficher"
        JPanel passwordPanel = new JPanel();
        passwordPanel.setLayout(new BorderLayout());
        passwordPanel.setBackground(new Color(51, 65, 85));
        passwordPanel.setPreferredSize(new Dimension(420, 50));
        passwordPanel.setMaximumSize(new Dimension(420, 50));
        passwordPanel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
        passwordPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        passwordField.setBackground(new Color(51, 65, 85));
        passwordField.setForeground(TEXT_PRIMARY);
        passwordField.setCaretColor(PRIMARY_COLOR);
        passwordField.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        
        JCheckBox showPassword = new JCheckBox("Afficher");
        showPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPassword.setForeground(TEXT_SECONDARY);
        showPassword.setBackground(new Color(51, 65, 85));
        showPassword.setFocusPainted(false);
        showPassword.setBorderPainted(false);
        showPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        showPassword.addActionListener(e -> {
            passwordField.setEchoChar(showPassword.isSelected() ? (char) 0 : '•');
        });
        
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        passwordPanel.add(showPassword, BorderLayout.EAST);
        
        // Effet focus pour le panel password
        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                passwordPanel.setBorder(BorderFactory.createLineBorder(PRIMARY_COLOR, 2));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                passwordPanel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
            }
        });
        
        // Ajouter listener pour Enter
        passwordField.addActionListener(e -> performLogin());
        
        formContainer.add(passwordLabel);
        formContainer.add(Box.createVerticalStrut(10));
        formContainer.add(passwordPanel);
        formContainer.add(Box.createVerticalStrut(10));
        
        // Message d'erreur
        errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        errorLabel.setForeground(DANGER_COLOR);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formContainer.add(errorLabel);
        formContainer.add(Box.createVerticalStrut(25));
        
        // Bouton de connexion avec dégradé
        loginButton = new JButton("Se connecter") {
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
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setContentAreaFilled(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setPreferredSize(new Dimension(420, 52));
        loginButton.setMaximumSize(new Dimension(420, 52));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        loginButton.addActionListener(e -> performLogin());
        
        // Effet hover
        loginButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                loginButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
            }
        });
        
        formContainer.add(loginButton);
        formContainer.add(Box.createVerticalStrut(15));
        
        // Bouton Retour à l'accueil
        backButton = new JButton("Retour à l'accueil");
        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        backButton.setBackground(new Color(51, 65, 85));
        backButton.setForeground(TEXT_SECONDARY);
        backButton.setFocusPainted(false);
        backButton.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setPreferredSize(new Dimension(420, 48));
        backButton.setMaximumSize(new Dimension(420, 48));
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
        
        formContainer.add(backButton);
        
        card.add(formContainer);
        
        return card;
    }
    
    private void performLogin() {
        System.out.println("=== DEBUT performLogin ===");
        String usernameOrEmail = usernameField.getText().trim().toLowerCase();
        String password = new String(passwordField.getPassword());
        System.out.println("Username/Email: " + usernameOrEmail);
        
        // Validation
        if (usernameOrEmail.isEmpty()) {
            showError("Veuillez entrer votre nom d'utilisateur ou email");
            return;
        }
        
        if (password.isEmpty()) {
            showError("Veuillez entrer votre mot de passe");
            return;
        }
        
        // Déterminer si c'est un email UCAR ou un nom d'utilisateur
        String loginIdentifier = usernameOrEmail;
        boolean isEmail = isUcarEmail(usernameOrEmail);
        
        // Si c'est un email UCAR, on tente de se connecter avec l'email
        // Sinon, on utilise directement le nom d'utilisateur
        User user = null;
        
        if (isEmail) {
            // Tentative de connexion avec l'email
            user = authService.loginWithEmail(usernameOrEmail, password);
        } else {
            // Tentative de connexion avec le nom d'utilisateur
            user = authService.login(loginIdentifier, password);
        }
        
        if (user == null) {
            showError("Identifiants incorrects");
            passwordField.setText("");
            return;
        }
        
        // Connexion réussie
        errorLabel.setText(" ");
        
        // Ouvrir le dashboard approprié selon le rôle
        openDashboard(user);
    }
    
    /**
     * Vérifie si le texte est un email UCAR valide
     * Format: prenom.nom.annee@ihec.ucar.tn
     */
    private boolean isUcarEmail(String text) {
        return text.matches("^[a-z]+\\.[a-z]+\\.\\d{4}@ihec\\.ucar\\.tn$");
    }
    
    private void openDashboard(User user) {
        // Fermer la page de connexion
        dispose();
        
        // Ouvrir le dashboard approprié
        SwingUtilities.invokeLater(() -> {
            if (user.getRole() == User.UserRole.ADMIN) {
                AdminDashboard adminDashboard = new AdminDashboard();
                adminDashboard.setVisible(true);
            } else {
                // Pour étudiants et professeurs
                UserDashboard userDashboard = new UserDashboard(user);
                userDashboard.setVisible(true);
            }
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
    
    private void showError(String message) {
        errorLabel.setText(message);
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            LoginPage loginPage = new LoginPage();
            loginPage.setVisible(true);
        });
    }
}