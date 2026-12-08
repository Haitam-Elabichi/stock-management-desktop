package fr.cours.stock.exception;

// Erreur "metier" : une regle de l'application n'est pas respectee
public class MetierException extends Exception {
    public MetierException(String message) {
        super(message);
    }
}
