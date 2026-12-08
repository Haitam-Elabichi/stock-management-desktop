package fr.cours.stock.model;

// Type d'un mouvement de stock : une entree ou une sortie
public enum TypeMouvement {
    ENTREE,
    SORTIE;

    // Renvoie la quantite a ajouter au stock (+ pour une entree, - pour une sortie)
    public int delta(int quantite) {
        if (this == ENTREE) {
            return quantite;
        } else {
            return -quantite;
        }
    }
}
