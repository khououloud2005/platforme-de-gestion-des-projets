package services;

import database.UserDAO;
import models.User;
import models.User.UserRole;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


public class AdminService extends BaseService {
    // DAO pour accéder à la base de données
    private UserDAO userDAO;
    private static AdminService instance;

    // Constructeur privé (Singleton)
    private AdminService() {
        super();
        initialize();
    }

    public static AdminService getInstance() {
        if (instance == null) {
            instance = new AdminService();
        }
        return instance;
    }

    // IMPLÉMENTATION MÉTHODE ABSTRAITE

    @Override
    protected void initialize() {
        // Initialiser le DAO
        this.userDAO = new UserDAO();
        
        // Vérifier si la base de données est vide et initialiser si nécessaire
        if (userDAO.getTotalUsersCount() == 0) {
            initializeDefaultUsers();
        }
    }
    
    /**
     * Créer les utilisateurs par défaut si la base est vide
     */
    private void initializeDefaultUsers() {
        System.out.println("📝 Initialisation des utilisateurs par défaut...");
        
        User admin = new User(0, "admin", "ahmed.BenSalem.2024@ihec.ucar.tn", "admin123", UserRole.ADMIN);
        admin.setFirstName("Ahmed");
        admin.setLastName("Ben Salem");
        admin.setDepartment("Administration");
        userDAO.addUser(admin);

        User student1 = new User(0, "ahmed.mohamed", "ahmed.mohamed.2024@ihec.ucar.tn", "pass123", UserRole.STUDENT);
        student1.setFirstName("Ahmed");
        student1.setLastName("Mohamed");
        student1.setDepartment("2BI");
        userDAO.addUser(student1);

        User student2 = new User(0, "fatma.ben", "fatma.ben.2024@ihec.ucar.tn", "pass123", UserRole.STUDENT);
        student2.setFirstName("Fatma");
        student2.setLastName("Ben Ali");
        student2.setDepartment("3Fin");
        userDAO.addUser(student2);

        User prof1 = new User(0, "prof.karim", "karim.prof.2024@ihec.ucar.tn", "pass123", UserRole.PROFESSOR);
        prof1.setFirstName("Karim");
        prof1.setLastName("Trabelsi");
        prof1.setDepartment("Professeur");
        userDAO.addUser(prof1);
        
        System.out.println("✅ Utilisateurs par défaut créés");
    }



    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    public User getUserById(int id) {
        return userDAO.getUserById(id);
    }

    public boolean addUser(User user) {
        // Vérifier si le username ou email existe déjà
        if (isUsernameExists(user.getUsername()) || isEmailExists(user.getEmail())) {
            return false;
        }
        
        // Ajouter l'utilisateur via le DAO
        int generatedId = userDAO.addUser(user);
        return generatedId > 0;
    }

    public boolean updateUser(User updatedUser) {
        User existingUser = getUserById(updatedUser.getId());
        if (existingUser == null) {
            return false;
        }

        // Vérifier l'unicité du username
        if (!existingUser.getUsername().equals(updatedUser.getUsername())
                && isUsernameExists(updatedUser.getUsername())) {
            return false;
        }

        // Vérifier l'unicité de l'email
        if (!existingUser.getEmail().equals(updatedUser.getEmail())
                && isEmailExists(updatedUser.getEmail())) {
            return false;
        }

        // Mettre à jour via le DAO
        return userDAO.updateUser(updatedUser);
    }

    public boolean deleteUser(int userId) {
        return userDAO.deleteUser(userId);
    }

    public boolean toggleUserStatus(int userId) {
        User user = getUserById(userId);
        if (user != null) {
            user.setActive(!user.isActive());
            return userDAO.updateUser(user);
        }
        return false;
    }

    public List<User> searchUsers(String searchTerm) {
        return userDAO.searchUsers(searchTerm);
    }

    public List<User> getUsersByRole(UserRole role) {
        return userDAO.getUsersByRole(role);
    }

    public List<User> getUsersByDepartment(String department) {
        List<User> allUsers = userDAO.getAllUsers();
        return allUsers.stream()
                .filter(u -> u.getDepartment() != null && u.getDepartment().equalsIgnoreCase(department))
                .collect(Collectors.toList());
    }

    public List<User> getUsersByStatus(boolean isActive) {
        List<User> allUsers = userDAO.getAllUsers();
        return allUsers.stream()
                .filter(u -> u.isActive() == isActive)
                .collect(Collectors.toList());
    }

    public int getTotalUsersCount() {
        return userDAO.getTotalUsersCount();
    }

    public int getUserCountByRole(UserRole role) {
        List<User> usersByRole = userDAO.getUsersByRole(role);
        return usersByRole.size();
    }

    public int getActiveUsersCount() {
        return getUsersByStatus(true).size();
    }

    public int getInactiveUsersCount() {
        return getUsersByStatus(false).size();
    }

    public boolean resetPassword(int userId, String newPassword) {
        User user = getUserById(userId);
        if (user != null) {
            user.setPassword(newPassword);
            return userDAO.updateUser(user);
        }
        return false;
    }

    public List<String> getAllDepartments() {
        List<User> allUsers = userDAO.getAllUsers();
        return allUsers.stream()
                .map(User::getDepartment)
                .filter(d -> d != null && !d.isEmpty())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // ========== MÉTHODES PRIVÉES ==========

    private boolean isUsernameExists(String username) {
        return userDAO.usernameExists(username);
    }

    private boolean isEmailExists(String email) {
        return userDAO.emailExists(email);
    }
}