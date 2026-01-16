package services;

import java.util.List;
import models.Project;
import models.User;


public class UserService extends BaseService {
    private static UserService instance;
    private AdminService adminService;
    private ProjectService projectService;
    private AuthService authService;

    private UserService() {
        super();
        initialize();
    }

    public static UserService getInstance() {
        if (instance == null) {
            instance = new UserService();
        }
        return instance;
    }

    // IMPLÉMENTATION MÉTHODE ABSTRAITE

    @Override
    protected void initialize() {
        this.adminService = AdminService.getInstance();
        this.projectService = ProjectService.getInstance();
        this.authService = AuthService.getInstance();
    }

    //  GESTION DU PROFIL

    public User getUserProfile(User user) {
        return adminService.getUserById(user.getId());
    }

    public boolean updateProfile(User user) {
        return adminService.updateUser(user);
    }

    public boolean changePassword(User user, String oldPassword, String newPassword) {
        if (!user.getPassword().equals(oldPassword)) {
            return false;
        }
        return adminService.resetPassword(user.getId(), newPassword);
    }

    // GESTION DES PROJETS

    public List<Project> getMyProjects(User user) {
        return projectService.getProjectsByUser(user);
    }



    public boolean submitProject(Project project) {
        if (project == null || project.getTitle() == null || project.getTitle().trim().isEmpty()) {
            return false;
        }
        return projectService.addProject(project);
    }

    public boolean updateMyProject(User user, Project project) {
        Project existingProject = projectService.getProjectById(project.getId());
        if (existingProject == null) {
            return false;
        }

        if (existingProject.getAuthor().getId() != user.getId()) {
            return false;
        }

        return projectService.updateProject(project);
    }

    public boolean deleteMyProject(User user, int projectId) {
        Project project = projectService.getProjectById(projectId);
        if (project == null) {
            return false;
        }

        if (project.getAuthor().getId() != user.getId()) {
            return false;
        }

        

        return projectService.deleteProject(projectId);
    }

    // CONSULTATION DES PROJETS

    public List<Project> browseApprovedProjects() {
        return projectService.getAllProjects();
    }

    public List<Project> searchApprovedProjects(String keyword) {
        return projectService.searchProjects(keyword);
    }

    public Project getProjectById(int projectId) {
        return projectService.getProjectById(projectId);
    }



    public int getMyProjectsCount(User user) {
        return projectService.getUserProjectsCount(user);
    }



    // controle de saisie

    public String validateProject(Project project) {
        if (project.getTitle() == null || project.getTitle().trim().isEmpty()) {
            return "Le titre du projet est obligatoire";
        }

        if (project.getTitle().length() < 5) {
            return "Le titre doit contenir au moins 5 caractères";
        }

        if (project.getDescription() == null || project.getDescription().trim().isEmpty()) {
            return "La description du projet est obligatoire";
        }

        if (project.getType() == null) {
            return "Le type de projet est obligatoire";
        }

        return null;
    }

    public String validatePassword(String newPassword) {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return "Le mot de passe ne peut pas être vide";
        }

        if (newPassword.length() < 6) {
            return "Le mot de passe doit contenir au moins 6 caractères";
        }

        return null;
    }

    public boolean validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }
}
