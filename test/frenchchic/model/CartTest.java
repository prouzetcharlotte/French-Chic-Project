package frenchchic.model;

import java.util.UUID;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests unitaires des classes Cart et CartLine, avec le jeu de tests du document
 * (Pull en lin 29,99 € stock 12, Robe en lin 45,00 € stock 5, Écharpe en laine 15,00 € stock 0).
 */
public class CartTest {

    /** Écart toléré dans la comparaison de deux montants (nombres à virgule). */
    private static final double DELTA = 0.001;

    private Cart cart;
    private Product pull;
    private Product dress;
    private Product scarf;

    /** Crée un panier vide et les trois produits du jeu de tests avant chaque test. */
    @Before
    public void setUp() {
        cart = new Cart();
        pull = new Product(UUID.randomUUID(), "Pull en lin", "", 12, 29.99);
        dress = new Product(UUID.randomUUID(), "Robe en lin", "", 5, 45.00);
        scarf = new Product(UUID.randomUUID(), "Écharpe en laine", "", 0, 15.00);
    }

    /** Un panier neuf est vide. */
    @Test
    public void newCartIsEmpty() {
        assertTrue(cart.isEmpty());
        assertEquals(0, cart.getItemCount());
        assertEquals(0.0, cart.getTotal(), DELTA);
    }

    /** T2 : 1 pull donne une ligne à 29,99 €. */
    @Test
    public void addOnePull() {
        assertTrue(cart.addProduct(pull, 1));
        assertEquals(1, cart.getLines().size());
        assertEquals(1, cart.getQuantity(pull));
        assertEquals(29.99, cart.getLines().get(0).getSubtotal(), DELTA);
        assertEquals(29.99, cart.getTotal(), DELTA);
    }

    /** T3 : 3 pulls donnent une ligne à 89,97 €. */
    @Test
    public void addThreePulls() {
        assertTrue(cart.addProduct(pull, 3));
        assertEquals(1, cart.getLines().size());
        assertEquals(89.97, cart.getTotal(), DELTA);
    }

    /** T4 : 2 pulls et 1 robe donnent 2 lignes et un total de 104,98 €. */
    @Test
    public void addTwoPullsAndOneDress() {
        assertTrue(cart.addProduct(pull, 2));
        assertTrue(cart.addProduct(dress, 1));
        assertEquals(2, cart.getLines().size());
        assertEquals(59.98, cart.getLines().get(0).getSubtotal(), DELTA);
        assertEquals(45.00, cart.getLines().get(1).getSubtotal(), DELTA);
        assertEquals(104.98, cart.getTotal(), DELTA);
        assertEquals(3, cart.getItemCount());
    }

    /** Ajouter deux fois le même produit augmente la quantité de sa ligne. */
    @Test
    public void addSameProductTwiceMergesLines() {
        cart.addProduct(pull, 2);
        cart.addProduct(pull, 3);
        assertEquals(1, cart.getLines().size());
        assertEquals(5, cart.getQuantity(pull));
    }

    /** La quantité disponible vaut le stock moins la quantité déjà dans le panier. */
    @Test
    public void availableQuantityIsStockMinusCart() {
        assertEquals(12, cart.getAvailableQuantity(pull));
        cart.addProduct(pull, 2);
        assertEquals(10, cart.getAvailableQuantity(pull));
        assertEquals(12, pull.getStock()); // le stock enregistré n'est pas modifié
    }

    /** T7 : 13 pulls sont refusés, et le panier reste vide. */
    @Test
    public void addMoreThanStockIsRefused() {
        assertFalse(cart.addProduct(pull, 13));
        assertTrue(cart.isEmpty());
    }

    /** L'ajout est refusé s'il dépasse la quantité disponible (stock moins panier). */
    @Test
    public void addMoreThanAvailableIsRefused() {
        cart.addProduct(dress, 4);
        assertFalse(cart.addProduct(dress, 2));
        assertEquals(4, cart.getQuantity(dress));
    }

    /** Une quantité nulle ou négative est refusée. */
    @Test
    public void addZeroOrNegativeIsRefused() {
        assertFalse(cart.addProduct(pull, 0));
        assertFalse(cart.addProduct(pull, -1));
        assertTrue(cart.isEmpty());
    }

    /** T14 : un produit en rupture n'a aucune quantité disponible et ne peut pas être ajouté. */
    @Test
    public void outOfStockProductCannotBeAdded() {
        assertEquals(0, cart.getAvailableQuantity(scarf));
        assertFalse(cart.addProduct(scarf, 1));
    }

    /** clear() vide le panier. */
    @Test
    public void clearEmptiesCart() {
        cart.addProduct(pull, 2);
        cart.clear();
        assertTrue(cart.isEmpty());
        assertEquals(0, cart.getItemCount());
    }
}