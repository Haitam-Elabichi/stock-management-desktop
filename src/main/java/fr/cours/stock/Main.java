package fr.cours.stock;

import fr.cours.stock.controller.StockController;
import fr.cours.stock.dao.*;
import fr.cours.stock.service.StockService;
import fr.cours.stock.view.StockFrame;
import javax.swing.SwingUtilities;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ProduitDao produits = new JdbcProduitDao();
            StockDao stock = new JdbcStockDao();
            StockService service = new StockService(produits, stock);
            StockFrame vue = new StockFrame();
            new StockController(vue, service);
            vue.setVisible(true);
        });
    }
}