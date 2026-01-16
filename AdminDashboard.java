package ui;

import models.User;
import models.User.UserRole;
import services.AdminService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Interface principale du tableau de bord administrateur
 */
public class AdminDashboard extends JFrame {
    private AdminService adminService;
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> roleFilter;
    private JLabel totalUsersLabel;
    private JLabel studentsLabel;
    private JLabel professorsLabel;
    private JLabel activeUsersLabel;
    
    // Palette de couleurs avec fond blanc
    private final Color PRIMARY_COLOR = new Color(59, 130, 246); // Bleu moderne
    private final Color PRIMARY_HOVER = new Color(37, 99, 235); // Bleu foncé au survol
    private final Color SECONDARY_COLOR = new Color(168, 85, 247); // Violet (mauve)
    private final Color ACCENT_COLOR = new Color(236, 72, 153); // Rose
    private final Color SUCCESS_COLOR = new Color(34, 197, 94); // Vert
    private final Color DANGER_COLOR = new Color(239, 68, 68); // Rouge
    private final Color WARNING_COLOR = new Color(245, 158, 11); // Orange
    private final Color BACKGROUND_COLOR = Color.WHITE; // Fond blanc
    private final Color CARD_COLOR = new Color(30, 41, 59); // Gris ardoise foncé pour les cartes stats
    private final Color TEXT_PRIMARY = new Color(30, 41, 59); // Texte sombre
    private final Color TEXT_SECONDARY = new Color(100, 116, 139); // Gris clair
    private final Color BORDER_COLOR = new Color(226, 232, 240); // Bordure claire
    
    public AdminDashboard() {
        adminService = AdminService.getInstance();
        initializeUI();
        loadUserData();
        updateStatistics();
    }
    
    private void initializeUI() {
        setTitle("Tableau de Bord Administrateur - Gestion des Utilisateurs");
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Layout principal
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Header
        add(createHeader(), BorderLayout.NORTH);
        
        // Panel principal avec statistiques et tableau
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Statistiques
        mainPanel.add(createStatisticsPanel(), BorderLayout.NORTH);
        
        // Tableau des utilisateurs
        mainPanel.add(createUsersPanel(), BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    /**
     * Crée l'en-tête de l'application avec fond mauve
     */
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Dégradé violet-rose
                GradientPaint gradient = new GradientPaint(
                    0, 0, SECONDARY_COLOR,
                    getWidth(), 0, ACCENT_COLOR
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setPreferredSize(new Dimension(0, 80));
        header.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        
        // Titre
        JLabel titleLabel = new JLabel("Plateforme de Gestion des Projets Universitaires");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        // Sous-titre
        JLabel subtitleLabel = new JLabel("Panneau d'Administration");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));
        
        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setOpaque(false);
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);
        
        // Bouton de déconnexion (rouge)
        JButton logoutBtn = createStyledButton("Déconnexion", DANGER_COLOR);
        logoutBtn.setPreferredSize(new Dimension(140, 40));
        logoutBtn.addActionListener(e -> logout());
        
        header.add(titlePanel, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);
        
        return header;
    }
    
    /**
     * Crée le panel des statistiques
     */
    private JPanel createStatisticsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        statsPanel.setOpaque(false);
        
        totalUsersLabel = new JLabel("0");
        studentsLabel = new JLabel("0");
        professorsLabel = new JLabel("0");
        activeUsersLabel = new JLabel("0");
        
        statsPanel.add(createStatCard("Total Utilisateurs", totalUsersLabel, PRIMARY_COLOR));
        statsPanel.add(createStatCard("Étudiants", studentsLabel, SECONDARY_COLOR));
        statsPanel.add(createStatCard("Professeurs", professorsLabel, WARNING_COLOR));
        
        return statsPanel;
    }
    
    /**
     * Crée une carte de statistique
     */
    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE); // Fond blanc pour les cartes
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(TEXT_SECONDARY);
        
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    /**
     * Crée le panel des utilisateurs avec filtres et tableau
     */
    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setOpaque(false);
        
        // Panel de contrôle (recherche, filtres, actions)
        panel.add(createControlPanel(), BorderLayout.NORTH);
        
        // Tableau des utilisateurs
        panel.add(createTablePanel(), BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Crée le panel de contrôle avec recherche et filtres
     */
    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new BorderLayout(15, 0));
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Panel de recherche et filtres
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        searchPanel.setOpaque(false);
        
        // Champ de recherche
        JLabel searchLabel = new JLabel("Rechercher:");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchLabel.setForeground(TEXT_PRIMARY);
        
        searchField = new JTextField(25);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBackground(Color.WHITE);
        searchField.setForeground(TEXT_PRIMARY);
        searchField.setCaretColor(PRIMARY_COLOR);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterUsers();
            }
        });
        
        // Filtre par rôle
        JLabel roleLabel = new JLabel("Rôle:");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleLabel.setForeground(TEXT_PRIMARY);
        
        roleFilter = new JComboBox<>(new String[]{"Tous", "Étudiant", "Professeur", "Administrateur"});
        roleFilter.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleFilter.setBackground(Color.WHITE);
        roleFilter.setForeground(Color.BLACK);
        roleFilter.setPreferredSize(new Dimension(150, 35));
        roleFilter.addActionListener(e -> filterUsers());
        
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(roleLabel);
        searchPanel.add(roleFilter);

        // Panel d'actions
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);

        JButton addUserBtn = createStyledButton("Ajouter Utilisateur", SUCCESS_COLOR);
        addUserBtn.addActionListener(e -> showAddUserDialog());

        actionPanel.add(addUserBtn);
        
        controlPanel.add(searchPanel, BorderLayout.WEST);
        controlPanel.add(actionPanel, BorderLayout.EAST);
        
        return controlPanel;
    }
    
    /**
     * Crée le panel contenant le tableau des utilisateurs
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
        
        // Modèle de tableau - SANS COLONNE STATUT
        String[] columns = {"ID", "Nom d'utilisateur", "Email", "Nom Complet", "Rôle", "Niveau", "Date d'inscription", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7; // Seule la colonne Actions est éditable
            }
        };
        
        userTable = new JTable(tableModel);
        userTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userTable.setRowHeight(50);
        userTable.setBackground(Color.WHITE);
        userTable.setForeground(TEXT_PRIMARY);
        userTable.setSelectionBackground(new Color(224, 231, 255));
        userTable.setSelectionForeground(new Color(30, 41, 59));
        userTable.setShowGrid(true);
        userTable.setGridColor(BORDER_COLOR);
        userTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        userTable.getTableHeader().setBackground(new Color(241, 245, 249));
        userTable.getTableHeader().setForeground(Color.BLACK);
        userTable.getTableHeader().setPreferredSize(new Dimension(0, 45));
        userTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(203, 213, 225)));
        
        // Largeurs des colonnes
        userTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        userTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        userTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        userTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        userTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        userTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        userTable.getColumnModel().getColumn(6).setPreferredWidth(150);
        userTable.getColumnModel().getColumn(7).setPreferredWidth(200);
        
        // Rendu personnalisé pour la colonne Actions
        userTable.getColumnModel().getColumn(7).setCellRenderer(new ButtonRenderer());
        userTable.getColumnModel().getColumn(7).setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        // Style de la scrollbar
        scrollPane.getVerticalScrollBar().setBackground(Color.WHITE);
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
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Formate l'affichage du niveau et département
     */
    private String formatNiveauDepartment(User user) {
        String niveau = user.getNiveau();
        String department = user.getDepartment();
        
        // Si ni niveau ni département
        if ((niveau == null || niveau.isEmpty()) && (department == null || department.isEmpty())) {
            return "N/A";
        }
        
        // Si les deux sont présents
        if (niveau != null && !niveau.isEmpty() && department != null && !department.isEmpty()) {
            return niveau + " - " + department;
        }
        
        // Si seulement le niveau
        if (niveau != null && !niveau.isEmpty()) {
            return niveau;
        }
        
        // Si seulement le département
        if (department != null && !department.isEmpty()) {
            return department;
        }
        
        return "N/A";
    }
    
    /**
     * Charge les données des utilisateurs dans le tableau
     */
    private void loadUserData() {
        tableModel.setRowCount(0);
        List<User> users = adminService.getAllUsers();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        for (User user : users) {
            Object[] row = {
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().getDisplayName(),
                formatNiveauDepartment(user),
                user.getRegistrationDate().format(formatter),
                user.getId() // Placeholder pour les boutons d'action
            };
            tableModel.addRow(row);
        }
    }
    
    /**
     * Filtre les utilisateurs selon les critères de recherche
     */
    private void filterUsers() {
        String searchTerm = searchField.getText().trim();
        String selectedRole = (String) roleFilter.getSelectedItem();
        
        List<User> filteredUsers = adminService.getAllUsers();
        
        // Filtre par recherche
        if (!searchTerm.isEmpty()) {
            filteredUsers = adminService.searchUsers(searchTerm);
        }
        
        // Filtre par rôle
        if (!selectedRole.equals("Tous")) {
            UserRole role = null;
            switch (selectedRole) {
                case "Étudiant": role = UserRole.STUDENT; break;
                case "Professeur": role = UserRole.PROFESSOR; break;
                case "Administrateur": role = UserRole.ADMIN; break;
            }
            if (role != null) {
                UserRole finalRole = role;
                filteredUsers = filteredUsers.stream()
                    .filter(u -> u.getRole() == finalRole)
                    .collect(java.util.stream.Collectors.toList());
            }
        }
        // Mettre à jour le tableau
        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        for (User user : filteredUsers) {
            Object[] row = {
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().getDisplayName(),
                formatNiveauDepartment(user),
                user.getRegistrationDate().format(formatter),
                user.getId()
            };
            tableModel.addRow(row);
        }
    }
    
    /**
     * Met à jour les statistiques
     */
    private void updateStatistics() {
        totalUsersLabel.setText(String.valueOf(adminService.getTotalUsersCount()));
        studentsLabel.setText(String.valueOf(adminService.getUserCountByRole(UserRole.STUDENT)));
        professorsLabel.setText(String.valueOf(adminService.getUserCountByRole(UserRole.PROFESSOR)));
        activeUsersLabel.setText(String.valueOf(adminService.getActiveUsersCount()));
    }
    
    /**
     * Affiche la boîte de dialogue d'ajout d'utilisateur
     */
    private void showAddUserDialog() {
        UserFormDialog dialog = new UserFormDialog(this, null, adminService);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadUserData();
            updateStatistics();
            JOptionPane.showMessageDialog(this, 
                "Utilisateur ajouté avec succès!", 
                "Succès", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    /**
     * Affiche la boîte de dialogue de modification d'utilisateur
     */
    private void showEditUserDialog(int userId) {
        User user = adminService.getUserById(userId);
        if (user != null) {
            UserFormDialog dialog = new UserFormDialog(this, user, adminService);
            dialog.setVisible(true);
            if (dialog.isSuccess()) {
                loadUserData();
                updateStatistics();
                JOptionPane.showMessageDialog(this, 
                    "Utilisateur modifié avec succès!", 
                    "Succès", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    /**
     * Supprime un utilisateur
     */
    private void deleteUser(int userId) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Êtes-vous sûr de vouloir supprimer cet utilisateur?\nCette action est irréversible.",
            "Confirmation de suppression",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (adminService.deleteUser(userId)) {
                loadUserData();
                updateStatistics();
                JOptionPane.showMessageDialog(this,
                    "Utilisateur supprimé avec succès!",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Erreur lors de la suppression de l'utilisateur.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Crée un bouton stylisé
     */
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Largeur automatique selon le texte, hauteur fixe
        FontMetrics fm = button.getFontMetrics(button.getFont());
        int textWidth = fm.stringWidth(text);
        int buttonWidth = textWidth + 40; // Ajoute du padding
        button.setPreferredSize(new Dimension(buttonWidth, 35));
        
        // Effet hover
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
    
    /**
     * Déconnexion
     */
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Voulez-vous vraiment vous déconnecter?",
            "Déconnexion",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> {
                WelcomePage welcomePage = new WelcomePage();
                welcomePage.setVisible(true);
            });
        }
    }

    /**
     * Rendu personnalisé pour les boutons d'action - SEULEMENT MODIFIER ET SUPPRIMER
     */
    class ButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private JButton editBtn;
        private JButton deleteBtn;
        
        public ButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
            setOpaque(true);
            setBackground(Color.WHITE);
            
            // Créer les boutons avec les couleurs originales
            editBtn = createActionButton("Modifier", SECONDARY_COLOR);
            deleteBtn = createActionButton("Supprimer", DANGER_COLOR);
            
            // Ajouter les boutons au panel
            add(editBtn);
            add(deleteBtn);
        }
        
        private JButton createActionButton(String text, Color bgColor) {
            JButton btn = new JButton(text);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(90, 32));
            btn.setBackground(bgColor);
            btn.setForeground(Color.WHITE);
            btn.setOpaque(true);
            btn.setContentAreaFilled(true);
            return btn;
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else {
                setBackground(Color.WHITE);
            }
            
            return this;
        }
    }

    /**
     * Éditeur personnalisé pour les boutons d'action - SEULEMENT MODIFIER ET SUPPRIMER
     */
    class ButtonEditor extends DefaultCellEditor {
        private JPanel panel;
        private JButton editBtn;
        private JButton deleteBtn;
        private int userId;
        
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
            panel.setOpaque(true);
            panel.setBackground(Color.WHITE);
            
            // Créer les boutons avec les couleurs originales
            editBtn = createActionButton("Modifier", SECONDARY_COLOR);
            deleteBtn = createActionButton("Supprimer", DANGER_COLOR);
            
            // Ajouter les listeners
            editBtn.addActionListener(e -> {
                stopCellEditing();
                SwingUtilities.invokeLater(() -> showEditUserDialog(userId));
            });
            
            deleteBtn.addActionListener(e -> {
                stopCellEditing();
                SwingUtilities.invokeLater(() -> deleteUser(userId));
            });
            
            // Ajouter les boutons au panel
            panel.add(editBtn);
            panel.add(deleteBtn);
        }
        
        private JButton createActionButton(String text, Color bgColor) {
            JButton btn = new JButton(text);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(90, 32));
            btn.setBackground(bgColor);
            btn.setForeground(Color.WHITE);
            btn.setOpaque(true);
            btn.setContentAreaFilled(true);
            return btn;
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.userId = (int) table.getValueAt(row, 0);
            return panel;
        }
        
        @Override
        public Object getCellEditorValue() {
            return userId;
        }
        
        @Override
        public boolean stopCellEditing() {
            return super.stopCellEditing();
        }
    }


    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            AdminDashboard dashboard = new AdminDashboard();
            dashboard.setVisible(true);
        });
    }
}