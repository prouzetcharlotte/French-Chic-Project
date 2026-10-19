package frenchchic.controller;

import frenchchic.view.ProductOfTheDayView;
import frenchchic.model.Product;

/**
 * Contrôleur de l'achat du produit du jour.
 * <p>
 * Reçoit la quantité saisie dans la {@link ProductOfTheDayView}, vérifie
 * qu'elle est valide, retire les articles du stock du {@link Product}
 * et demande à la vue d'afficher le résultat.
 */
public class PurchaseController {

    private final Product product;
    private final ProductOfTheDayView view;

    /**
     * Associe le contrôleur à un produit et à sa vue.
     *
     * @param product le produit vendu
     * @param view la vue à mettre à jour après chaque achat
     */
    public PurchaseController(Product product, ProductOfTheDayView view) {
        this.product = product;
        this.view = view;
    }

    /**
     * Crée la vue et le contrôleur du produit du jour, puis affiche la fenêtre.
     *
     * @param product le produit du jour à afficher (rien ne s'affiche s'il est null)
     */
    public static void showProductOfTheDay(Product product) {
        if (product == null) {
            return;
        }
        ProductOfTheDayView view = new ProductOfTheDayView(product);
        PurchaseController controller = new PurchaseController(product, view);
        view.setController(controller);
        view.display();
    }

    /**
     * Traite un achat à partir de la quantité saisie.
     * <p>
     * Si la saisie n'est pas un entier strictement positif, un message d'erreur
     * est affiché. Sinon, la quantité est retirée du stock si celui-ci est
     * suffisant, et la vue est mise à jour.
     *
     * @param quantityInput le texte saisi dans le champ quantité
     */
    public void buy(String quantityInput) {
        int quantity;
        try {
            quantity = Integer.parseInt(quantityInput.trim());
        } catch (NumberFormatException e) {
            quantity = 0;
        }

        if (quantity < 1) {
            view.showMessage("Veuillez saisir une quantité valide.");
            return;
        }

        boolean success = product.decrementStock(quantity);

        if (success) {
            view.updateStock(product.getStock());
            view.showMessage("Achat effectué : " + quantity + " article(s).");
        } else {
            view.showMessage("Quantité insuffisante en stock.");
        }
    }
}