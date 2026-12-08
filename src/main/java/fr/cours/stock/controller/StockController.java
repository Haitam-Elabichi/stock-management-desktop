package fr.cours.stock.controller;

import fr.cours.stock.exception.MetierException;
import fr.cours.stock.model.*;
import fr.cours.stock.service.StockService;
import fr.cours.stock.view.StockFrame;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.concurrent.*;
import java.util.function.Consumer;
import javax.swing.*;

/** Controleur : relie les clics de la vue aux methodes du service. */
public final class StockController {
    private final StockFrame vue;
    private final StockService service;

    public StockController(StockFrame vue, StockService service) {
        this.vue = vue;
        this.service = service;
        vue.bouton("Nouveau").addActionListener(e -> vue.nouveau());
        vue.bouton("Rechercher").addActionListener(e -> rafraichir());
        vue.bouton("Actualiser").addActionListener(e -> rafraichir());
        vue.bouton("Enregistrer").addActionListener(e -> enregistrer());
        vue.bouton("Archiver").addActionListener(e -> archiver());
        vue.bouton("Entree").addActionListener(e -> mouvement(TypeMouvement.ENTREE));
        vue.bouton("Sortie").addActionListener(e -> mouvement(TypeMouvement.SORTIE));
        vue.bouton("Historique").addActionListener(e -> historique());
        rafraichir();
    }

    /** Lance la tache en arriere-plan (SwingWorker) puis traite le resultat sur le thread graphique. */
    private <T> void executer(Callable<T> tache, Consumer<T> succes) {
        vue.occupee(true);
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception {
                return tache.call();
            }

            @Override protected void done() {
                vue.occupee(false);
                try { succes.accept(get()); }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    vue.erreur("Traitement interrompu.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof MetierException) {
                        vue.erreur(cause.getMessage());
                    } else if (cause instanceof SQLException sql
                            && sql.getErrorCode() == 1062) {
                        vue.erreur("Cette reference existe deja.");
                    } else {
                        cause.printStackTrace();
                        vue.erreur("Erreur technique. Consultez la console.");
                    }
                }
            }
        }.execute();
    }

    private void rafraichir() {
        String texte = vue.texteRecherche();
        boolean alerte = vue.seulementAlertes();
        executer(() -> service.rechercher(texte, alerte), vue::afficher);
    }

    private void enregistrer() {
        try {
            Produit p = vue.lireFormulaire();
            executer(() -> { service.enregistrer(p); return true; },
                    ok -> rafraichir());
        } catch (NumberFormatException e) {
            vue.erreur("Prix decimal et seuil entier attendus.");
        }
    }

    private Produit selection() {
        Produit p = vue.selection();
        if (p == null) vue.erreur("Selectionnez une ligne du tableau.");
        return p;
    }

    private void archiver() {
        Produit p = selection();
        if (p != null && vue.confirmerArchivage(p)) {
            executer(() -> { service.archiver(p.getId()); return true; },
                    ok -> rafraichir());
        }
    }

    private void mouvement(TypeMouvement type) {
        Produit p = selection();
        if (p == null) return;
        JTextField quantite = new JTextField();
        JTextField motif = new JTextField();
        JPanel panneau = new JPanel(new GridLayout(0, 1, 5, 5));
        panneau.add(new JLabel("Quantite strictement positive"));
        panneau.add(quantite);
        panneau.add(new JLabel("Motif obligatoire")); panneau.add(motif);
        int choix = JOptionPane.showConfirmDialog(vue, panneau,
                type + " - " + p.getReference(), JOptionPane.OK_CANCEL_OPTION);
        if (choix != JOptionPane.OK_OPTION) return;
        try {
            int q = Integer.parseInt(quantite.getText().strip());
            String raison = motif.getText();
            executer(() -> {
                service.mouvement(p.getId(), type, q, raison);
                return true;
            }, ok -> rafraichir());
        } catch (NumberFormatException e) {
            vue.erreur("La quantite doit etre un entier.");
        }
    }

    private void historique() {
        Produit p = selection();
        if (p != null) {
            executer(() -> service.historique(p.getId()),
                    lignes -> vue.historique(p, lignes));
        }
    }
}
