package ui;

import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import models.Project;
import models.Project.ProjectType;
import static models.Project.ProjectType.INTERNSHIP;
import static models.Project.ProjectType.OTHER;
import static models.Project.ProjectType.PFE;
import static models.Project.ProjectType.RESEARCH;
import static models.Project.ProjectType.SEMESTER;
import models.User;
import services.ProjectService;

/**
 * Dialogue pour ajouter ou modifier un projet
 */
public class ProjectFormDialog extends JDialog {
    private ProjectService projectService;
    private Project project;
    private User currentUser;
    private boolean isEditMode;
    private boolean success = false;
    
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JComboBox<String> typeCombo;
    private JTextField gitLinkField;
    private JComboBox<String> departmentCombo;
    private JTextField semesterField;
    private JSpinner yearSpinner;
    private JTextField technologiesField;
    private JTextField tagsField;
    
    private final Color PRIMARY_COLOR = new Color(79, 70, 229);
    private final Color SUCCESS_COLOR = new Color(34, 197, 94);
    private final Color DANGER_COLOR = new Color(239, 68, 68);
    private final Color TEXT_PRIMARY = new Color(30, 41, 59);
    private final Color TEXT_SECONDARY = new Color(100, 116, 139);
    
    public ProjectFormDialog(Frame parent, Project project, User currentUser, ProjectService projectService) {
        super(parent, project == null ? "Nouveau Projet" : "Modifier le Projet", true);
        this.projectService = projectService;
        this.project = project;
        this.currentUser = currentUser;
        this.isEditMode = (project != null);
        
        initializeUI();
        if (isEditMode) {
            fillFormWithProjectData();
        }
    }
    
    private void initializeUI() {
        setSize(700, 850);
        setLocationRelativeTo(getParent());
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        // Titre
        JLabel titleLabel = new JLabel(isEditMode ? "Modifier le Projet" : " Nouveau Projet");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_PRIMARY);
        
        // Formulaire avec scroll
        JScrollPane scrollPane = new JScrollPane(createFormPanel());
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        // Boutons
        JPanel buttonPanel = createButtonPanel();
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.weightx = 1.0;
        
        int row = 0;
        
        // Titre du projet
        addFormField(panel, gbc, row++, "Titre du projet *");
        titleField = createTextField();
        gbc.gridy = row++;
        panel.add(titleField, gbc);
        
        // Description
        addFormField(panel, gbc, row++, "Description *");
        descriptionArea = new JTextArea(5, 20);
        descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        descScrollPane.setPreferredSize(new Dimension(0, 120));
        gbc.gridy = row++;
        panel.add(descScrollPane, gbc);
        
        // Type de projet
        addFormField(panel, gbc, row++, "Type de projet *");
        String[] types = {
            "Projet de Fin d'Études",
            "Projet de Semestre",
            "Projet de Stage",
            "Projet de Recherche",
            "Autre"
        };
        typeCombo = new JComboBox<>(types);
        typeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        typeCombo.setPreferredSize(new Dimension(0, 40));
        gbc.gridy = row++;
        panel.add(typeCombo, gbc);
        
        // Lien Git
        addFormField(panel, gbc, row++, "Lien Git/Repository");
        gitLinkField = createTextField();
        gbc.gridy = row++;
        panel.add(gitLinkField, gbc);
        
        // Département
        addFormField(panel, gbc, row++, "Département *");
        String[] departments = {
            "BI (Business Intelligence)",
            "Comptabilité",
            "Finance",
            "Management",
            "Marketing",
            "Autre"
        };
        departmentCombo = new JComboBox<>(departments);
        departmentCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        departmentCombo.setPreferredSize(new Dimension(0, 40));
        // Présélectionner le département de l'utilisateur si disponible
        String userDept = currentUser.getDepartment();
        for (int i = 0; i < departments.length; i++) {
            if (departments[i].toLowerCase().contains(userDept.toLowerCase())) {
                departmentCombo.setSelectedIndex(i);
                break;
            }
        }
        gbc.gridy = row++;
        panel.add(departmentCombo, gbc);
        
        // Semestre
        addFormField(panel, gbc, row++, "Semestre (ex: S1, S2)");
        semesterField = createTextField();
        gbc.gridy = row++;
        panel.add(semesterField, gbc);
        
        // Année
        addFormField(panel, gbc, row++, "Année *");
        SpinnerNumberModel yearModel = new SpinnerNumberModel(2024, 2020, 2030, 1);
        yearSpinner = new JSpinner(yearModel);
        yearSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        yearSpinner.setPreferredSize(new Dimension(0, 40));
        ((JSpinner.DefaultEditor) yearSpinner.getEditor()).getTextField().setEditable(false);
        gbc.gridy = row++;
        panel.add(yearSpinner, gbc);
        
        // Technologies
        addFormField(panel, gbc, row++, "Technologies (séparées par des virgules)");
        addHelpText(panel, gbc, row++, "Ex: Java, Spring Boot, MySQL, React");
        technologiesField = createTextField();
        gbc.gridy = row++;
        panel.add(technologiesField, gbc);
        
        // Tags
        addFormField(panel, gbc, row++, "Tags (séparés par des virgules)");
        addHelpText(panel, gbc, row++, "Ex: Web, Mobile, IA, Gestion");
        tagsField = createTextField();
        gbc.gridy = row++;
        panel.add(tagsField, gbc);
        
        return panel;
    }
    
    private void addFormField(JPanel panel, GridBagConstraints gbc, int gridy, String labelText) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = gridy;
        gbc.insets = new Insets(15, 0, 5, 0);
        panel.add(label, gbc);
    }
    
    private void addHelpText(JPanel panel, GridBagConstraints gbc, int gridy, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        label.setForeground(TEXT_SECONDARY);
        gbc.gridx = 0;
        gbc.gridy = gridy;
        gbc.insets = new Insets(0, 0, 5, 0);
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
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panel.setBackground(Color.WHITE);
        
        JButton cancelBtn = createStyledButton("Annuler", DANGER_COLOR);
        cancelBtn.addActionListener(e -> dispose());
        
        JButton saveBtn = createStyledButton(isEditMode ? "Modifier" : "Soumettre", SUCCESS_COLOR);
        saveBtn.addActionListener(e -> saveProject());
        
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
    
    private void fillFormWithProjectData() {
        titleField.setText(project.getTitle());
        descriptionArea.setText(project.getDescription());
        
        // Type de projet
        switch (project.getType()) {
            case PFE:
                typeCombo.setSelectedIndex(0);
                break;
            case SEMESTER:
                typeCombo.setSelectedIndex(1);
                break;
            case INTERNSHIP:
                typeCombo.setSelectedIndex(2);
                break;
            case RESEARCH:
                typeCombo.setSelectedIndex(3);
                break;
            case OTHER:
                typeCombo.setSelectedIndex(4);
                break;
        }
        
        gitLinkField.setText(project.getGitLink());
        // Présélectionner le département du projet
        String projectDept = project.getDepartment();
        String[] departments = {
            "BI (Business Intelligence)",
            "Comptabilité",
            "Finance",
            "Management",
            "Marketing",
            "Ressources Humaines",
            "Autre"
        };
        for (int i = 0; i < departments.length; i++) {
            if (departments[i].equalsIgnoreCase(projectDept) || 
                departments[i].toLowerCase().contains(projectDept.toLowerCase())) {
                departmentCombo.setSelectedIndex(i);
                break;
            }
        }
        semesterField.setText(project.getSemester());
        yearSpinner.setValue(project.getYear());
        
        // Technologies
        if (!project.getTechnologies().isEmpty()) {
            technologiesField.setText(String.join(", ", project.getTechnologies()));
        }
        
        // Tags
        if (!project.getTags().isEmpty()) {
            tagsField.setText(String.join(", ", project.getTags()));
        }
    }
    
    private void saveProject() {
        // Validation
        if (!validateForm()) {
            return;
        }
        
        Project projectToSave;
        if (isEditMode) {
            projectToSave = project;
        } else {
            projectToSave = new Project();
            projectToSave.setAuthor(currentUser);
        }
        
        projectToSave.setTitle(titleField.getText().trim());
        projectToSave.setDescription(descriptionArea.getText().trim());
        projectToSave.setGitLink(gitLinkField.getText().trim());
        projectToSave.setDepartment((String) departmentCombo.getSelectedItem());
        projectToSave.setSemester(semesterField.getText().trim());
        projectToSave.setYear((Integer) yearSpinner.getValue());
        
        // Type de projet
        String selectedType = (String) typeCombo.getSelectedItem();
        switch (selectedType) {
            case "Projet de Fin d'Études":
                projectToSave.setType(ProjectType.PFE);
                break;
            case "Projet de Semestre":
                projectToSave.setType(ProjectType.SEMESTER);
                break;
            case "Projet de Stage":
                projectToSave.setType(ProjectType.INTERNSHIP);
                break;
            case "Projet de Recherche":
                projectToSave.setType(ProjectType.RESEARCH);
                break;
            case "Autre":
                projectToSave.setType(ProjectType.OTHER);
                break;
        }
        
        // Technologies
        String techText = technologiesField.getText().trim();
        if (!techText.isEmpty()) {
            List<String> technologies = Arrays.stream(techText.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            projectToSave.setTechnologies(technologies);
        }
        
        // Tags
        String tagsText = tagsField.getText().trim();
        if (!tagsText.isEmpty()) {
            List<String> tags = Arrays.stream(tagsText.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            projectToSave.setTags(tags);
        }
        
        // Sauvegarder
        boolean result;
        if (isEditMode) {
            result = projectService.updateProject(projectToSave);
        } else {
            result = projectService.addProject(projectToSave);
        }
        
        if (result) {
            success = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "Erreur lors de la sauvegarde du projet.",
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validateForm() {
        if (titleField.getText().trim().isEmpty()) {
            showError("Le titre du projet est obligatoire.");
            return false;
        }
        
        if (descriptionArea.getText().trim().isEmpty()) {
            showError("La description est obligatoire.");
            return false;
        }
        
        
        String gitLink = gitLinkField.getText().trim();
    
        
        // Validation de l'URL seulement si un lien est fourni
        if (!gitLink.isEmpty() && !gitLink.startsWith("http://") && !gitLink.startsWith("https://")) {
            showError("Le lien Git doit être une URL valide (commencer par http:// ou https://).");
            return false;
        }
        
        if (departmentCombo.getSelectedItem() == null) {
            showError("Le département est obligatoire.");
            return false;
        }
        
        return true;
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