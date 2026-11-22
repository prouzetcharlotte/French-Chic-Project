package frenchchic.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import frenchchic.model.Cart;
import frenchchic.model.CartLine;
import frenchchic.model.Order;
import frenchchic.model.OrderLine;
import frenchchic.model.Product;
import frenchchic.persistence.OrderRepository;
import frenchchic.persistence.ProductRepository;

/**
 * Contrôleur du cas d'utilisation « Passer commande en ligne ».
 *
 * Il ne connaît pas les écrans : ses opérations renvoient à la vue les valeurs à afficher
 * (String, nombres, ou références opaques de type Object pour les produits) ou un message
 * d'erreur (null s'il n'y a pas d'erreur). L'écran à afficher est indiqué dans currentScreen,
 * que la vue consulte avec getCurrentScreen().
 */
public class PurchaseController {

    /** Valeurs possibles de currentScreen. */
    public static final String HOME = "HOME";
    public static final String CART = "CART";
    public static final String DELIVERY = "DELIVERY";
    public static final String CONFIRMATION = "CONFIRMATION";

    private final ProductRepository productRepository = new ProductRepository();
    private final OrderRepository orderRepository = new OrderRepository();

    private final Cart cart = new Cart();
    private List<Product> products = new ArrayList<>();
    private Order lastOrder;
    private String currentScreen = HOME;

    // ----- Écran d'accueil -----

    /**
     * Affiche l'écran d'accueil. Les produits sont chargés depuis la base au premier appel
     * seulement : ensuite on garde les mêmes objets, pour que le panier et les stocks restent cohérents.
     */
    public void showHome() {
        if (products.isEmpty()) {
            products = productRepository.findAll();
        }
        currentScreen = HOME;
    }

    /** @return les produits du catalogue, sous forme de références opaques pour la vue */
    public List<Object> getProducts() {
        return new ArrayList<Object>(products);
    }

    public String getProductLabel(Object product) {
        return asProduct(product).getName();
    }

    public double getProductPrice(Object product) {
        return asProduct(product).getPrice();
    }

    /** @return quantité encore disponible : stock moins quantité déjà dans le panier */
    public int getAvailableQuantity(Object product) {
        return cart.getAvailableQuantity(asProduct(product));
    }

    /**
     * Ajoute un produit au panier (le stock n'est pas modifié).
     *
     * @param product       produit choisi
     * @param quantityInput quantité saisie par le client, en texte
     * @return null si l'ajout est fait, sinon le message d'erreur à afficher
     */
    public String addToCart(Object product, String quantityInput) {
        Product p = asProduct(product);

        int quantity;
        try {
            quantity = Integer.parseInt(quantityInput.trim());
        } catch (NumberFormatException e) {
            return "Veuillez saisir un entier valide";
        }
        if (quantity <= 0) {
            return "La quantité doit être supérieure à zéro";
        }
        if (cart.getAvailableQuantity(p) == 0) {
            return "Produit en rupture de stock";
        }
        if (!cart.addProduct(p, quantity)) {
            return "Stock insuffisant (reste : " + cart.getAvailableQuantity(p) + ")";
        }
        return null;
    }

    public int getCartItemCount() {
        return cart.getItemCount();
    }

    // ----- Écran panier -----

    public void showCart() {
        currentScreen = CART;
    }

    /**
     * @return une ligne par produit du panier : {libellé, quantité, prix unitaire, sous-total}
     */
    public List<String[]> getCartLines() {
        List<String[]> rows = new ArrayList<>();
        for (CartLine line : cart.getLines()) {
            rows.add(new String[] {
                line.getProduct().getName(),
                String.valueOf(line.getQuantity()),
                formatPrice(line.getProduct().getPrice()),
                formatPrice(line.getSubtotal())
            });
        }
        return rows;
    }

    public double getCartTotal() {
        return cart.getTotal();
    }

    /**
     * Valide le panier et passe à l'écran des informations de livraison.
     *
     * @return null si c'est fait, « Votre panier est vide » sinon (l'écran reste le panier)
     */
    public String validateCart() {
        if (cart.isEmpty()) {
            return "Votre panier est vide";
        }
        currentScreen = DELIVERY;
        return null;
    }

    // ----- Écran informations de livraison -----

    /**
     * Valide la commande : enregistre l'acheteur et la commande avec un numéro de transaction
     * unique, décrémente le stock de chaque produit (en mémoire puis en base) et vide le panier.
     *
     * @return null si la commande est enregistrée, sinon le message d'erreur à afficher
     *         (l'écran reste « informations de livraison »)
     */
    public String validateOrder(String lastName, String firstName, String phone,
            String email, String address) {
        if (isBlank(lastName) || isBlank(firstName) || isBlank(phone)
                || isBlank(email) || isBlank(address)) {
            return "Information(s) manquante(s)";
        }

        String transactionNumber = orderRepository.nextTransactionNumber();
        Order order = new Order(transactionNumber, lastName.trim(), firstName.trim(),
                phone.trim(), email.trim(), address.trim(), cart);

        // Le modèle ne connaît pas la persistance : le stock est décrémenté par Order.confirm(),
        // puis enregistré en base ici, par le contrôleur.
        if (!order.confirm()) {
            return stockErrorMessage(order);
        }
        for (OrderLine line : order.getLines()) {
            productRepository.updateStock(line.getProduct());
        }
        orderRepository.saveOrder(order);

        lastOrder = order;
        cart.clear();
        currentScreen = CONFIRMATION;
        return null;
    }

    // ----- Écran de confirmation -----

    public String getTransactionNumber() {
        return lastOrder.getTransactionNumber();
    }

    /**
     * @return une ligne par produit commandé : {libellé, quantité, prix unitaire, sous-total}
     */
    public List<String[]> getOrderLines() {
        List<String[]> rows = new ArrayList<>();
        for (OrderLine line : lastOrder.getLines()) {
            rows.add(new String[] {
                line.getProduct().getName(),
                String.valueOf(line.getQuantity()),
                formatPrice(line.getUnitPrice()),
                formatPrice(line.getSubtotal())
            });
        }
        return rows;
    }

    public double getOrderTotal() {
        return lastOrder.getTotal();
    }

    public String getDeliveryAddress() {
        return lastOrder.getDeliveryAddress();
    }

    // ----- Navigation -----

    /** @return l'écran à afficher : HOME, CART, DELIVERY ou CONFIRMATION */
    public String getCurrentScreen() {
        return currentScreen;
    }

    // ----- Méthodes privées -----

    private static Product asProduct(Object product) {
        return (Product) product;
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private static String formatPrice(double price) {
        return String.format(Locale.FRANCE, "%.2f €", price);
    }

    /** Message « Stock insuffisant (reste : n) » pour la première ligne dont le stock est trop bas. */
    private static String stockErrorMessage(Order order) {
        for (OrderLine line : order.getLines()) {
            if (line.getQuantity() > line.getProduct().getStock()) {
                return "Stock insuffisant (reste : " + line.getProduct().getStock() + ")";
            }
        }
        return "Stock insuffisant";
    }
}
