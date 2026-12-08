package fr.cours.stock.dao;

import fr.cours.stock.exception.MetierException;
import fr.cours.stock.model.Produit;
import java.sql.SQLException;
import java.util.List;

// Les operations sur la table "produits"
public interface ProduitDao {
    List<Produit> rechercher(String texte, boolean seulementAlertes) throws SQLException;

    void enregistrer(Produit produit) throws SQLException;

    void archiver(int id) throws SQLException, MetierException;
}
