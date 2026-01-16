package services;

import database.UserDAO;
import models.User;


public class AuthService extends BaseService {
    private static AuthService instance;
    private AdminService adminService;
    private UserDAO userDAO;
    private User currentUser;

    private AuthService() {
        super();
        initialize();
    }

    public static AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    // IMPLÉMENTATION MÉTHODE ABSTRAITE

    @Override
    protected void initialize() {
        this.adminService = AdminService.getInstance();
        this.userDAO = new UserDAO();
    }




    public User login(String username, String password) {
        // Récupérer l'utilisateur par username depuis la BD
        User user = userDAO.getUserByUsername(username);
        
        if (user != null && user.getPassword().equals(password)) {
            // Vérifier si l'utilisateur est actif
            if (!user.isActive()) {
                return null;
            }

            currentUser = user;
            return user;
        }

        return null;
    }


    public User loginWithEmail(String email, String password) {
        // Récupérer l'utilisateur par email depuis la BD
        User user = userDAO.getUserByEmail(email);
        
        if (user != null && user.getPassword().equals(password)) {
            // Vérifier si l'utilisateur est actif
            if (!user.isActive()) {
                return null;
            }

            currentUser = user;
            return user;
        }

        return null;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public boolean isProfessor() {
        return currentUser != null && currentUser.isProfessor();
    }

    public boolean isStudent() {
        return currentUser != null && currentUser.isStudent();
    }

    public boolean changePassword(String oldPassword, String newPassword) {
        if (currentUser == null) {
            return false;
        }

        if (!currentUser.getPassword().equals(oldPassword)) {
            return false;
        }

        return adminService.resetPassword(currentUser.getId(), newPassword);
    }
}