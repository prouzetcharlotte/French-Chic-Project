package frenchchic.model;

import java.util.UUID;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests unitaires des classes Order et OrderLine, en particulier de confirm() en deux temps.
 */
public class OrderTest {

    /** Écart toléré dans la comparaison de deux montants (nombres à virgule). */
    private static final double DELTA = 0.001;

    private Cart cart;
    private Product pull;
    private Product dress;

    /** Crée un panier avec 2 pulls et 1 robe (situation de T5) avant chaque test. */
    @Before
    public void setUp() {
        pull = new Product(UUID.randomUUID(), "Pull en lin", "", 12, 29.99);
        dress = new Product(UUID.randomUUID(), "Robe en lin", "", 5, 45.00);
        cart = new Cart();
        cart.addProduct(pull, 2);
        cart.addProduct(dress, 1);
    }

    /**
     * @return la commande de l'acheteur type du jeu de tests, à partir du panier
     */
    private Order order() {
        return new Order("TR-20261124-0001", "Dupont", "Marie", "06 12 34 56 78",
                "marie.dupont@mail.fr", "12 rue des Lilas, 75011 Paris", cart);
    }

    /** La commande reprend les coordonnées de l'acheteur et les lignes du panier. */
    @Test
    public void orderCopiesBuyerAndCartLines() {
        Order order = order();
        assertEquals("TR-20261124-0001", order.getTransactionNumber());
        assertEquals("Dupont", order.getLastName());
        assertEquals("Marie", order.getFirstName());
        assertEquals("06 12 34 56 78", order.getPhoneNumber());
        assertEquals("marie.dupont@mail.fr", order.getEmail());
        assertEquals("12 rue des Lilas, 75011 Paris", order.getDeliveryAddress());
        assertEquals(2, order.getLines().size());
        assertEquals(2, order.getLines().get(0).getQuantity());
        assertEquals(29.99, order.getLines().get(0).getUnitPrice(), DELTA);
        assertEquals(59.98, order.getLines().get(0).getSubtotal(), DELTA);
        assertEquals(104.98, order.getTotal(), DELTA);
    }

    /** Créer la commande ne modifie ni les stocks ni le panier. */
    @Test
    public void creatingOrderChangesNothing() {
        order();
        assertEquals(12, pull.getStock());
        assertEquals(5, dress.getStock());
        assertEquals(2, cart.getLines().size());
    }

    /** T5 : confirm() décrémente chaque stock (Pull 10, Robe 4). */
    @Test
    public void confirmDecrementsAllStocks() {
        assertTrue(order().confirm());
        assertEquals(10, pull.getStock());
        assertEquals(4, dress.getStock());
    }

    /**
     * Si un seul stock est insuffisant, confirm() renvoie false et ne modifie AUCUN stock,
     * même celui des produits dont le stock suffisait.
     */
    @Test
    public void confirmChangesNothingIfOneStockIsTooLow() {
        Order order = order();
        dress.decrementStock(5); // la robe n'a plus de stock entre l'ajout et la validation
        assertFalse(order.confirm());
        assertEquals(12, pull.getStock());
        assertEquals(0, dress.getStock());
    }
}