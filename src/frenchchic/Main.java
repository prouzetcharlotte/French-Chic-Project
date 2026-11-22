package frenchchic;

/**
 * Point d'entrée du sprint 2 : lance l'écran d'accueil avec la liste des produits.
 * Les produits viennent de la base de données (créée au premier lancement).
 */

import frenchchic.controller.PurchaseController;
import frenchchic.view.HomeView;

public class Main {

    public static void main(String[] args) {
        PurchaseController controller = new PurchaseController();
        controller.showHome();
        new HomeView(controller).open();
    }
}
