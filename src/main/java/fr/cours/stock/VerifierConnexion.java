package fr.cours.stock;

import fr.cours.stock.config.Database;
import java.sql.*;

public final class VerifierConnexion {
    public static void main(String[] args) {
        try (Connection c = Database.ouvrir();
             PreparedStatement q = c.prepareStatement("SELECT DATABASE()");
             ResultSet r = q.executeQuery()) {
            r.next();
            System.out.println("Connexion reussie : " + r.getString(1));
        } catch (SQLException e) {
            System.err.println("SQLState : " + e.getSQLState());
            System.err.println("Code : " + e.getErrorCode());
            System.err.println(e.getMessage());
        }
    }
}