package models;

//import java.time.LocalDateTime;

/**
 * Classe abstraite Person - SIMPLE et FACILE
 * Contient les attributs communs pour tous les utilisateurs
 */
/*public abstract class Person {
    // ENCAPSULATION : attributs privés
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String department;
    private String niveau;  // ← AJOUT : Attribut niveau
    private LocalDateTime registrationDate;
    private boolean isActive;

    // Constructeur
    public Person() {
        this.registrationDate = LocalDateTime.now();
        this.isActive = true;
    }

    // ========== GETTERS ==========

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

    // ← AJOUT : Getter pour niveau
    public String getNiveau() {
        return niveau;
    }

    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }

    public boolean isActive() {
        return isActive;
    }

    // ========== SETTERS ==========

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

    // ← AJOUT : Setter pour niveau
    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }*/

    // ========== MÉTHODES CONCRÈTES ==========

    /**
     * Retourne le nom complet
     */
    /*public String getFullName() {
        if (firstName == null || lastName == null) {
            return "";
        }
        return firstName + " " + lastName;
    }

    // ========== MÉTHODE ABSTRAITE ==========
    // Les classes qui héritent DOIVENT implémenter cette méthode

    public abstract String getRoleDescription();
}*/