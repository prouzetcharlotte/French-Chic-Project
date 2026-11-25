package frenchchic.model;

import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests unitaires de la classe Product.
 */
public class ProductTest {

    /** Écart toléré dans la comparaison de deux prix (nombres à virgule). */
    private static final double DELTA = 0.001;

    /**
     * @return le « Pull en lin » du jeu de tests : 29,99 €, 12 en stock
     */
    private static Product pull() {
        return new Product(UUID.randomUUID(), "Pull en lin", "", 12, 29.99);
    }

    /** Le constructeur garde les valeurs données. */
    @Test
    public void constructorKeepsValues() {
        UUID id = UUID.randomUUID();
        Product p = new Product(id, "Robe en lin", "Robe d'été", 5, 45.00);
        assertEquals(id, p.getId());
        assertEquals("Robe en lin", p.getName());
        assertEquals("Robe d'été", p.getDescription());
        assertEquals(5, p.getStock());
        assertEquals(45.00, p.getPrice(), DELTA);
    }

    /** Une description absente devient une chaîne vide. */
    @Test
    public void nullDescriptionBecomesEmpty() {
        Product p = new Product(UUID.randomUUID(), "Pull en lin", null, 12, 29.99);
        assertEquals("", p.getDescription());
    }

    /** Un libellé vide est refusé. */
    @Test(expected = IllegalArgumentException.class)
    public void blankNameIsRefused() {
        new Product(UUID.randomUUID(), "  ", "", 12, 29.99);
    }

    /** Un stock négatif est refusé. */
    @Test(expected = IllegalArgumentException.class)
    public void negativeStockIsRefused() {
        new Product(UUID.randomUUID(), "Pull en lin", "", -1, 29.99);
    }

    /** Un prix négatif est refusé. */
    @Test(expected = IllegalArgumentException.class)
    public void negativePriceIsRefused() {
        new Product(UUID.randomUUID(), "Pull en lin", "", 12, -1.0);
    }

    /** decrementStock retire la quantité quand le stock suffit. */
    @Test
    public void decrementStockWhenEnough() {
        Product p = pull();
        assertTrue(p.decrementStock(2));
        assertEquals(10, p.getStock());
    }

    /** On peut retirer exactement tout le stock. */
    @Test
    public void decrementWholeStock() {
        Product p = pull();
        assertTrue(p.decrementStock(12));
        assertEquals(0, p.getStock());
    }

    /** decrementStock refuse une quantité supérieure au stock, sans le modifier. */
    @Test
    public void decrementStockWhenNotEnough() {
        Product p = pull();
        assertFalse(p.decrementStock(13));
        assertEquals(12, p.getStock());
    }

    /** decrementStock refuse une quantité nulle. */
    @Test(expected = IllegalArgumentException.class)
    public void decrementZeroIsRefused() {
        pull().decrementStock(0);
    }
}