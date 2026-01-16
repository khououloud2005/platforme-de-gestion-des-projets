package models;

import java.time.LocalDateTime;

/**
 * Classe User
 * SIMPLE et compatible avec l'UI
 */
public class User {
    // ENCAPSULATION
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String department;
    private String niveau;
    private LocalDateTime registrationDate;
    private boolean isActive;


    private String username;
    private String password;
    private UserRole role;
    private String profilePicture;

    public enum UserRole {
        STUDENT("Étudiant"),
        PROFESSOR("Professeur"),
        ADMIN("Administrateur");

        private String displayName;

        UserRole(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Constructeurs
    public User() {
        this.registrationDate = LocalDateTime.now();
        this.isActive = true;
    }

    public User(int id, String username, String email, String password, UserRole role) {
        //super();
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // GETTERS

    public int getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public String getNiveau() {
        return niveau;
    }

    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }

    public boolean isActive() {
        return isActive;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public UserRole getRole() {
        return role;
    }

    public String getProfilePicture() {
        return profilePicture;
    }


    //  SETTERS

    public void setId(int id) {
        this.id = id;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public void setProfilePicture(String profilePicture) {
        this.profilePicture = profilePicture;
    }


    public String getFullName() {
        if (firstName == null || lastName == null) {
            return "";
        }
        return firstName + " " + lastName;
    }



    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public boolean isProfessor() {
        return role == UserRole.PROFESSOR;
    }

    public boolean isStudent() {
        return role == UserRole.STUDENT;
    }

    // IMPLÉMENTATION DE LA MÉTHODE ABSTRAITE


    public String getRoleDescription() {
        if (role != null)
            return role.getDisplayName();
        else
            return "";

    }
    //utiliser pour le test
    @Override
    public String toString() {
        return "User{" +
                "id=" + getId() +
                ", username='" + username + '\'' +
                ", email='" + getEmail() + '\'' +
                ", role=" + role +
                ", fullName='" + getFullName() + '\'' +
                '}';
    }
}