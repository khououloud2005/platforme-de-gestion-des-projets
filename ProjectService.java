package services;

import database.ProjectDAO;
import models.Project;
import models.Project.ProjectType;
import models.User;
import java.util.List;
import java.util.stream.Collectors;


public class ProjectService extends BaseService {
    // DAO pour accéder à la base de données
    private ProjectDAO projectDAO;
    private static ProjectService instance;

    private ProjectService() {
        super();
        initialize();
    }

    public static ProjectService getInstance() {
        if (instance == null) {
            instance = new ProjectService();
        }
        return instance;
    }

    // IMPLÉMENTATION MÉTHODE ABSTRAITE

    @Override
    protected void initialize() {
        // Initialiser le DAO
        this.projectDAO = new ProjectDAO();
        
        // Vérifier si la base de données est vide et initialiser si nécessaire
        if (projectDAO.getTotalProjectsCount() == 0) {
            initializeDefaultProjects();
        }
    }
    

      //Créer les projets par défaut si la base est vide

    private void initializeDefaultProjects() {
        System.out.println("Initialisation des projets par défaut...");
        
        AdminService adminService = AdminService.getInstance();
        List<User> users = adminService.getAllUsers();

        if (users.size() >= 2) {
            User student1 = users.get(1);
            User student2 = users.get(2);

            Project project1 = new Project(0,
                    "Système de gestion de bibliothèque",
                    "Application web pour gérer les emprunts et retours de livres",
                    ProjectType.PFE,
                    "https://github.com/user/library-system",
                    student1);
            project1.setDepartment("Business intelligence");
            project1.setSemester("S2");
            project1.setYear(2024);
            project1.addTechnology("Java");
            project1.addTechnology("Spring Boot");
            projectDAO.addProject(project1);

            Project project2 = new Project(0,
                    "Application mobile de suivi sportif",
                    "Application Android pour tracker les activités sportives",
                    ProjectType.SEMESTER,
                    "https://github.com/user/fitness-tracker",
                    student1);
            project2.setDepartment("Business Intelligence");
            project2.setSemester("S1");
            project2.setYear(2024);
            projectDAO.addProject(project2);

            Project project3 = new Project(0,
                    "Plateforme e-learning interactive",
                    "Système complet de formation en ligne avec quiz",
                    ProjectType.PFE,
                    "https://github.com/user/elearning",
                    student2);
            project3.setDepartment("Finance");
            project3.setSemester("S2");
            project3.setYear(2024);
            projectDAO.addProject(project3);
            
            System.out.println("✅ Projets par défaut créés");
        }
    }


    public List<Project> getAllProjects() {
        return projectDAO.getAllProjects();
    }

    public Project getProjectById(int id) {
        return projectDAO.getProjectById(id);
    }

    public boolean addProject(Project project) {
        int generatedId = projectDAO.addProject(project);
        return generatedId > 0;
    }

    public boolean updateProject(Project updatedProject) {
        Project existingProject = getProjectById(updatedProject.getId());
        if (existingProject == null) {
            return false;
        }

        // Mettre à jour via le DAO
        return projectDAO.updateProject(updatedProject);
    }

    public boolean deleteProject(int projectId) {
        return projectDAO.deleteProject(projectId);
    }

    public List<Project> getProjectsByUser(User user) {
        return projectDAO.getProjectsByUser(user.getId());
    }

    public List<Project> getProjectsByDepartment(String department) {
        List<Project> allProjects = projectDAO.getAllProjects();
        return allProjects.stream()
                .filter(p -> p.getDepartment() != null &&
                        p.getDepartment().equalsIgnoreCase(department))
                .collect(Collectors.toList());
    }

    public List<Project> getProjectsByYear(int year) {
        List<Project> allProjects = projectDAO.getAllProjects();
        return allProjects.stream()
                .filter(p -> p.getYear() == year)
                .collect(Collectors.toList());
    }

    public List<Project> getProjectsByType(ProjectType type) {
        return projectDAO.getProjectsByType(type);
    }

    public List<Project> searchProjects(String keyword) {
        return projectDAO.searchProjects(keyword);
    }

    public int getTotalProjectsCount() {
        return projectDAO.getTotalProjectsCount();
    }

    public int getUserProjectsCount(User user) {
        return projectDAO.getUserProjectsCount(user.getId());
    }
}