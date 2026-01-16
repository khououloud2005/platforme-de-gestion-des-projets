package ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Page d'accueil de l'application avec logo et options de connexion/inscription
 */
public class WelcomePage extends JFrame {

    // Palette de couleurs harmonisée avec LoginPage
    private final Color PRIMARY_COLOR = new Color(59, 130, 246); // Bleu moderne
    private final Color PRIMARY_HOVER = new Color(37, 99, 235); // Bleu foncé au survol
    private final Color SECONDARY_COLOR = new Color(168, 85, 247); // Violet
    private final Color ACCENT_COLOR = new Color(236, 72, 153); // Rose
    private final Color BACKGROUND_COLOR = new Color(15, 23, 42); // Bleu nuit
    private final Color CARD_COLOR = new Color(30, 41, 59); // Gris ardoise foncé
    private final Color TEXT_PRIMARY = new Color(248, 250, 252); // Blanc cassé
    private final Color TEXT_SECONDARY = new Color(148, 163, 184); // Gris clair
    private final Color BORDER_COLOR = new Color(51, 65, 85); // Bordure gris foncé

    public WelcomePage() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Bienvenue - Plateforme de Gestion des Projets Universitaires");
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

        JPanel welcomeCard = createWelcomeCard();
        centerWrapper.add(welcomeCard, gbc);

        // Ajouter le JScrollPane pour le défilement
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
            device.setFullScreenWindow(null);
            setExtendedState(JFrame.NORMAL);
        } else {
            dispose();
            setUndecorated(true);
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            device.setFullScreenWindow(this);
            setVisible(true);
        }
    }

    private JPanel createWelcomeCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 2),
                BorderFactory.createEmptyBorder(50, 50, 50, 50)
        ));
        card.setPreferredSize(new Dimension(520, 650));
        card.setMaximumSize(new Dimension(520, 650));

//        // Logo de l'application (sans emoji)
//        JPanel logoPanel = createLogoPanel();
//        logoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JFrame frame = new JFrame("Bienvenue - Plateforme");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 400);
        frame.setLocationRelativeTo(null); // centre la fenêtre

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(20, 28, 48)); // couleur de fond
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        // Titre principal
        JLabel titleLabel = new JLabel("Bienvenue");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Sous-titre
        JLabel subtitleLabel = new JLabel("Plateforme de Gestion des Projets");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);


        // Image
        ImageIcon originalIcon = new ImageIcon(getClass().getResource("/ressources/image.png"));
        Image scaledImage = originalIcon.getImage().getScaledInstance(200, 150, Image.SCALE_SMOOTH); // taille souhaitée
        JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        imageLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));


        // Description - bien centrée
        JPanel descriptionPanel = new JPanel();
        descriptionPanel.setBackground(CARD_COLOR);
        descriptionPanel.setLayout(new BoxLayout(descriptionPanel, BoxLayout.Y_AXIS));
        descriptionPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLine1 = new JLabel("Gérez vos projets universitaires");
        descLine1.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        descLine1.setForeground(TEXT_SECONDARY);
        descLine1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLine2 = new JLabel("de manière efficace et collaborative");
        descLine2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        descLine2.setForeground(TEXT_SECONDARY);
        descLine2.setAlignmentX(Component.CENTER_ALIGNMENT);

        descriptionPanel.add(descLine1);
        descriptionPanel.add(Box.createVerticalStrut(5));
        descriptionPanel.add(descLine2);

        // Espacement
        card.add(Box.createVerticalStrut(20));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(subtitleLabel);
        card.add(Box.createVerticalStrut(30));
//        card.add(logoPanel);
        card.add(imageLabel);
        card.add(Box.createVerticalStrut(30));
        card.add(descriptionPanel);
        card.add(Box.createVerticalStrut(40));
        card.add(Box.createVerticalGlue());

        // Panel des boutons
        JPanel buttonsPanel = createButtonsPanel();
        buttonsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(buttonsPanel);

        card.add(Box.createVerticalStrut(12));

        // Footer
        JLabel footerLabel = new JLabel("© 2024 Université - Tous droits réservés");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footerLabel.setForeground(TEXT_SECONDARY);
        footerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(footerLabel);
        
        return card;
    }

    private JPanel createLogoPanel() {
        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(CARD_COLOR);
        logoPanel.setLayout(new GridBagLayout());
        logoPanel.setPreferredSize(new Dimension(140, 140));
        logoPanel.setMaximumSize(new Dimension(140, 140));

        // Icône de diplôme avec effet lumineux
        JPanel diplomaPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;

                // Effet de lueur externe
                RadialGradientPaint outerGlow = new RadialGradientPaint(
                        centerX, centerY, 60,
                        new float[]{0.0f, 1.0f},
                        new Color[]{new Color(168, 85, 247, 80), new Color(168, 85, 247, 0)}
                );
                g2d.setPaint(outerGlow);
                g2d.fillOval(centerX - 70, centerY - 70, 140, 140);

                // Diplôme - Parchemin
                GradientPaint parchmentGradient = new GradientPaint(
                        centerX - 40, centerY - 50, new Color(168, 85, 247),
                        centerX + 40, centerY + 50, new Color(236, 72, 153)
                );
                g2d.setPaint(parchmentGradient);
                g2d.fillRoundRect(centerX - 40, centerY - 50, 80, 100, 8, 8);

                // Détails du diplôme - Lignes horizontales
                g2d.setColor(new Color(255, 255, 255, 150));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawLine(centerX - 30, centerY - 30, centerX + 30, centerY - 30);
                g2d.drawLine(centerX - 30, centerY - 15, centerX + 30, centerY - 15);
                g2d.drawLine(centerX - 30, centerY, centerX + 30, centerY);
                g2d.drawLine(centerX - 25, centerY + 15, centerX + 25, centerY + 15);

                // Ruban/Sceau en bas
                g2d.setColor(new Color(59, 130, 246));
                int[] xPoints = {centerX - 15, centerX, centerX + 15, centerX + 10, centerX, centerX - 10};
                int[] yPoints = {centerY + 30, centerY + 25, centerY + 30, centerY + 45, centerY + 40, centerY + 45};
                g2d.fillPolygon(xPoints, yPoints, 6);

                // Cercle du sceau
                g2d.setColor(new Color(59, 130, 246));
                g2d.fillOval(centerX - 10, centerY + 20, 20, 20);
                g2d.setColor(new Color(255, 255, 255, 200));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawOval(centerX - 8, centerY + 22, 16, 16);

                // Bordure brillante du diplôme
                g2d.setColor(new Color(255, 255, 255, 100));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(centerX - 40, centerY - 50, 80, 100, 8, 8);
            }
        };
        diplomaPanel.setPreferredSize(new Dimension(140, 140));
        diplomaPanel.setOpaque(false);

        logoPanel.add(diplomaPanel);

        return logoPanel;
    }

    private JPanel createButtonsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_COLOR);
        panel.setMaximumSize(new Dimension(420, 200));

        // Bouton Se connecter avec dégradé
        JButton signInButton = new JButton("Se connecter") {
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
        signInButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        signInButton.setForeground(Color.WHITE);
        signInButton.setFocusPainted(false);
        signInButton.setBorderPainted(false);
        signInButton.setContentAreaFilled(false);
        signInButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signInButton.setPreferredSize(new Dimension(420, 55));
        signInButton.setMaximumSize(new Dimension(420, 55));
        signInButton.setMinimumSize(new Dimension(420, 55));
        signInButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        signInButton.addActionListener(e -> openLoginPage());

        // Effet hover
        signInButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                signInButton.setFont(new Font("Segoe UI", Font.BOLD, 17));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                signInButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
            }
        });

        // Espace entre les boutons
        Component spacer = Box.createVerticalStrut(18);

        // Bouton Créer un compte
        JButton signUpButton = new JButton("Créer un compte");
        signUpButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        signUpButton.setBackground(new Color(51, 65, 85));
        signUpButton.setForeground(TEXT_SECONDARY);
        signUpButton.setFocusPainted(false);
        signUpButton.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
        signUpButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signUpButton.setPreferredSize(new Dimension(420, 55));
        signUpButton.setMaximumSize(new Dimension(420, 55));
        signUpButton.setMinimumSize(new Dimension(420, 55));
        signUpButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        signUpButton.addActionListener(e -> openSignUpPage());

        // Effet hover pour Sign Up
        signUpButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                signUpButton.setForeground(PRIMARY_COLOR);
                signUpButton.setBorder(BorderFactory.createLineBorder(PRIMARY_COLOR, 2));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                signUpButton.setForeground(TEXT_SECONDARY);
                signUpButton.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
            }
        });

        panel.add(signInButton);
        panel.add(spacer);
        panel.add(signUpButton);

        return panel;
    }

    private void openLoginPage() {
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

    private void openSignUpPage() {
        // Quitter le plein écran si actif
        GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        if (device.getFullScreenWindow() == this) {
            device.setFullScreenWindow(null);
        }

        dispose();
        SwingUtilities.invokeLater(() -> {
            SignUpPage signUpPage = new SignUpPage();
            signUpPage.setVisible(true);
        });
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            WelcomePage welcomePage = new WelcomePage();
            welcomePage.setVisible(true);
        });
    }
}