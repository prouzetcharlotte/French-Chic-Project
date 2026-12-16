package frenchchic.controller;

import java.util.ArrayList;
import java.util.List;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

import frenchchic.persistence.TestDatabase;

/**
 * Tests de qualification joués sur le contrôleur, qui reçoit les saisies de la vue et renvoie
 * ce qu'elle affiche. Ce qui ne se voit qu'à l'écran est vérifié à la main.
 */
public class PurchaseControllerTest {

    /** Écart toléré dans la comparaison de deux montants (nombres à virgule) */
    private static final double DELTA = 0.001;

    /** Contrôleur de l'application, recréé avant chaque test */
    private PurchaseController controller;

    /** Met de côté le vrai fichier frenchchic.db : les tests utilisent une base neuve. */
    @BeforeClass
    public static void useTestDatabase() {
        TestDatabase.useTestDatabase();
    }

    /** Remet le vrai fichier frenchchic.db à la fin des tests. */
    @AfterClass
    public static void restoreUserDatabase() {
        TestDatabase.restoreUserDatabase();
    }

    /** Remet les données de départ et lance l'application sur l'écran d'accueil. */
    @Before
    public void setUp() {
        TestDatabase.reset();
        controller = new PurchaseController();
        controller.showHome();
    }

    // Outils 

    /**
     * Renvoie le produit du catalogue qui porte ce libellé.
     * @param label libellé affiché, ex. « Pull en lin »
     * @return le produit, sous forme de référence opaque (comme pour la vue)
     */
    private Object product(String label) {
        for (Object p : controller.getProducts()) {
            if (controller.getProductLabel(p).equals(label)) {
                return p;
            }
        }
        fail("Produit absent du catalogue : " + label);
        return null;
    }

    /**
     * Renvoie les libellés des produits d'une liste, dans l'ordre.
     * @param products produits, sous forme de références opaques
     * @return leurs libellés
     */
    private List<String> labels(List<Object> products) {
        List<String> labels = new ArrayList<>();
        for (Object p : products) {
            labels.add(controller.getProductLabel(p));
        }
        return labels;
    }

    /** Situation de T5 : 2 « Pull en lin » et 1 « Robe en lin » dans le panier, écran panier. */
    private void fillCartLikeT5() {
        assertNull(controller.addToCart(product("Pull en lin"), "2"));
        assertNull(controller.addToCart(product("Robe en lin"), "1"));
        controller.showCart();
    }

    /** Passe à l'écran « Informations de livraison » avec le panier de T5. */
    private void goToDeliveryLikeT5() {
        fillCartLikeT5();
        assertNull(controller.validateCart());
        assertEquals(PurchaseController.DELIVERY, controller.getCurrentScreen());
    }

    //Tests T1 à T14 (sprint 1 et 2)

    /** T1 : l'accueil donne le libellé, le prix et la quantité en stock de chaque produit. */
    @Test
    public void t01_homeShowsLabelPriceAndStockOfEachProduct() {
        assertEquals(PurchaseController.HOME, controller.getCurrentScreen());
        assertEquals(3, controller.getProducts().size());
        assertEquals(29.99, controller.getProductPrice(product("Pull en lin")), DELTA);
        assertEquals(12, controller.getAvailableQuantity(product("Pull en lin")));
        assertEquals(45.00, controller.getProductPrice(product("Robe en lin")), DELTA);
        assertEquals(5, controller.getAvailableQuantity(product("Robe en lin")));
        assertEquals(15.00, controller.getProductPrice(product("Écharpe en laine")), DELTA);
        assertEquals(0, controller.getAvailableQuantity(product("Écharpe en laine")));
    }

    // T2, T3, T4 : déjà testés dans model.CartTest (addOnePull, addThreePulls,addTwoPullsAndOneDress).

    /**
     * T5 : commande complète. L'écran de confirmation donne un n° de transaction, les 2 lignes,
     * le total 104,98 €, l'adresse de livraison, et les stocks restants Pull 10, Robe 4.
     */
    @Test
    public void t05_completeOrder() {
        goToDeliveryLikeT5();
        assertNull(controller.validateOrder("Dupont", "Marie", "06 12 34 56 78","marie.dupont@mail.fr", "12 rue des Lilas, 75011 Paris"));
        assertEquals(PurchaseController.CONFIRMATION, controller.getCurrentScreen());
        assertNotNull(controller.getTransactionNumber());
        assertFalse(controller.getTransactionNumber().isBlank());
        assertEquals(2, controller.getOrderLines().size());
        assertEquals(104.98, controller.getOrderTotal(), DELTA);
        assertEquals("Marie Dupont", controller.getCustomerName());
        assertEquals("12 rue des Lilas, 75011 Paris", controller.getDeliveryAddress());
        assertEquals(10, controller.getAvailableQuantity(product("Pull en lin")));
        assertEquals(4, controller.getAvailableQuantity(product("Robe en lin")));
        assertEquals("le panier est vidé", 0, controller.getCartItemCount());
    }

    /** T7 : 13 pulls pour un stock de 12 affichent « Stock insuffisant (reste : 12) ». */
    @Test
    public void t07_quantityGreaterThanStock() {
        assertEquals("Stock insuffisant (reste : 12)",
                controller.addToCart(product("Pull en lin"), "13"));
        assertEquals(0, controller.getCartItemCount());
    }

    /** T7 (suite, flux 1) : la quantité déjà dans le panier compte (5 + 8 > 12). */
    @Test
    public void t07_quantityPlusCartGreaterThanStock() {
        assertNull(controller.addToCart(product("Pull en lin"), "5"));
        assertEquals("Stock insuffisant (reste : 7)",
                controller.addToCart(product("Pull en lin"), "8"));
        assertEquals(5, controller.getCartItemCount());
    }

    /** T8 : 0 ou une valeur négative affiche « La quantité doit être supérieure à zéro ». */
    @Test
    public void t08_zeroOrNegativeQuantity() {
        assertEquals("La quantité doit être supérieure à zéro",
                controller.addToCart(product("Pull en lin"), "0"));
        assertEquals("La quantité doit être supérieure à zéro",
                controller.addToCart(product("Pull en lin"), "-2"));
        assertEquals(0, controller.getCartItemCount());
    }

    /** T9 : un caractère affiche « Veuillez saisir un entier valide ». */
    @Test
    public void t09_notANumber() {
        assertEquals("Veuillez saisir un entier valide",
                controller.addToCart(product("Pull en lin"), "a"));
        assertEquals(0, controller.getCartItemCount());
    }

    /** T10 : valider un panier vide affiche « Votre panier est vide » et reste sur le panier. */
    @Test
    public void t10_emptyCartIsRefused() {
        controller.showCart();
        assertEquals("Votre panier est vide", controller.validateCart());
        assertEquals(PurchaseController.CART, controller.getCurrentScreen());
    }

    /** T11 : un nom vide affiche « Information(s) manquante(s) », la commande n'est pas faite. */
    @Test
    public void t11_missingInformation() {
        goToDeliveryLikeT5();
        assertEquals("Information(s) manquante(s)", controller.validateOrder("", "Marie",
                "06 12 34 56 78", "marie.dupont@mail.fr", "12 rue des Lilas, 75011 Paris"));
        assertEquals(PurchaseController.DELIVERY, controller.getCurrentScreen());
        assertEquals("le panier n'est pas vidé", 3, controller.getCartItemCount());
    }

    // T14 : déjà testé dans model.CartTest (outOfStockProductCannotBeAdded) ; le bouton
    // désactivé et « Rupture de stock » se vérifient à l'écran.

    // T15 à T22 : nouvelles exigences (sprint 3)

    /** T15 : l'accueil propose les catégories Pulls, Robes, Accessoires et les 3 produits. */
    @Test
    public void t15_categoriesAreAvailable() {
        List<String> categories = controller.getCategories();
        assertTrue(categories.contains("Pulls"));
        assertTrue(categories.contains("Robes"));
        assertTrue(categories.contains("Accessoires"));
        assertEquals(3, controller.getProducts().size());
    }

    /** T16 : la catégorie « Pulls » n'affiche que « Pull en lin ». */
    @Test
    public void t16_filterByCategory() {
        assertEquals(List.of("Pull en lin"), labels(controller.filterProducts("Pulls", "")));
    }

    /** T17 : « Tous » réaffiche les 3 produits. */
    @Test
    public void t17_allShowsEveryProduct() {
        controller.filterProducts("Pulls", "");
        List<String> all = labels(controller.filterProducts(null, ""));
        assertEquals(3, all.size());
        assertTrue(all.containsAll(List.of("Pull en lin", "Robe en lin", "Écharpe en laine")));
    }

    /** T18 : le mot-clé « lin » n'affiche que « Pull en lin » et « Robe en lin ». */
    @Test
    public void t18_searchByKeyword() {
        List<String> found = labels(controller.filterProducts(null, "lin"));
        assertEquals(2, found.size());
        assertTrue(found.containsAll(List.of("Pull en lin", "Robe en lin")));
    }

    /** T18 (suite) : catégorie et mot-clé se combinent (« Robes » + « lin » = la robe seule). */
    @Test
    public void t18_categoryAndKeywordCombine() {
        assertEquals(List.of("Robe en lin"), labels(controller.filterProducts("Robes", "lin")));
    }

    /**
     * T19 : le mot-clé « manteau » ne donne aucun produit. Le message « Aucun produit ne
     * correspond à votre recherche » est affiché par HomeView : il se vérifie à l'écran.
     */
    @Test
    public void t19_searchWithoutResult() {
        assertTrue(controller.filterProducts(null, "manteau").isEmpty());
    }

    /**
     * T20 : « Robes » puis « Ajouter au panier » (quantité 1 par défaut) ajoute la robe :
     * le compteur « Mon panier » passe à 1. Le nombre de clics se vérifie à l'écran.
     */
    @Test
    public void t20_addFromCategoryInTwoClicks() {
        List<Object> dresses = controller.filterProducts("Robes", "");
        assertEquals(1, dresses.size());
        assertNull(controller.addToCart(dresses.get(0), "1"));
        assertEquals(1, controller.getCartItemCount());
        // Le produit trouvé par la recherche est bien le même que celui du catalogue complet.
        assertEquals(4, controller.getAvailableQuantity(product("Robe en lin")));
        assertEquals(PurchaseController.HOME, controller.getCurrentScreen());
    }

    /**
     * T21 : un téléphone à 6 chiffres affiche « Numéro de téléphone invalide (10 chiffres
     * attendus) » ; la commande n'est pas enregistrée et le stock ne change pas.
     */
    @Test
    public void t21_invalidPhone() {
        goToDeliveryLikeT5();
        assertEquals("Numéro de téléphone invalide (10 chiffres attendus)",
                controller.validateOrder("Dupont", "Marie", "06 12 34",
                        "marie.dupont@mail.fr", "12 rue des Lilas, 75011 Paris"));
        assertOrderNotSaved();
    }

    /** T21 (suite) : un téléphone de 10 chiffres sans espaces est accepté. */
    @Test
    public void t21_phoneWithoutSpacesIsAccepted() {
        goToDeliveryLikeT5();
        assertNull(controller.validateOrder("Dupont", "Marie", "0612345678",
                "marie.dupont@mail.fr", "12 rue des Lilas, 75011 Paris"));
        assertEquals(PurchaseController.CONFIRMATION, controller.getCurrentScreen());
    }

    /**
     * T22 : une adresse mail sans @ affiche « Adresse mail invalide » ; la commande n'est pas
     * enregistrée et le stock ne change pas.
     */
    @Test
    public void t22_invalidEmail() {
        goToDeliveryLikeT5();
        assertEquals("Adresse mail invalide",
                controller.validateOrder("Dupont", "Marie", "06 12 34 56 78",
                        "marie.dupont.mail.fr", "12 rue des Lilas, 75011 Paris"));
        assertOrderNotSaved();
    }

    
    /**
     * Vérifie qu'une commande refusée n'a rien changé : on reste sur l'écran de livraison,
     * le panier est intact, et une relance de l'application retrouve les stocks de départ.
     */
    private void assertOrderNotSaved() {
        assertEquals(PurchaseController.DELIVERY, controller.getCurrentScreen());
        assertEquals("le panier n'est pas vidé", 3, controller.getCartItemCount());
        // Relance : un nouveau contrôleur relit les stocks en base.
        controller = new PurchaseController();
        controller.showHome();
        assertEquals(12, controller.getAvailableQuantity(product("Pull en lin")));
        assertEquals(5, controller.getAvailableQuantity(product("Robe en lin")));
    }
}
