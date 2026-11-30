package testjdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TestJDBC {
    public static void main(String[] args) {
        
        String url = "jdbc:mysql://localhost:3306/isimm_lab2";
        String user = "root";      
        String password = "root";      
        
        try {
            // 1. Charger le driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 2. Se connecter (le try-with-resources ferme 'conn' automatiquement)
            try (Connection conn = DriverManager.getConnection(url, user, password)) {
                System.out.println("Connexion réussie !\n");

                // =========================================================
                // ASTUCE : RÉINITIALISATION DE LA TABLE POUR LE TEST
                // =========================================================
                try (Statement stmtInit = conn.createStatement()) {
                    // On vide la table (TRUNCATE remet aussi l'ID auto-incrémenté à 1)
                    stmtInit.executeUpdate("TRUNCATE TABLE students");
                    // On réinsère les 4 étudiants de base
                    stmtInit.executeUpdate("INSERT INTO students (name, section, grade) VALUES "
                            + "('Ali', 'GL', 15.5), "
                            + "('Sarra', 'GL', 12.0), "
                            + "('Youssef', 'RT', 14.0), "
                            + "('Meriem', 'RT', 17.0)");
                    System.out.println("--- Base de données réinitialisée avec succès ---\n");
                }
                // =========================================================

                // --- ÉTAPE 2. SELECT avec Statement ---
                System.out.println("--- 2. Liste complète ---");
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT * FROM students")) {
                    
                    while (rs.next()) {
                        System.out.printf("ID: %d | Nom: %-10s | Section: %s | Note: %.2f%n",
                                rs.getInt("id"), rs.getString("name"), rs.getString("section"), rs.getDouble("grade"));
                    }
                }

                // --- ÉTAPE 3. SELECT avec PreparedStatement (Filtre GL) ---
                System.out.println("\n--- 3. Étudiants de la section GL ---");
                String sqlFilter = "SELECT * FROM students WHERE section = ?";
                try (PreparedStatement pstmtSelect = conn.prepareStatement(sqlFilter)) {
                    
                    // Remplacement du premier '?' par 'GL'
                    pstmtSelect.setString(1, "GL"); 

                    try (ResultSet rsGL = pstmtSelect.executeQuery()) {
                        while (rsGL.next()) {
                            System.out.printf("ID: %d | Nom: %-10s | Note: %.2f%n",
                                    rsGL.getInt("id"), rsGL.getString("name"), rsGL.getDouble("grade"));
                        }
                    }
                }

                // --- ÉTAPE 4. Modifications (INSERT, UPDATE, DELETE) ---
                System.out.println("\n--- 4. Modifications ---");
                
                // A. INSERT (Ajout de Amine)
                String sqlInsert = "INSERT INTO students (name, section, grade) VALUES (?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                    pstmt.setString(1, "Amine");
                    pstmt.setString(2, "GL");
                    pstmt.setDouble(3, 13.5);
                    int rows = pstmt.executeUpdate();
                    System.out.println("INSERT : " + rows + " ligne(s) ajoutée(s).");
                }

                // B. UPDATE (Modification de la note d'Ali)
                String sqlUpdate = "UPDATE students SET grade = ? WHERE name = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
                    pstmt.setDouble(1, 16.0);
                    pstmt.setString(2, "Ali");
                    int rows = pstmt.executeUpdate();
                    System.out.println("UPDATE : " + rows + " ligne(s) modifiée(s).");
                }

                // C. DELETE (Suppression de Sarra)
                String sqlDelete = "DELETE FROM students WHERE name = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sqlDelete)) {
                    pstmt.setString(1, "Sarra");
                    int rows = pstmt.executeUpdate();
                    System.out.println("DELETE : " + rows + " ligne(s) supprimée(s).");
                }

                // --- ÉTAPE 5. Vérification finale ---
                System.out.println("\n--- 5. Table finale après modifications ---");
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT * FROM students")) {
                    
                    while (rs.next()) {
                        System.out.printf("ID: %d | Nom: %-10s | Section: %s | Note: %.2f%n",
                                rs.getInt("id"), rs.getString("name"), rs.getString("section"), rs.getDouble("grade"));
                    }
                }

            } catch (SQLException e) { 
                System.err.println("Erreur SQL : " + e.getMessage());
                e.printStackTrace();
            }
            
        } catch (ClassNotFoundException e) { 
            System.err.println("Erreur : Le driver MySQL est introuvable (problème de JAR).");
            e.printStackTrace();
        }
    }
}