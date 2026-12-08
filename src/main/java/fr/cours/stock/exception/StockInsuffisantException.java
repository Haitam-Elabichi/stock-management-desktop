package fr.cours.stock.exception;

// Erreur quand on veut sortir plus que le stock disponible
public final class StockInsuffisantException extends MetierException {
    public StockInsuffisantException(int disponible) {
        super("Stock insuffisant. Quantite disponible : " + disponible);
    }
}
