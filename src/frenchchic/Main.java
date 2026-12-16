package frenchchic;

import frenchchic.controller.PurchaseController;
import frenchchic.view.HomeView;

/**
 * Point d'entrée de l'application « Ventes &amp; stock » (sprint 2) : affiche l'écran
 * d'accueil avec la liste des produits. Les produits viennent de la base de données,
 * créée au premier lancement.
 */
public class Main {

    /** Classe de lancement : aucune instance n'est créée. */
    private Main() {
    }

    /**
     * Lance l'application : le contrôleur charge les produits (showHome()), puis l'écran
     * d'accueil s'ouvre (open()), comme sur le diagramme de séquences.
     *
     * @param args arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        PurchaseController controller = new PurchaseController();
        controller.showHome();
        new HomeView(controller).open();
    }
}