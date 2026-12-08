package fr.cours.stock.model;

import java.time.LocalDateTime;

// Une ligne de la table "mouvements" (historique du stock)
public final class Mouvement {
    private final long id;
    private final TypeMouvement type;
    private final int quantite;
    private final int stockApres;
    private final String motif;
    private final LocalDateTime date;

    public Mouvement(long id, TypeMouvement type, int quantite, int stockApres, String motif, LocalDateTime date) {
        this.id = id;
        this.type = type;
        this.quantite = quantite;
        this.stockApres = stockApres;
        this.motif = motif;
        this.date = date;
    }

    public long getId() {
        return id;
    }

    public TypeMouvement getType() {
        return type;
    }

    public int getQuantite() {
        return quantite;
    }

    public int getStockApres() {
        return stockApres;
    }

    public String getMotif() {
        return motif;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
