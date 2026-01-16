package ui;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import models.Project;
import models.Project.ProjectType;
import models.User;
import services.ProjectService;

/**
 * Panel de navigation et recherche de projets
 */
public class ProjectBrowserPanel extends JPanel {
    private User currentUser;
    private ProjectService projectService;
    
    private JTable projectTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> typeFilter;
    private JComboBox<String> departmentFilter;
    private JComboBox<String> yearFilter;
    
    
    // Mêmes couleurs que UserDashboard et AdminDashboard
    private final Color PRIMARY_COLOR = new Color(59, 130, 246); // Bleu moderne
    private final Color SECONDARY_COLOR = new Color(168, 85, 247); // Violet (mauve)
    private final Color SUCCESS_COLOR = new Color(34, 197, 94); // Vert
    private final Color DANGER_COLOR = new Color(239, 68, 68); // Rouge
    private final Color WARNING_COLOR = new Color(245, 158, 11); // Orange
    private final Color BACKGROUND_COLOR = Color.WHITE; // Fond blanc
    private final Color TEXT_PRIMARY = new Color(30, 41, 59); // Texte sombre
    private final Color TEXT_SECONDARY = new Color(100, 116, 139); // Gris clair
    private final Color BORDER_COLOR = new Color(226, 232, 240); // Bordure claire
    
    public ProjectBrowserPanel(User currentUser) {
        this.currentUser = currentUser;
        this.projectService = ProjectService.getInstance();
        
        initializeUI();
        loadProjects();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(0, 15));
        setBackground(BACKGROUND_COLOR);
        
        // Panel de recherche et filtres
        add(createSearchPanel(), BorderLayout.NORTH);
        
        // Tableau des projets
        add(createTablePanel(), BorderLayout.CENTER);
    }
    
    private JPanel createSearchPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Titre
        JLabel titleLabel = new JLabel(" Explorer les Projets Universitaires");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);
        
        // Recherche
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        searchRow.setOpaque(false);
        
        JLabel searchLabel = new JLabel("Rechercher:");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchLabel.setForeground(TEXT_PRIMARY);
        
        searchField = new JTextField(30);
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
        
        JButton searchBtn = createStyledButton("Rechercher", PRIMARY_COLOR);
        searchBtn.setPreferredSize(new Dimension(120, 35));
        searchBtn.addActionListener(e -> filterProjects());
        
        searchRow.add(searchLabel);
        searchRow.add(searchField);
        searchRow.add(searchBtn);
        
        // Filtres
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterRow.setOpaque(false);
        
        // Type
        JLabel typeLabel = new JLabel("Type:");
        typeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        typeLabel.setForeground(TEXT_PRIMARY);
        
        String[] types = {"Tous", "PFE", "Semestre", "Stage", "Recherche", "Autre"};
        typeFilter = new JComboBox<>(types);
        typeFilter.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        typeFilter.setBackground(Color.WHITE);
        typeFilter.setForeground(Color.BLACK);
        typeFilter.setPreferredSize(new Dimension(130, 35));
        typeFilter.addActionListener(e -> filterProjects());
        
        // Département
        JLabel deptLabel = new JLabel("Département:");
        deptLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        deptLabel.setForeground(TEXT_PRIMARY);

        // ✅ FIXED: Use a predefined list instead of getting from projects
        String[] deptArray = {
            "Tous",
            "Business Intelligence",
            "Comptabilité",
            "Finance",
            "Management",
            "Marketing",
            "Autre"
        };
        
        // ✅ CREATE THE COMBOBOX!
        departmentFilter = new JComboBox<>(deptArray);
        departmentFilter.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        departmentFilter.setBackground(Color.WHITE);
        departmentFilter.setForeground(Color.BLACK);
        departmentFilter.setPreferredSize(new Dimension(150, 35));
        departmentFilter.addActionListener(e -> filterProjects());

        // Année
        JLabel yearLabel = new JLabel("Année:");
        yearLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        yearLabel.setForeground(TEXT_PRIMARY);
        
        String[] years = {"Toutes", "2024", "2023", "2022", "2021"};
        yearFilter = new JComboBox<>(years);
        yearFilter.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        yearFilter.setBackground(Color.WHITE);
        yearFilter.setForeground(Color.BLACK);
        yearFilter.setPreferredSize(new Dimension(100, 35));
        yearFilter.addActionListener(e -> filterProjects());
        
        
        filterRow.add(typeLabel);
        filterRow.add(typeFilter);
        filterRow.add(deptLabel);
        filterRow.add(departmentFilter);
        filterRow.add(yearLabel);
        filterRow.add(yearFilter);

        // Boutons d'action
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        actionRow.setOpaque(false);
        
        
        // Assembly
        JPanel controlsPanel = new JPanel(new BorderLayout(0, 10));
        controlsPanel.setOpaque(false);
        controlsPanel.add(searchRow, BorderLayout.NORTH);
        controlsPanel.add(filterRow, BorderLayout.CENTER);
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(controlsPanel, BorderLayout.CENTER);
        mainPanel.add(actionRow, BorderLayout.SOUTH);
        
        return mainPanel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
        
        String[] columns = {"ID", "Titre", "Auteur", "Type", "Département", "Année", "Action"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // ✅ Changé de 7 à 6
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
        projectTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        projectTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        projectTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        projectTable.getColumnModel().getColumn(6).setPreferredWidth(120);
        // ✅ SUPPRIMÉ la ligne 7 qui n'existe pas
        
        // Rendu et éditeur
        projectTable.getColumnModel().getColumn(6).setCellRenderer(new ViewButtonRenderer()); // ✅ Changé de 7 à 6
        projectTable.getColumnModel().getColumn(6).setCellEditor(new ViewButtonEditor(new JCheckBox())); // ✅ Changé de 7 à 6
        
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
    private void loadProjects() {
        List<Project> projects;
       
            projects = projectService.getAllProjects();
        
        
        displayProjects(projects);
    }
    
    private void filterProjects() {
        String searchTerm = searchField.getText().trim().toLowerCase();
        String selectedType = (String) typeFilter.getSelectedItem();
        String selectedDept = (String) departmentFilter.getSelectedItem();
        String selectedYear = (String) yearFilter.getSelectedItem();
        
        List<Project> projects = projectService.getAllProjects();
        
       
        
        // Filtre par type
        if (!selectedType.equals("Tous")) {
            ProjectType type = null;
            switch (selectedType) {
                case "PFE": type = ProjectType.PFE; break;
                case "Semestre": type = ProjectType.SEMESTER; break;
                case "Stage": type = ProjectType.INTERNSHIP; break;
                case "Recherche": type = ProjectType.RESEARCH; break;
                case "Autre": type = ProjectType.OTHER; break;
            }
            if (type != null) {
                ProjectType finalType = type;
                projects = projects.stream()
                    .filter(p -> p.getType() == finalType)
                    .collect(java.util.stream.Collectors.toList());
            }
        }
        
        // Filtre par département
        if (!selectedDept.equals("Tous")) {
            String dept = selectedDept;
            projects = projects.stream()
                .filter(p -> p.getDepartment().equalsIgnoreCase(dept))
                .collect(java.util.stream.Collectors.toList());
        }
        
        // Filtre par année
        if (!selectedYear.equals("Toutes")) {
            int year = Integer.parseInt(selectedYear);
            projects = projects.stream()
                .filter(p -> p.getYear() == year)
                .collect(java.util.stream.Collectors.toList());
        }
        
        // Filtre par recherche
        if (!searchTerm.isEmpty()) {
            projects = projects.stream()
                .filter(p -> p.getTitle().toLowerCase().contains(searchTerm) ||
                           p.getDescription().toLowerCase().contains(searchTerm) ||
                           p.getAuthor().getFullName().toLowerCase().contains(searchTerm))
                .collect(java.util.stream.Collectors.toList());
        }
        
        displayProjects(projects);
    }
    
    private void displayProjects(List<Project> projects) {
        tableModel.setRowCount(0);
        
        for (Project project : projects) {
            Object[] row = {
                project.getId(),
                project.getTitle(),
                project.getAuthor().getFullName(),
                project.getType().getDisplayName(),
                project.getDepartment(),
                project.getYear(),
                project.getId()
            };
            tableModel.addRow(row);
        }
    }
    
    private void resetFilters() {
        searchField.setText("");
        typeFilter.setSelectedIndex(0);
        departmentFilter.setSelectedIndex(0);
        yearFilter.setSelectedIndex(0);
        loadProjects();
    }
    
    private void showViewProjectDialog(int projectId) {
        Project project = projectService.getProjectById(projectId);
        if (project != null) {
            Window parentWindow = SwingUtilities.getWindowAncestor(this);
            if (parentWindow instanceof Frame frame) {
                ProjectViewDialog dialog = new ProjectViewDialog(frame, project);
                dialog.setVisible(true);
            }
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
    
    /**
     * Rendu du bouton Voir avec le style violet (mauve)
     */
    class ViewButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private JButton viewBtn;
        
        public ViewButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
            setOpaque(true);
            setBackground(Color.WHITE);
            
            viewBtn = createActionButton("Voir Détails", SECONDARY_COLOR);
            add(viewBtn);
        }
        
        private JButton createActionButton(String text, Color bgColor) {
            JButton btn = new JButton(text);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(120, 32));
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
     * Éditeur du bouton Voir avec le style violet (mauve)
     */
    class ViewButtonEditor extends DefaultCellEditor {
        private JPanel panel;
        private JButton viewBtn;
        private int projectId;
        
        public ViewButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
            panel.setOpaque(true);
            panel.setBackground(Color.WHITE);
            
            viewBtn = createActionButton("Voir Détails", SECONDARY_COLOR);
            
            viewBtn.addActionListener(e -> {
                stopCellEditing();
                SwingUtilities.invokeLater(() -> showViewProjectDialog(projectId));
            });
            
            panel.add(viewBtn);
        }
        
        private JButton createActionButton(String text, Color bgColor) {
            JButton btn = new JButton(text);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(120, 32));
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