package ui;

import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import models.Project;
import models.User;
import services.AuthService;
import services.ProjectService;

/**
 * Tableau de bord utilisateur (Étudiants et Professeurs)
 */
public class UserDashboard extends JFrame {
    private User currentUser;
    private AuthService authService;
    private ProjectService projectService;
    
    private JTable projectTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JLabel myProjectsLabel;
    private JTabbedPane tabbedPane;
    
    // Palette de couleurs avec fond blanc (similaire à AdminDashboard)
    private final Color PRIMARY_COLOR = new Color(59, 130, 246); // Bleu moderne
    private final Color PRIMARY_HOVER = new Color(37, 99, 235);
    private final Color SECONDARY_COLOR = new Color(168, 85, 247); // Violet (mauve)
    private final Color ACCENT_COLOR = new Color(236, 72, 153); // Rose
    private final Color SUCCESS_COLOR = new Color(34, 197, 94); // Vert
    private final Color DANGER_COLOR = new Color(239, 68, 68); // Rouge
    private final Color WARNING_COLOR = new Color(245, 158, 11); // Orange
    private final Color BACKGROUND_COLOR = Color.WHITE; // Fond blanc
    private final Color TEXT_PRIMARY = new Color(30, 41, 59); // Texte sombre
    private final Color TEXT_SECONDARY = new Color(100, 116, 139); // Gris clair
    private final Color BORDER_COLOR = new Color(226, 232, 240); // Bordure claire
    
    public UserDashboard(User user) {
        System.out.println("=== CONSTRUCTEUR UserDashboard appelé ===");
        System.out.println("User reçu: " + user);
        
        if (user == null) {
            System.out.println("ERROR: User is NULL!");
            throw new IllegalArgumentException("User cannot be null");
        }
        
        System.out.println("User role: " + user.getRole());
        System.out.println("User niveau: " + user.getNiveau());
        System.out.println("User department: " + user.getDepartment());
        
        this.currentUser = user;
        this.authService = AuthService.getInstance();
        this.projectService = ProjectService.getInstance();
        
        try {
            System.out.println("Calling initializeUI...");
            initializeUI();
            System.out.println("Calling loadMyProjects...");
            loadMyProjects();
            System.out.println("Calling updateStatistics...");
            updateStatistics();
            System.out.println("UserDashboard initialization complete!");
        } catch (Exception e) {
            System.err.println("ERROR during UserDashboard initialization:");
            e.printStackTrace();
            throw e;
        }
    }
    
    private void initializeUI() {
        setTitle("Tableau de Bord - " + currentUser.getFullName());
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // En-tête
        add(createHeader(), BorderLayout.NORTH);
        
        // Panel principal avec onglets
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Statistiques
        mainPanel.add(createStatisticsPanel(), BorderLayout.NORTH);
        
        // Onglets
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setForeground(TEXT_PRIMARY);
        
        // Onglet "Mes Projets"
        tabbedPane.addTab("Mes Projets", createMyProjectsPanel());
        
        // Onglet "Explorer les Projets"
        tabbedPane.addTab("Explorer les Projets", new ProjectBrowserPanel(currentUser));
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    /**
     * Crée l'en-tête avec dégradé violet-rose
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
        
        // Informations utilisateur
        JPanel userInfoPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        userInfoPanel.setOpaque(false);
        
        JLabel nameLabel = new JLabel(currentUser.getFullName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        nameLabel.setForeground(Color.WHITE);
        
       String userInfo = currentUser.getRole().getDisplayName();
        String niveau = currentUser.getNiveau();
        String department = currentUser.getDepartment();

        if (niveau != null && !niveau.trim().isEmpty()) {
            userInfo += " - " + niveau;
        }
        if (department != null && !department.trim().isEmpty()) {
            userInfo += " - " + department;
        }
        JLabel roleLabel = new JLabel(userInfo);
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleLabel.setForeground(new Color(255, 255, 255, 200));
        
        userInfoPanel.add(nameLabel);
        userInfoPanel.add(roleLabel);
        
        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        
        // Bouton Admin (si c'est un admin)
        if (currentUser.getRole() == User.UserRole.ADMIN) {
            JButton adminBtn = createStyledButton("Admin", SECONDARY_COLOR);
            adminBtn.setPreferredSize(new Dimension(120, 40));
            adminBtn.addActionListener(e -> openAdminDashboard());
            buttonPanel.add(adminBtn);
        }
        
        // Bouton Mon Profil
        JButton profileBtn = createStyledButton("Mon Profil", PRIMARY_COLOR);
        profileBtn.setPreferredSize(new Dimension(130, 40));
        profileBtn.addActionListener(e -> openUserProfile());
        buttonPanel.add(profileBtn);

        
        JButton logoutBtn = createStyledButton("Déconnexion", DANGER_COLOR);
        logoutBtn.setPreferredSize(new Dimension(140, 40));
        logoutBtn.addActionListener(e -> logout());
        buttonPanel.add(logoutBtn);
        
        header.add(userInfoPanel, BorderLayout.WEST);
        header.add(buttonPanel, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createStatisticsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);
        
        myProjectsLabel = new JLabel("0");

        statsPanel.add(createStatCard("Mes Projets", myProjectsLabel, PRIMARY_COLOR));
        
        return statsPanel;
    }
    
    /**
     * Crée une carte de statistique avec fond blanc
     */
   private JPanel createStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(TEXT_SECONDARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER); // ✅ CENTRER LE TITRE
        
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER); // ✅ CENTRER LE CHIFFRE AUSSI
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createMyProjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(BACKGROUND_COLOR);
        
        // Panel de contrôle
        panel.add(createControlPanel(), BorderLayout.NORTH);
        
        // Tableau
        panel.add(createTablePanel(), BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new BorderLayout(15, 0));
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Recherche et filtre
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        searchPanel.setOpaque(false);
        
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
                filterProjects();
            }
        });
        
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);

        // Actions
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);

        JButton newProjectBtn = createStyledButton("Ajouter Projet", SUCCESS_COLOR);
        newProjectBtn.addActionListener(e -> showNewProjectDialog());        
        actionPanel.add(newProjectBtn);
        
        controlPanel.add(searchPanel, BorderLayout.WEST);
        controlPanel.add(actionPanel, BorderLayout.EAST);
        
        return controlPanel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
        
        String[] columns = {"ID", "Titre", "Type", "Département", "Année", "Date de soumission", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };
        
        projectTable = new JTable(tableModel);
        projectTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        projectTable.setRowHeight(50);
        projectTable.setBackground(Color.WHITE);
        projectTable.setForeground(TEXT_PRIMARY);
        projectTable.setSelectionBackground(new Color(224, 231, 255));
        projectTable.setSelectionForeground(new Color(30, 41, 59));
        projectTable.setShowGrid(true);
        projectTable.setGridColor(BORDER_COLOR);
        projectTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        projectTable.getTableHeader().setBackground(new Color(241, 245, 249));
        projectTable.getTableHeader().setForeground(Color.BLACK);
        projectTable.getTableHeader().setPreferredSize(new Dimension(0, 45));
        projectTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(203, 213, 225)));
        
        // Largeurs des colonnes
        projectTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        projectTable.getColumnModel().getColumn(1).setPreferredWidth(250);
        projectTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        projectTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        projectTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        projectTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        projectTable.getColumnModel().getColumn(6).setPreferredWidth(350);
        
        // Rendu et éditeur de boutons
        projectTable.getColumnModel().getColumn(6).setCellRenderer(new ProjectButtonRenderer()); // ✅ Changé de 7 à 6
        projectTable.getColumnModel().getColumn(6).setCellEditor(new ProjectButtonEditor(new JCheckBox())); // ✅ Changé de 7 à 6
        
        JScrollPane scrollPane = new JScrollPane(projectTable);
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
    
    private void loadMyProjects() {
        tableModel.setRowCount(0);
        List<Project> projects = projectService.getProjectsByUser(currentUser);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (Project project : projects) {
            Object[] row = {
                project.getId(),
                project.getTitle(),
                project.getType().getDisplayName(),
                project.getDepartment(),
                project.getYear(),
                project.getSubmissionDate().format(formatter),
                project.getId()
            };
            tableModel.addRow(row);
        }
    }
    
    private void filterProjects() {
        String searchTerm = searchField.getText().trim().toLowerCase();
        
        
        List<Project> projects = projectService.getProjectsByUser(currentUser);
        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        for (Project project : projects) {
            
            // Filtre par recherche
            if (!searchTerm.isEmpty()) {
                String title = project.getTitle().toLowerCase();
                String type = project.getType().getDisplayName().toLowerCase();
                String dept = project.getDepartment().toLowerCase();
                
                if (!title.contains(searchTerm) && !type.contains(searchTerm) && !dept.contains(searchTerm)) {
                    continue;
                }
            }
            
            Object[] row = {
                project.getId(),
                project.getTitle(),
                project.getType().getDisplayName(),
                project.getDepartment(),
                project.getYear(),
                project.getSubmissionDate().format(formatter),
                project.getId()
            };
            tableModel.addRow(row);
        }
    }
    
    private void updateStatistics() {
        int totalProjects = projectService.getUserProjectsCount(currentUser);
        
        myProjectsLabel.setText(String.valueOf(totalProjects));
    }
    
    private void showNewProjectDialog() {
        ProjectFormDialog dialog = new ProjectFormDialog(this, null, currentUser, projectService);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadMyProjects();
            updateStatistics();
            JOptionPane.showMessageDialog(this,
                "Projet soumis avec succès!",
                "Succès",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void showViewProjectDialog(int projectId) {
        Project project = projectService.getProjectById(projectId);
        if (project != null) {
            ProjectViewDialog dialog = new ProjectViewDialog(this, project);
            dialog.setVisible(true);
        }
    }
    
    private void showEditProjectDialog(int projectId) {
        Project project = projectService.getProjectById(projectId);
        if (project != null) {
            ProjectFormDialog dialog = new ProjectFormDialog(this, project, currentUser, projectService);
            dialog.setVisible(true);
            if (dialog.isSuccess()) {
                loadMyProjects();
                updateStatistics();
                JOptionPane.showMessageDialog(this,
                    "Projet modifié avec succès!",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private void deleteProject(int projectId) {
        Project project = projectService.getProjectById(projectId);
        if (project == null) return;
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Êtes-vous sûr de vouloir supprimer ce projet?\nCette action est irréversible.",
            "Confirmation de suppression",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (projectService.deleteProject(projectId)) {
                loadMyProjects();
                updateStatistics();
                JOptionPane.showMessageDialog(this,
                    "Projet supprimé avec succès!",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    private void openAdminDashboard() {
        dispose();
        SwingUtilities.invokeLater(() -> {
            AdminDashboard adminDashboard = new AdminDashboard();
            adminDashboard.setVisible(true);
        });
    }
    
    private void openUserProfile() {
    SwingUtilities.invokeLater(() -> {
        UserProfilePage profilePage = new UserProfilePage(this, currentUser);
        profilePage.setVisible(true);
    });
}

    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Voulez-vous vraiment vous déconnecter?",
            "Déconnexion",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            authService.logout();
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginPage loginPage = new LoginPage();
                loginPage.setVisible(true);
            });
        }
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Largeur automatique selon le texte
        FontMetrics fm = button.getFontMetrics(button.getFont());
        int textWidth = fm.stringWidth(text);
        int buttonWidth = textWidth + 40;
        button.setPreferredSize(new Dimension(buttonWidth, 35));
        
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
    
    // Rendu des boutons d'action
    class ProjectButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private JButton viewBtn;
        private JButton editBtn;
        private JButton deleteBtn;
        
        public ProjectButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
            setOpaque(true);
            setBackground(Color.WHITE);
            
            viewBtn = createActionButton("Voir", PRIMARY_COLOR);
            editBtn = createActionButton("Modifier", SECONDARY_COLOR);
            deleteBtn = createActionButton("Supprimer", DANGER_COLOR);
            
            add(viewBtn);
            add(editBtn);
            add(deleteBtn);
        }
        
        private JButton createActionButton(String text, Color bgColor) {
            JButton btn = new JButton(text);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(100, 32));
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
    
    // Éditeur des boutons d'action
    class ProjectButtonEditor extends DefaultCellEditor {
        private JPanel panel;
        private JButton viewBtn;
        private JButton editBtn;
        private JButton deleteBtn;
        private int projectId;
        
        public ProjectButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
            panel.setOpaque(true);
            panel.setBackground(Color.WHITE);
            
            viewBtn = createActionButton("Voir", PRIMARY_COLOR);
            editBtn = createActionButton("Modifier", SECONDARY_COLOR);
            deleteBtn = createActionButton("Supprimer", DANGER_COLOR);
            
            viewBtn.addActionListener(e -> {
                stopCellEditing();
                SwingUtilities.invokeLater(() -> showViewProjectDialog(projectId));
            });
            
            editBtn.addActionListener(e -> {
                stopCellEditing();
                SwingUtilities.invokeLater(() -> showEditProjectDialog(projectId));
            });
            
            deleteBtn.addActionListener(e -> {
                stopCellEditing();
                SwingUtilities.invokeLater(() -> deleteProject(projectId));
            });
            
            panel.add(viewBtn);
            panel.add(editBtn);
            panel.add(deleteBtn);
        }
        
        private JButton createActionButton(String text, Color bgColor) {
            JButton btn = new JButton(text);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(85, 30));
            btn.setBackground(bgColor);
            btn.setForeground(Color.WHITE);
            btn.setOpaque(true);
            btn.setContentAreaFilled(true);
            return btn;
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.projectId = (int) table.getValueAt(row, 0);
            return panel;
        }
        
        @Override
        public Object getCellEditorValue() {
            return projectId;
        }
        
        @Override
        public boolean stopCellEditing() {
            return super.stopCellEditing();
        }
    }
}