package frenchchic;

import frenchchic.controller.PurchaseController;
import frenchchic.model.Product;
import frenchchic.persistence.DatabaseManager;
import frenchchic.persistence.OrderRepository;
import frenchchic.persistence.ProductRepository;
import java.util.List;
import javax.swing.SwingUtilities;

/**
 * Point d'entrée de l'application French Chic (Sprint 2).
 * <p>
 * Initialise la base SQLite locale sur disque, charge les produits et ouvre l'écran d'accueil.
 */
public class Main {

    /**
     * Démarre l'application sur l'Event Dispatch Thread Swing.
     *
     * @param args arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DatabaseManager dbManager = new DatabaseManager();
            dbManager.seedDefaultProductsIfEmpty(List.of(
                    new Product("Pull en lin", 29.99, 12),
                    new Product("Robe en lin", 45.00, 5),
                    new Product("Écharpe en laine", 15.00, 0)
            ));

            ProductRepository productRepository = new ProductRepository(dbManager);
            OrderRepository orderRepository = new OrderRepository(dbManager);
            PurchaseController controller = new PurchaseController(productRepository, orderRepository);
            controller.showHome();
        });
    }
}