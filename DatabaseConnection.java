package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe de gestion de la connexion à la base de données SQL Server
 * AVEC AUTHENTIFICATION WINDOWS (integratedSecurity=true)
 */
public class DatabaseConnection {
    
    private static final String SERVER = "AFNENE-PC\\MSSQLSERVER01";
    private static final String PORT = "1433";
    private static final String DATABASE = "UniProjects";

    private static final String URL =
        "jdbc:sqlserver://" + SERVER + ":" + PORT + ";" +
        "databaseName=" + DATABASE + ";" +
        "integratedSecurity=true;" +
        "encrypt=false;" +
        "trustServerCertificate=true;";

    static {
        try {
            System.loadLibrary("sqljdbc_auth");
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (Exception e) {
            throw new RuntimeException("Erreur chargement driver SQL Server", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
    
    /**
     * Tester la connexion à la base de données
     * Méthode utile pour vérifier la configuration
     * 
     * @return true si la connexion est réussie, false sinon
     */
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            boolean isValid = conn.isValid(5); // Timeout de 5 secondes
            
            if (isValid) {
                System.out.println("✅ Test de connexion réussi !");
                System.out.println("   Serveur : " + SERVER);
                System.out.println("   Base de données : " + DATABASE);
                System.out.println("   Utilisateur Windows : " + System.getProperty("user.name"));
                return true;
            } else {
                System.out.println("❌ Connexion invalide");
                return false;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Test de connexion échoué : " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Obtenir les informations de connexion
     * Utile pour le debugging
     */
    /*public static String getConnectionInfo() {
        return String.format(
            "Serveur: %s:%s | Base de données: %s | Utilisateur Windows: %s | Auth: Windows",
            SERVER, PORT, DATABASE, System.getProperty("user.name")
        );
    }*/
    
}