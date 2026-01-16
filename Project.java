package models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class Project {
    // ENCAPSULATION
    private int id;
    private String title;
    private String description;
    private ProjectType type;
    private String gitLink;
    private User author;
    private String department;
    private String semester;
    private int year;
    private LocalDateTime submissionDate;
    private List<String> technologies;
    private List<String> tags;

    public enum ProjectType {
        PFE("Projet de Fin d'Études"),
        SEMESTER("Projet de Semestre"),
        INTERNSHIP("Projet de Stage"),
        RESEARCH("Projet de Recherche"),
        OTHER("Autre");

        private final String displayName;

        ProjectType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Constructeurs
    public Project() {
        this.submissionDate = LocalDateTime.now();

        this.technologies = new ArrayList<>();
        this.tags = new ArrayList<>();
    }

    public Project(int id, String title, String description, ProjectType type, String gitLink, User author) {
        this();
        this.id = id;
        this.title = title;
        this.description = description;
        this.type = type;
        this.gitLink = gitLink;
        this.author = author;
    }

    //  GETTERS
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ProjectType getType() {
        return type;
    }

    public String getGitLink() {
        return gitLink;
    }

    public User getAuthor() {
        return author;
    }

    public String getDepartment() {
        return department;
    }

    public String getSemester() {
        return semester;
    }

    public int getYear() {
        return year;
    }

    public LocalDateTime getSubmissionDate() {
        return submissionDate;
    }

     
    public List<String> getTechnologies() {
        return technologies;
    }

    public List<String> getTags() {
        return tags;
    }

    //  SETTERS

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setType(ProjectType type) {
        this.type = type;
    }

    public void setGitLink(String gitLink) {
        this.gitLink = gitLink;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setSubmissionDate(LocalDateTime submissionDate) {
        this.submissionDate = submissionDate;
    }



    public void setTechnologies(List<String> technologies) {
        this.technologies = technologies;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }


    public void addTechnology(String technology) {
        if (technology != null && !technology.trim().isEmpty()) {
            this.technologies.add(technology);
        }
    }

    public void addTag(String tag) {
        if (tag != null && !tag.trim().isEmpty()) {
            this.tags.add(tag);
        }
    }
}
