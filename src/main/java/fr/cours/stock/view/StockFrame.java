package fr.cours.stock.view;

import fr.cours.stock.model.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** La fenetre principale (Vue). Aucune requete SQL ici. */
public final class StockFrame extends JFrame {
    private final JTextField recherche = new JTextField(18);
    private final JCheckBox alertes = new JCheckBox("Stock en alerte");
    private final JTextField reference = new JTextField(16);
    private final JTextField nom = new JTextField(16);
    private final JTextField prix = new JTextField(16);
    private final JTextField seuil = new JTextField("5", 16);
    private final JLabel statut = new JLabel("Pret");
    private final Map<String, JButton> boutons = new LinkedHashMap<>();
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"ID", "Reference", "Nom", "Prix DH", "Stock", "Seuil"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
        @Override public Class<?> getColumnClass(int c) {
            return switch (c) {
                case 0, 4, 5 -> Integer.class;
                case 3 -> BigDecimal.class;
                default -> String.class;
            };
        }
    };
    private final JTable table = new JTable(modele);
    private List<Produit> lignes = List.of();
    private int idFormulaire;

    public StockFrame() {
        super("Gestion de stock - Java Swing et MySQL");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 650);
        setLocationRelativeTo(null);

        JPanel racine = new JPanel(new BorderLayout(12, 12));
        racine.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Reference ou nom"));
        haut.add(recherche);
        haut.add(alertes);
        haut.add(creerBouton("Rechercher"));
        racine.add(haut, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(28);
        racine.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel formulaire = new JPanel(new GridLayout(0, 1, 5, 5));
        formulaire.setBorder(BorderFactory.createTitledBorder("Fiche produit"));
        formulaire.add(new JLabel("Reference")); formulaire.add(reference);
        formulaire.add(new JLabel("Nom")); formulaire.add(nom);
        formulaire.add(new JLabel("Prix en DH")); formulaire.add(prix);
        formulaire.add(new JLabel("Seuil d'alerte")); formulaire.add(seuil);
        formulaire.add(creerBouton("Nouveau"));
        formulaire.add(creerBouton("Enregistrer"));
        formulaire.add(creerBouton("Archiver"));
        racine.add(formulaire, BorderLayout.EAST);

        JPanel bas = new JPanel(new BorderLayout());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (String label : List.of("Entree", "Sortie", "Historique", "Actualiser")) {
            actions.add(creerBouton(label));
        }
        bas.add(actions, BorderLayout.NORTH);
        bas.add(statut, BorderLayout.SOUTH);
        racine.add(bas, BorderLayout.SOUTH);
        setContentPane(racine);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Produit p = selection();
                if (p != null) remplir(p);
            }
        });
    }

    private JButton creerBouton(String nom) {
        JButton b = new JButton(nom);
        boutons.put(nom, b);
        return b;
    }

    public JButton bouton(String nom) { return boutons.get(nom); }
    public String texteRecherche() { return recherche.getText(); }
    public boolean seulementAlertes() { return alertes.isSelected(); }

    public Produit selection() {
        int vue = table.getSelectedRow();
        if (vue < 0) return null;
        return lignes.get(table.convertRowIndexToModel(vue));
    }

    public void afficher(List<Produit> produits) {
        table.clearSelection();
        lignes = List.copyOf(produits);
        modele.setRowCount(0);
        for (Produit p : lignes) {
            modele.addRow(new Object[]{p.getId(), p.getReference(), p.getNom(),
                    p.getPrix(), p.getStock(), p.getSeuil()});
        }
        nouveau();
        statut.setText(produits.size() + " produit(s) actif(s) affiche(s)");
    }

    private void remplir(Produit p) {
        idFormulaire = p.getId();
        reference.setText(p.getReference());
        nom.setText(p.getNom());
        prix.setText(p.getPrix().toPlainString());
        seuil.setText(Integer.toString(p.getSeuil()));
    }

    public void nouveau() {
        table.clearSelection();
        idFormulaire = 0;
        reference.setText(""); nom.setText(""); prix.setText("");
        seuil.setText("5");
    }

    public Produit lireFormulaire() {
        BigDecimal montant = new BigDecimal(prix.getText().strip().replace(',', '.'));
        int limite = Integer.parseInt(seuil.getText().strip());
        return new Produit(idFormulaire, reference.getText(), nom.getText(),
                montant, limite, 0);
    }

    public void occupee(boolean valeur) {
        boutons.values().forEach(b -> b.setEnabled(!valeur));
        for (JComponent c : List.of(table, recherche, alertes, reference, nom, prix, seuil)) {
            c.setEnabled(!valeur);
        }
        setCursor(Cursor.getPredefinedCursor(valeur
                ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
        if (valeur) statut.setText("Traitement en cours...");
    }

    public void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirmerArchivage(Produit p) {
        return JOptionPane.showConfirmDialog(this,
                "Archiver " + p.getReference() + " ? Stock nul obligatoire.",
                "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public void historique(Produit p, List<Mouvement> mouvements) {
        DefaultTableModel m = new DefaultTableModel(
                new String[]{"ID", "Type", "Quantite", "Stock apres", "Motif", "Date UTC"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Mouvement x : mouvements) {
            m.addRow(new Object[]{x.getId(), x.getType(), x.getQuantite(),
                    x.getStockApres(), x.getMotif(), x.getDate()});
        }
        JScrollPane panneau = new JScrollPane(new JTable(m));
        panneau.setPreferredSize(new Dimension(850, 300));
        JOptionPane.showMessageDialog(this, panneau,
                "Historique de " + p.getReference(), JOptionPane.INFORMATION_MESSAGE);
    }
}
