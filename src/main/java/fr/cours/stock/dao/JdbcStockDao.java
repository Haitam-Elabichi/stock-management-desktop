package fr.cours.stock.dao;

import fr.cours.stock.config.Database;
import fr.cours.stock.exception.MetierException;
import fr.cours.stock.exception.StockInsuffisantException;
import fr.cours.stock.model.Mouvement;
import fr.cours.stock.model.TypeMouvement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Implementation de StockDao avec JDBC (MySQL)
public final class JdbcStockDao implements StockDao {

    @Override
    public void appliquer(int produitId, TypeMouvement type, int quantite, String motif)
            throws SQLException, MetierException {

        try (Connection c = Database.ouvrir()) {
            // Transaction : UPDATE du stock + INSERT du mouvement ensemble
            c.setAutoCommit(false);
            try {
                // 1. Lire le stock actuel (FOR UPDATE bloque la ligne pendant la transaction)
                int stockActuel;
                String sqlLire = "SELECT stock FROM produits WHERE id = ? AND actif = 1 FOR UPDATE";
                try (PreparedStatement ps = c.prepareStatement(sqlLire)) {
                    ps.setInt(1, produitId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new MetierException("Produit introuvable.");
                        }
                        stockActuel = rs.getInt("stock");
                    }
                }

                // 2. Calculer le nouveau stock
                int nouveauStock = stockActuel + type.delta(quantite);
                if (nouveauStock < 0) {
                    throw new StockInsuffisantException(stockActuel);
                }

                // 3. Mettre a jour le stock du produit
                String sqlUpdate = "UPDATE produits SET stock = ? WHERE id = ?";
                try (PreparedStatement ps = c.prepareStatement(sqlUpdate)) {
                    ps.setInt(1, nouveauStock);
                    ps.setInt(2, produitId);
                    ps.executeUpdate();
                }

                // 4. Ajouter la ligne dans l'historique
                String sqlInsert = "INSERT INTO mouvements (produit_id, type, quantite, stock_apres, motif) "
                        + "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sqlInsert)) {
                    ps.setInt(1, produitId);
                    ps.setString(2, type.name());
                    ps.setInt(3, quantite);
                    ps.setInt(4, nouveauStock);
                    ps.setString(5, motif);
                    ps.executeUpdate();
                }

                c.commit();
            } catch (SQLException | MetierException e) {
                // En cas d'erreur, on annule tout
                c.rollback();
                throw e;
            }
        }
    }

    @Override
    public List<Mouvement> historique(int produitId) throws SQLException {
        String sql = "SELECT id, type, quantite, stock_apres, motif, cree_le FROM mouvements "
                + "WHERE produit_id = ? ORDER BY id DESC";
        List<Mouvement> liste = new ArrayList<>();

        try (Connection c = Database.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, produitId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Mouvement m = new Mouvement(
                            rs.getLong("id"),
                            TypeMouvement.valueOf(rs.getString("type")),
                            rs.getInt("quantite"),
                            rs.getInt("stock_apres"),
                            rs.getString("motif"),
                            rs.getTimestamp("cree_le").toLocalDateTime());
                    liste.add(m);
                }
            }
        }
        return liste;
    }
}
