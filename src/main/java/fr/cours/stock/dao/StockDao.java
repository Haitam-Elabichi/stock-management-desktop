package fr.cours.stock.dao;

import fr.cours.stock.exception.MetierException;
import fr.cours.stock.model.Mouvement;
import fr.cours.stock.model.TypeMouvement;
import java.sql.SQLException;
import java.util.List;

// Les operations sur le stock et la table "mouvements"
public interface StockDao {
    void appliquer(int produitId, TypeMouvement type, int quantite, String motif)
            throws SQLException, MetierException;

    List<Mouvement> historique(int produitId) throws SQLException;
}
