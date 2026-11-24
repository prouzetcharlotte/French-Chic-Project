package frenchchic.controller;

import frenchchic.model.Product;
import frenchchic.view.ProductOfTheDayView;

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
     * Affiche une erreur si la saisie n'est pas un entier strictement positif
     * ou si le stock est insuffisant. Sinon, retire la quantité du stock,
     * met à jour la vue et signale la rupture si le stock tombe à zéro.
     *
     * @param quantityInput le texte saisi dans le champ quantité
     */
    public void buy(String quantityInput) {
        int quantity;
        try {
            quantity = Integer.parseInt(quantityInput.trim());
        } catch (NumberFormatException e) {
            view.showError("Veuillez saisir un entier valide.");
            return;
        }

        if (quantity <= 0) {
            view.showError("La quantité doit être supérieure à zéro.");
            return;
        }

        if (product.decrementStock(quantity)) {
            view.updateStock(product.getStock());
            view.showSuccess("Achat confirmé (" + quantity + " article(s)) !");

            if (product.getStock() == 0) {
                view.showOutOfStock();
            }
        } else {
            view.showError("Stock insuffisant (reste : " + product.getStock() + ").");
        }
    }
}