package database;

import models.Project;
import models.Project.ProjectType;
import models.User;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) pour la gestion des projets
 * Gère toutes les opérations CRUD sur la table projects
 */
public class ProjectDAO {
    
    private UserDAO userDAO = new UserDAO();
    
    // ========== CREATE - Ajouter un projet ==========
    
    /**
     * Ajouter un nouveau projet dans la base de données
     * @param project Le projet à ajouter
     * @return L'ID généré automatiquement, ou -1 en cas d'erreur
     */
    public int addProject(Project project) {
        String sql = "INSERT INTO projects (title, description, type, git_link, author_id, " +
                     "department, semester, year, submission_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Début de transaction
            
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            stmt.setString(1, project.getTitle());
            stmt.setString(2, project.getDescription());
            stmt.setString(3, project.getType().name());
            stmt.setString(4, project.getGitLink());
            stmt.setInt(5, project.getAuthor().getId());
            stmt.setString(6, project.getDepartment());
            stmt.setString(7, project.getSemester());
            stmt.setInt(8, project.getYear());
            stmt.setTimestamp(9, Timestamp.valueOf(project.getSubmissionDate()));
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    project.setId(generatedId);
                    
                    // Ajouter les technologies
                    if (project.getTechnologies() != null && !project.getTechnologies().isEmpty()) {
                        addTechnologies(conn, generatedId, project.getTechnologies());
                    }
                    
                    // Ajouter les tags
                    if (project.getTags() != null && !project.getTags().isEmpty()) {
                        addTags(conn, generatedId, project.getTags());
                    }
                    
                    conn.commit(); // Validation de la transaction
                    System.out.println("Projet ajouté avec l'ID : " + generatedId);
                    return generatedId;
                }
            }
            
            conn.rollback();
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Erreur lors de l'ajout du projet : " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
        return -1;
    }
    
    /**
     * Ajouter les technologies d'un projet
     */
    private void addTechnologies(Connection conn, int projectId, List<String> technologies) throws SQLException {
        String sql = "INSERT INTO project_technologies (project_id, technology) VALUES (?, ?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        
        for (String tech : technologies) {
            stmt.setInt(1, projectId);
            stmt.setString(2, tech);
            stmt.addBatch();
        }
        
        stmt.executeBatch();
    }
    
    /**
     * Ajouter les tags d'un projet
     */
    private void addTags(Connection conn, int projectId, List<String> tags) throws SQLException {
        String sql = "INSERT INTO project_tags (project_id, tag) VALUES (?, ?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        
        for (String tag : tags) {
            stmt.setInt(1, projectId);
            stmt.setString(2, tag);
            stmt.addBatch();
        }
        
        stmt.executeBatch();
    }
    
    // ========== READ - Lire les projets ==========
    
    /**
     * Récupérer un projet par son ID
     */
    public Project getProjectById(int id) {
        String sql = "SELECT * FROM projects WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Project project = mapResultSetToProject(rs);
                
                // Charger les technologies et tags
                project.setTechnologies(getTechnologies(id));
                project.setTags(getTags(id));
                
                return project;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération du projet : " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Récupérer tous les projets
     */
    public List<Project> getAllProjects() {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM projects ORDER BY submission_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Project project = mapResultSetToProject(rs);
                
                // Charger les technologies et tags
                int projectId = project.getId();
                project.setTechnologies(getTechnologies(projectId));
                project.setTags(getTags(projectId));
                
                projects.add(project);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des projets : " + e.getMessage());
            e.printStackTrace();
        }
        
        return projects;
    }
    
    /**
     * Récupérer les projets d'un utilisateur
     */
    public List<Project> getProjectsByUser(int userId) {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM projects WHERE author_id = ? ORDER BY submission_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Project project = mapResultSetToProject(rs);
                
                int projectId = project.getId();
                project.setTechnologies(getTechnologies(projectId));
                project.setTags(getTags(projectId));
                
                projects.add(project);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des projets de l'utilisateur : " + e.getMessage());
            e.printStackTrace();
        }
        
        return projects;
    }
    
    /**
     * Récupérer les projets par type
     */
    public List<Project> getProjectsByType(ProjectType type) {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM projects WHERE type = ? ORDER BY submission_date DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, type.name());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Project project = mapResultSetToProject(rs);
                
                int projectId = project.getId();
                project.setTechnologies(getTechnologies(projectId));
                project.setTags(getTags(projectId));
                
                projects.add(project);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des projets par type : " + e.getMessage());
            e.printStackTrace();
        }
        
        return projects;
    }
    
    /**
     * Rechercher des projets par mot-clé
     */
    public List<Project> searchProjects(String keyword) {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM projects WHERE title LIKE ? OR description LIKE ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Project project = mapResultSetToProject(rs);
                
                int projectId = project.getId();
                project.setTechnologies(getTechnologies(projectId));
                project.setTags(getTags(projectId));
                
                projects.add(project);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche de projets : " + e.getMessage());
            e.printStackTrace();
        }
        
        return projects;
    }
    
    /**
     * Récupérer les technologies d'un projet
     */
    private List<String> getTechnologies(int projectId) {
        List<String> technologies = new ArrayList<>();
        String sql = "SELECT technology FROM project_technologies WHERE project_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, projectId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                technologies.add(rs.getString("technology"));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des technologies : " + e.getMessage());
        }
        
        return technologies;
    }
    
    /**
     * Récupérer les tags d'un projet
     */
    private List<String> getTags(int projectId) {
        List<String> tags = new ArrayList<>();
        String sql = "SELECT tag FROM project_tags WHERE project_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, projectId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                tags.add(rs.getString("tag"));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des tags : " + e.getMessage());
        }
        
        return tags;
    }
    
    // ========== UPDATE - Mettre à jour un projet ==========
    
    /**
     * Mettre à jour un projet existant
     */
    public boolean updateProject(Project project) {
        String sql = "UPDATE projects SET title = ?, description = ?, type = ?, git_link = ?, " +
                     "department = ?, semester = ?, year = ? WHERE id = ?";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setString(1, project.getTitle());
            stmt.setString(2, project.getDescription());
            stmt.setString(3, project.getType().name());
            stmt.setString(4, project.getGitLink());
            stmt.setString(5, project.getDepartment());
            stmt.setString(6, project.getSemester());
            stmt.setInt(7, project.getYear());
            stmt.setInt(8, project.getId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                // Supprimer les anciennes technologies et tags
                deleteTechnologies(conn, project.getId());
                deleteTags(conn, project.getId());
                
                // Ajouter les nouvelles technologies et tags
                if (project.getTechnologies() != null && !project.getTechnologies().isEmpty()) {
                    addTechnologies(conn, project.getId(), project.getTechnologies());
                }
                
                if (project.getTags() != null && !project.getTags().isEmpty()) {
                    addTags(conn, project.getId(), project.getTags());
                }
                
                conn.commit();
                System.out.println("✅ Projet mis à jour : " + project.getTitle());
                return true;
            }
            
            conn.rollback();
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("❌ Erreur lors de la mise à jour du projet : " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
        return false;
    }
    
    /**
     * Supprimer les technologies d'un projet
     */
    private void deleteTechnologies(Connection conn, int projectId) throws SQLException {
        String sql = "DELETE FROM project_technologies WHERE project_id = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, projectId);
        stmt.executeUpdate();
    }
    
    /**
     * Supprimer les tags d'un projet
     */
    private void deleteTags(Connection conn, int projectId) throws SQLException {
        String sql = "DELETE FROM project_tags WHERE project_id = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, projectId);
        stmt.executeUpdate();
    }
    
    // ========== DELETE - Supprimer un projet ==========
    
    /**
     * Supprimer un projet par son ID
     */
    public boolean deleteProject(int id) {
        String sql = "DELETE FROM projects WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("✅ Projet supprimé (ID: " + id + ")");
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la suppression du projet : " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // ========== UTILITAIRES ==========
    
    /**
     * Obtenir le nombre total de projets
     */
    public int getTotalProjectsCount() {
        String sql = "SELECT COUNT(*) FROM projects";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors du comptage des projets : " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Obtenir le nombre de projets d'un utilisateur
     */
    public int getUserProjectsCount(int userId) {
        String sql = "SELECT COUNT(*) FROM projects WHERE author_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur lors du comptage des projets : " + e.getMessage());
        }
        
        return 0;
    }
    
    // ========== MAPPING ==========
    
    /**
     * Convertir un ResultSet en objet Project
     */
    private Project mapResultSetToProject(ResultSet rs) throws SQLException {
        Project project = new Project();
        
        project.setId(rs.getInt("id"));
        project.setTitle(rs.getString("title"));
        project.setDescription(rs.getString("description"));
        project.setType(ProjectType.valueOf(rs.getString("type")));
        project.setGitLink(rs.getString("git_link"));
        project.setDepartment(rs.getString("department"));
        project.setSemester(rs.getString("semester"));
        project.setYear(rs.getInt("year"));
        
        Timestamp submissionTimestamp = rs.getTimestamp("submission_date");
        if (submissionTimestamp != null) {
            project.setSubmissionDate(submissionTimestamp.toLocalDateTime());
        }
        
        // Récupérer l'auteur
        int authorId = rs.getInt("author_id");
        User author = userDAO.getUserById(authorId);
        project.setAuthor(author);
        
        return project;
    }
}
