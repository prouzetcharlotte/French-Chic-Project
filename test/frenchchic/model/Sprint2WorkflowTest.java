package frenchchic.model;

import frenchchic.controller.PurchaseController;
import frenchchic.persistence.DatabaseManager;
import frenchchic.persistence.OrderRepository;
import frenchchic.persistence.ProductRepository;
import java.io.File;
import java.util.List;
import org.junit.After;
import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests unitaires et d'intégration du workflow Sprint 2 (panier multi-produits,
 * commande invité avec paiement à la livraison, numéro de transaction unique et persistance).
 */
public class Sprint2WorkflowTest {

    private File tempDbFile;
    private DatabaseManager dbManager;
    private ProductRepository productRepository;
    private OrderRepository orderRepository;
    private PurchaseController controller;

    @Before
    public void setUp() throws Exception {
        tempDbFile = File.createTempFile("frenchchic_test_", ".db");
        tempDbFile.deleteOnExit();
        dbManager = new DatabaseManager(tempDbFile.getAbsolutePath());
        dbManager.seedDefaultProductsIfEmpty(List.of(
                new Product("Pull en lin", 29.99, 12),
                new Product("Robe en lin", 45.00, 5),
                new Product("Écharpe en laine", 15.00, 0)
        ));
        productRepository = new ProductRepository(dbManager);
        orderRepository = new OrderRepository(dbManager);
        controller = new PurchaseController(productRepository, orderRepository);
    }

    @After
    public void tearDown() {
        if (tempDbFile != null && tempDbFile.exists()) {
            tempDbFile.delete();
        }
    }

    @Test
    public void multiProductOrderUpdatesStocksAndPersistsTransaction() {
        List<Product> catalog = productRepository.findAll();
        Product pull = catalog.get(0);
        Product robe = catalog.get(1);

        controller.addToCart(pull, "2");
        controller.addToCart(robe, "1");
        controller.validateCart();

        controller.validateOrder(
                "Dupont",
                "Marie",
                "06 12 34 56 78",
                "marie.dupont@mail.fr",
                "12 rue des Lilas, 75011 Paris"
        );

        Order order = controller.getLastConfirmedOrder();
        assertNotNull(order);
        assertNotNull(order.getTransactionNumber());
        assertFalse(order.getTransactionNumber().isBlank());
        assertEquals(104.98, order.getTotal(), 0.001);

        List<Product> reloaded = productRepository.findAll();
        assertEquals(10, reloaded.get(0).getStock());
        assertEquals(4, reloaded.get(1).getStock());
        assertEquals(0, reloaded.get(2).getStock());
    }

    @Test
    public void transactionNumbersAreUniqueAcrossOrders() {
        List<Product> catalog = productRepository.findAll();
        Product robe = catalog.get(1);

        controller.addToCart(robe, "1");
        controller.validateCart();
        controller.validateOrder("Dupont", "Marie", "06 12 34 56 78", "marie@mail.fr", "12 rue des Lilas");
        String tx1 = controller.getLastConfirmedOrder().getTransactionNumber();

        PurchaseController secondSession = new PurchaseController(productRepository, orderRepository);
        secondSession.addToCart(productRepository.findAll().get(1), "1");
        secondSession.validateCart();
        secondSession.validateOrder("Dupont", "Marie", "06 12 34 56 78", "marie@mail.fr", "12 rue des Lilas");
        String tx2 = secondSession.getLastConfirmedOrder().getTransactionNumber();

        assertNotEquals(tx1, tx2);
    }
}
