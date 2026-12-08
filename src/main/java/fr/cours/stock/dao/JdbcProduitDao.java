package fr.cours.stock.dao;

import fr.cours.stock.config.Database;
import fr.cours.stock.exception.MetierException;
import fr.cours.stock.model.Produit;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Implementation de ProduitDao avec JDBC (MySQL)
public final class JdbcProduitDao implements ProduitDao {

    @Override
    public List<Produit> rechercher(String texte, boolean seulementAlertes) throws SQLException {
        String sql = "SELECT id, reference, nom, prix, seuil, stock FROM produits "
                + "WHERE actif = 1 AND (reference LIKE ? OR nom LIKE ?)";
        if (seulementAlertes) {
            sql = sql + " AND stock <= seuil";
        }
        sql = sql + " ORDER BY nom";

        List<Produit> liste = new ArrayList<>();

        try (Connection c = Database.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + texte + "%");
            ps.setString(2, "%" + texte + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produit p = new Produit(
                            rs.getInt("id"),
                            rs.getString("reference"),
                            rs.getString("nom"),
                            rs.getBigDecimal("prix"),
                            rs.getInt("seuil"),
                            rs.getInt("stock"));
                    liste.add(p);
                }
            }
        }
        return liste;
    }

    @Override
    public void enregistrer(Produit produit) throws SQLException {
        try (Connection c = Database.ouvrir()) {
            if (produit.getId() == 0) {
                // Nouveau produit : INSERT (le stock commence a 0)
                String sql = "INSERT INTO produits (reference, nom, prix, seuil) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, produit.getReference());
                    ps.setString(2, produit.getNom());
                    ps.setBigDecimal(3, produit.getPrix());
                    ps.setInt(4, produit.getSeuil());
                    ps.executeUpdate();
                }
            } else {
                // Produit existant : UPDATE (on ne touche pas au stock ici)
                String sql = "UPDATE produits SET reference = ?, nom = ?, prix = ?, seuil = ? WHERE id = ?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, produit.getReference());
                    ps.setString(2, produit.getNom());
                    ps.setBigDecimal(3, produit.getPrix());
                    ps.setInt(4, produit.getSeuil());
                    ps.setInt(5, produit.getId());
                    ps.executeUpdate();
                }
            }
        }
    }

    @Override
    public void archiver(int id) throws SQLException, MetierException {
        // On ne supprime pas le produit, on le met juste "inactif"
        // Regle : on peut archiver seulement si le stock est a 0
        String sql = "UPDATE produits SET actif = 0 WHERE id = ? AND stock = 0 AND actif = 1";
        try (Connection c = Database.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            int lignes = ps.executeUpdate();
            if (lignes == 0) {
                throw new MetierException("Archivage impossible : le stock doit etre a 0.");
            }
        }
    }
}
