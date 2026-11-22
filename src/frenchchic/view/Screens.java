package frenchchic.view;

import java.util.Locale;

import frenchchic.controller.PurchaseController;

/**
 * Petits outils partagés par les écrans : ouverture de l'écran demandé par le contrôleur
 * et affichage des prix. La vue ne connaît que le contrôleur.
 */
final class Screens {

    private Screens() {
    }

    /** Ouvre l'écran indiqué par le contrôleur (getCurrentScreen). */
    static void openCurrent(PurchaseController controller) {
        switch (controller.getCurrentScreen()) {
            case PurchaseController.HOME:
                new HomeView(controller).open();
                break;
            case PurchaseController.CART:
                new CartView(controller).open();
                break;
            case PurchaseController.DELIVERY:
                new DeliveryInfoView(controller).open();
                break;
            case PurchaseController.CONFIRMATION:
                new ConfirmationView(controller).open();
                break;
            default:
                break;
        }
    }

    /** @return un prix affiché à la française, ex. « 29,99 € » */
    static String price(double amount) {
        return String.format(Locale.FRANCE, "%.2f €", amount);
    }
}
