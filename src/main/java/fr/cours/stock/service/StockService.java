package fr.cours.stock.service;

import fr.cours.stock.dao.ProduitDao;
import fr.cours.stock.dao.StockDao;
import fr.cours.stock.exception.MetierException;
import fr.cours.stock.model.Mouvement;
import fr.cours.stock.model.Produit;
import fr.cours.stock.model.TypeMouvement;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

// Le service verifie les regles avant d'appeler les DAO
public final class StockService {
    private final ProduitDao produits;
    private final StockDao stock;

    public StockService(ProduitDao produits, StockDao stock) {
        this.produits = produits;
        this.stock = stock;
    }

    public List<Produit> rechercher(String texte, boolean seulementAlertes) throws SQLException {
        if (texte == null) {
            texte = "";
        }
        return produits.rechercher(texte.trim(), seulementAlertes);
    }

    public void enregistrer(Produit p) throws SQLException, MetierException {
        if (p.getReference() == null || p.getReference().isBlank()) {
            throw new MetierException("La reference est obligatoire.");
        }
        if (p.getReference().length() > 20) {
            throw new MetierException("La reference doit avoir 20 caracteres maximum.");
        }
        if (p.getNom() == null || p.getNom().isBlank()) {
            throw new MetierException("Le nom est obligatoire.");
        }
        if (p.getPrix() == null || p.getPrix().compareTo(BigDecimal.ZERO) <= 0) {
            throw new MetierException("Le prix doit etre superieur a 0.");
        }
        if (p.getSeuil() < 0) {
            throw new MetierException("Le seuil ne peut pas etre negatif.");
        }
        produits.enregistrer(p);
    }

    public void archiver(int id) throws SQLException, MetierException {
        produits.archiver(id);
    }

    public void mouvement(int produitId, TypeMouvement type, int quantite, String motif)
            throws SQLException, MetierException {
        if (quantite <= 0) {
            throw new MetierException("La quantite doit etre superieure a 0.");
        }
        if (motif == null || motif.isBlank()) {
            throw new MetierException("Le motif est obligatoire.");
        }
        if (motif.length() > 150) {
            throw new MetierException("Le motif doit avoir 150 caracteres maximum.");
        }
        stock.appliquer(produitId, type, quantite, motif.trim());
    }

    public List<Mouvement> historique(int produitId) throws SQLException {
        return stock.historique(produitId);
    }
}
