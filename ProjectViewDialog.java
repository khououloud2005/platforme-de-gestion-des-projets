package ui;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import models.Project;

/**
 * Dialogue pour afficher les détails d'un projet
 */
public class ProjectViewDialog extends JDialog {
    private Project project;
    
    private final Color PRIMARY_COLOR = new Color(79, 70, 229);
    private final Color SUCCESS_COLOR = new Color(34, 197, 94);
    private final Color WARNING_COLOR = new Color(251, 146, 60);
    private final Color TEXT_PRIMARY = new Color(30, 41, 59);
    private final Color TEXT_SECONDARY = new Color(100, 116, 139);
    private final Color BACKGROUND = new Color(248, 250, 252);
    
    public ProjectViewDialog(Frame parent, Project project) {
        super(parent, "Détails du Projet", true);
        this.project = project;
        
        initializeUI();
    }
    
    private void initializeUI() {
        setSize(700, 750);
        setLocationRelativeTo(getParent());
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        // En-tête
        JPanel headerPanel = createHeaderPanel();
        
        // Contenu avec scroll
        JScrollPane scrollPane = new JScrollPane(createContentPanel());
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        // Bouton fermer
        JPanel buttonPanel = createButtonPanel();
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel( project.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT_PRIMARY);
       
       
        // Plus de badge de statut - tous les projets sont automatiquement approuvés
        panel.add(titleLabel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createContentPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        
        // Section Informations de base
        panel.add(createSectionTitle("Informations générales"));
        panel.add(createInfoCard(
            "Type de projet", project.getType().getDisplayName(),
            "Département", project.getDepartment(),
            "Année", String.valueOf(project.getYear()),
            "Semestre", project.getSemester() != null ? project.getSemester() : "N/A"
        ));
        
        panel.add(Box.createVerticalStrut(20));
        
        // Section Description
        panel.add(createSectionTitle("Description"));
        panel.add(createDescriptionCard());
        
        panel.add(Box.createVerticalStrut(20));
        
        // Section Auteur
        panel.add(createSectionTitle("Auteur"));
        panel.add(createAuthorCard());
        
        panel.add(Box.createVerticalStrut(20));
        
        // Section Lien Git
        panel.add(createSectionTitle("Repository"));
        panel.add(createGitLinkCard());
        
        panel.add(Box.createVerticalStrut(20));
        
        // Section Technologies
        if (project.getTechnologies() != null && !project.getTechnologies().isEmpty()) {
            panel.add(createSectionTitle("Technologies utilisées"));
            panel.add(createTagsPanel(project.getTechnologies(), PRIMARY_COLOR));
            panel.add(Box.createVerticalStrut(20));
        }
        
        // Section Tags
        if (project.getTags() != null && !project.getTags().isEmpty()) {
            panel.add(createSectionTitle("Tags"));
            panel.add(createTagsPanel(project.getTags(), new Color(139, 92, 246)));
            panel.add(Box.createVerticalStrut(20));
        }
        
        // Section Date de soumission
        panel.add(createSectionTitle("Date de soumission"));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy à HH:mm");
        panel.add(createSimpleInfoCard(project.getSubmissionDate().format(formatter)));
        
        return panel;
    }
    
    private JLabel createSectionTitle(String title) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
    
    private JPanel createInfoCard(String... labelValuePairs) {
        JPanel card = new JPanel(new GridLayout(labelValuePairs.length / 2, 2, 20, 15));
        card.setBackground(BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        for (int i = 0; i < labelValuePairs.length; i += 2) {
            JPanel itemPanel = new JPanel(new BorderLayout());
            itemPanel.setBackground(BACKGROUND);
            
            JLabel label = new JLabel(labelValuePairs[i]);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            label.setForeground(TEXT_SECONDARY);
            
            JLabel value = new JLabel(labelValuePairs[i + 1]);
            value.setFont(new Font("Segoe UI", Font.BOLD, 14));
            value.setForeground(TEXT_PRIMARY);
            
            itemPanel.add(label, BorderLayout.NORTH);
            itemPanel.add(value, BorderLayout.CENTER);
            
            card.add(itemPanel);
        }
        
        return card;
    }
    
    private JPanel createDescriptionCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextArea textArea = new JTextArea(project.getDescription());
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textArea.setForeground(TEXT_PRIMARY);
        textArea.setBackground(BACKGROUND);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);
        
        card.add(textArea, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createAuthorCard() {
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBackground(BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Icône
        JLabel iconLabel = new JLabel("👤");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        
        // Informations
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 0, 5));
        infoPanel.setBackground(BACKGROUND);
        
        JLabel nameLabel = new JLabel(project.getAuthor().getFullName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nameLabel.setForeground(TEXT_PRIMARY);
        
        JLabel emailLabel = new JLabel(project.getAuthor().getEmail());
        emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        emailLabel.setForeground(TEXT_SECONDARY);
        
        JLabel roleLabel = new JLabel(project.getAuthor().getRole().getDisplayName());
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        roleLabel.setForeground(TEXT_SECONDARY);
        
        infoPanel.add(nameLabel);
        infoPanel.add(emailLabel);
        infoPanel.add(roleLabel);
        
        card.add(iconLabel, BorderLayout.WEST);
        card.add(infoPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createGitLinkCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel linkLabel = new JLabel("🔗 " + project.getGitLink());
        linkLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        linkLabel.setForeground(PRIMARY_COLOR);
        linkLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Copier le lien au clic
        linkLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                java.awt.datatransfer.StringSelection stringSelection = 
                    new java.awt.datatransfer.StringSelection(project.getGitLink());
                java.awt.Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(stringSelection, null);
                JOptionPane.showMessageDialog(ProjectViewDialog.this,
                    "Lien copié dans le presse-papiers!",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        card.add(linkLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createTagsPanel(java.util.List<String> items, Color color) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        for (String item : items) {
            JLabel tag = new JLabel("  " + item + "  ");
            tag.setFont(new Font("Segoe UI", Font.BOLD, 12));
            tag.setForeground(Color.WHITE);
            tag.setBackground(color);
            tag.setOpaque(true);
            tag.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
            panel.add(tag);
        }
        
        return panel;
    }
    
    private JPanel createSimpleInfoCard(String text) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(TEXT_PRIMARY);
        
        card.add(label, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBackground(Color.WHITE);
        
        JButton closeBtn = new JButton("Fermer");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        closeBtn.setBackground(PRIMARY_COLOR);
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.setPreferredSize(new Dimension(120, 40));
        closeBtn.addActionListener(e -> dispose());
        
        panel.add(closeBtn);
        
        return panel;
    }
}