package frenchchic.persistence;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

import frenchchic.controller.PurchaseController;

/**
 * Tests de qualification de la conservation des données : T6, T12 et T23 (sprint 3, JPA).
 * « Fermer puis relancer l'application » est simulé en créant un nouveau PurchaseController :
 * il repart d'un panier vide et relit les produits en base, comme au lancement.
 * La base de test est séparée du vrai fichier frenchchic.db (voir TestDatabase).
 */
public class PersistenceTest {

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

    /** Remet les données de départ : aucune commande, Pull 12, Robe 5, Écharpe 0. */
    @Before
    public void setUp() {
        TestDatabase.reset();
    }

    //Outils 

    /**
     * Lance l'application : nouveau contrôleur, panier vide, produits relus en base.
     * @return le contrôleur, sur l'écran d'accueil
     */
    private static PurchaseController launchApplication() {
        PurchaseController controller = new PurchaseController();
        controller.showHome();
        return controller;
    }

    /**
     * Renvoie le produit du catalogue qui porte ce libellé.
     * @param controller contrôleur de l'application lancée
     * @param label libellé affiché, ex. « Pull en lin »
     * @return le produit, sous forme de référence opaque (comme pour la vue)
     */
    private static Object product(PurchaseController controller, String label) {
        for (Object p : controller.getProducts()) {
            if (controller.getProductLabel(p).equals(label)) {
                return p;
            }
        }
        fail("Produit absent du catalogue : " + label);
        return null;
    }

    /**
     * Passe une commande complète avec l'acheteur de T5.
     * @param controller contrôleur de l'application lancée
     * @param label libellé du produit commandé
     * @param quantity   quantité commandée, en texte (comme saisie par le client)
     * @return le numéro de transaction affiché sur l'écran de confirmation
     */
    private static String order(PurchaseController controller, String label, String quantity) {
        assertNull(controller.addToCart(product(controller, label), quantity));
        controller.showCart();
        assertNull(controller.validateCart());
        assertNull(controller.validateOrder("Dupont", "Marie", "06 12 34 56 78",
                "marie.dupont@mail.fr", "12 rue des Lilas, 75011 Paris"));
        assertEquals(PurchaseController.CONFIRMATION, controller.getCurrentScreen());
        return controller.getTransactionNumber();
    }

    //  Tests

    /**
     * T6 : une commande, fermeture, relance, puis une nouvelle commande (1 « Robe en lin ») :
     * les deux numéros de transaction sont différents.
     */
    @Test
    public void t06_transactionNumberIsUniqueAfterRestart() {
        String first = order(launchApplication(), "Pull en lin", "2");
        String second = order(launchApplication(), "Robe en lin", "1");
        assertNotEquals(first, second);
    }

    /**
     * T12 : commander 3 « Pull en lin », fermer puis relancer : le stock du pull vaut 9 et le panier est vide.
     */
    @Test
    public void t12_dataIsKeptAfterRestart() {
        order(launchApplication(), "Pull en lin", "3");
        PurchaseController relaunched = launchApplication();
        assertEquals(9, relaunched.getAvailableQuantity(product(relaunched, "Pull en lin")));
        assertEquals(5, relaunched.getAvailableQuantity(product(relaunched, "Robe en lin")));
        assertEquals(0, relaunched.getCartItemCount());
    }

    /**
     * T23 : T6 et T12 ci-dessus sont rejoués sur la version JPA. Ce test ajoute la dernière
     * vérification : après une commande et une relance, les catégories sont toujours présentes.
     */
    @Test
    public void t23_categoriesAreKeptAfterRestart() {
        order(launchApplication(), "Pull en lin", "3");
        PurchaseController relaunched = launchApplication();
        assertEquals("Pulls", relaunched.getProductCategory(product(relaunched, "Pull en lin")));
        assertEquals("Robes", relaunched.getProductCategory(product(relaunched, "Robe en lin")));
        assertEquals("Accessoires",
                relaunched.getProductCategory(product(relaunched, "Écharpe en laine")));
    }
}
