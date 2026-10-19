package frenchchic;

import frenchchic.model.Product;
import frenchchic.controller.PurchaseController;

/**
 * Point d'entrée de l'application French Chic.
 * <p>
 * Crée le produit du jour et ouvre la fenêtre qui permet de l'acheter.
 */
public class Main {

    /**
     * Lance l'application.
     *
     * @param args arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        // On instancie le produit du jour (données métier)
        Product productOfTheDay = new Product("Pull en lin", "Pull léger et confortable", 12, 29.99);
        productOfTheDay.setOfTheDay(true);

        // Le contrôleur crée la vue et affiche la fenêtre du produit du jour
        PurchaseController.showProductOfTheDay(productOfTheDay);
    }
}