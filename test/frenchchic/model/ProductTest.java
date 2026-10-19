package frenchchic.model;

import frenchchic.model.Product;
import java.util.UUID;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests unitaires de la classe Product.
 */
public class ProductTest {

    @Before
    public void setUp() {
        Product.clearCatalogue();   // catalogue vide avant chaque test
    }

    // ----- Constructeurs -----

    @Test
    public void constructeurParDefaut() {
        Product p = new Product();
        assertEquals("Nom de l'article inconnu", p.getName());
        assertEquals("", p.getDescription());
        assertEquals(0, p.getStock());
        assertEquals(0.0, p.getPrice(), 0.001);
        assertFalse(p.isOfTheDay());
    }

    @Test
    public void constructeurComplet() {
        Product p = new Product("Chemise", "Coton bio", 10, 29.90);
        assertEquals("Chemise", p.getName());
        assertEquals("Coton bio", p.getDescription());
        assertEquals(10, p.getStock());
        assertEquals(29.90, p.getPrice(), 0.001);
    }

    @Test
    public void chaqueProduitAUnIdDifferent() {
        UUID id1 = new Product("Chemise").getId();
        UUID id2 = new Product("Chemise").getId();
        assertNotEquals(id1, id2);
    }

    // ----- Validations -----

    @Test
    public void nomVideRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new Product(""));
        assertThrows(IllegalArgumentException.class, () -> new Product("   "));
    }

    @Test
    public void nomNullRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new Product((String) null));
    }

    @Test
    public void descriptionNullDevientVide() {
        Product p = new Product("Chemise");
        p.setDescription(null);
        assertEquals("", p.getDescription());
    }

    @Test
    public void stockNegatifRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> new Product("Chemise", "", -5, 10.0));
    }

    @Test
    public void prixNegatifRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> new Product("Chemise", "", 1, -10.0));
    }

    @Test
    public void prixNaNRefuse() {
        Product p = new Product("Chemise");
        assertThrows(IllegalArgumentException.class, () -> p.setPrice(Double.NaN));
    }

    // ----- Gestion du stock -----

    @Test
    public void decrementStockDeUn() {
        Product p = new Product("Chemise", "", 1, 10.0);
        assertTrue(p.decrementStock());
        assertEquals(0, p.getStock());
        assertFalse(p.decrementStock());   // stock vide
        assertEquals(0, p.getStock());
    }

    @Test
    public void decrementStockInsuffisant() {
        Product p = new Product("Chemise", "", 3, 10.0);
        assertFalse(p.decrementStock(5));
        assertEquals(3, p.getStock());     // le stock n'a pas bougé
    }

    @Test
    public void decrementStockQuantiteInvalide() {
        Product p = new Product("Chemise", "", 3, 10.0);
        assertThrows(IllegalArgumentException.class, () -> p.decrementStock(0));
        assertThrows(IllegalArgumentException.class, () -> p.decrementStock(-2));
    }

    @Test
    public void incrementStock() {
        Product p = new Product("Chemise", "", 3, 10.0);
        p.incrementStock();
        assertEquals(4, p.getStock());
        p.incrementStock(6);
        assertEquals(10, p.getStock());
    }

    @Test
    public void incrementStockQuantiteInvalide() {
        Product p = new Product("Chemise");
        assertThrows(IllegalArgumentException.class, () -> p.incrementStock(0));
        assertThrows(IllegalArgumentException.class, () -> p.incrementStock(-1));
    }

    @Test
    public void incrementStockDepassement() {
        Product p = new Product("Chemise", "", Integer.MAX_VALUE, 10.0);
        assertThrows(ArithmeticException.class, () -> p.incrementStock());
    }

    // ----- Produit du jour -----

    @Test
    public void aucunProduitDuJourParDefaut() {
        new Product("Chemise");
        new Product("Pantalon");
        assertNull(Product.findProductOfTheDay());
    }

    @Test
    public void trouverProduitDuJour() {
        new Product("Chemise");
        Product pantalon = new Product("Pantalon");
        pantalon.setOfTheDay(true);
        assertSame(pantalon, Product.findProductOfTheDay());
    }

    @Test
    public void unSeulProduitDuJour() {
        Product chemise = new Product("Chemise");
        Product pantalon = new Product("Pantalon");

        chemise.setOfTheDay(true);
        pantalon.setOfTheDay(true);

        assertFalse(chemise.isOfTheDay());
        assertTrue(pantalon.isOfTheDay());
        assertSame(pantalon, Product.findProductOfTheDay());
    }

    @Test
    public void toggleProduitDuJour() {
        Product chemise = new Product("Chemise");
        Product pantalon = new Product("Pantalon");

        chemise.toggleOfTheDay();
        assertTrue(chemise.isOfTheDay());

        pantalon.toggleOfTheDay();          // le pantalon remplace la chemise
        assertFalse(chemise.isOfTheDay());
        assertTrue(pantalon.isOfTheDay());

        pantalon.toggleOfTheDay();          // plus aucun produit du jour
        assertNull(Product.findProductOfTheDay());
    }
}