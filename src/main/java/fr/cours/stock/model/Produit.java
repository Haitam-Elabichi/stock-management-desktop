package fr.cours.stock.model;

import java.math.BigDecimal;

// Un produit de la table "produits"
public final class Produit {
    private final int id;
    private final String reference;
    private final String nom;
    private final BigDecimal prix;
    private final int seuil;
    private final int stock;

    public Produit(int id, String reference, String nom, BigDecimal prix, int seuil, int stock) {
        this.id = id;
        this.reference = reference;
        this.nom = nom;
        this.prix = prix;
        this.seuil = seuil;
        this.stock = stock;
    }

    public int getId() {
        return id;
    }

    public String getReference() {
        return reference;
    }

    public String getNom() {
        return nom;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public int getSeuil() {
        return seuil;
    }

    public int getStock() {
        return stock;
    }

    // Le produit est en alerte si le stock est inferieur ou egal au seuil
    public boolean estEnAlerte() {
        return stock <= seuil;
    }
}
