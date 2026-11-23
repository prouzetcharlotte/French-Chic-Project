package frenchchic.controller;

import frenchchic.model.Cart;
import frenchchic.model.Order;
import frenchchic.model.Product;
import frenchchic.persistence.OrderRepository;
import frenchchic.persistence.ProductRepository;
import frenchchic.view.CartView;
import frenchchic.view.ConfirmationView;
import frenchchic.view.DeliveryInfoView;
import frenchchic.view.HomeView;
import java.util.List;

/**
 * Contrôleur principal du cas d'utilisation « Passer commande en ligne ».
 * <p>
 * Coordonne les vues Swing, le panier en mémoire, la validation des saisies,
 * le calcul des stocks et la persistance via les repositories.
 */
public class PurchaseController {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final Cart cart;

    private List<Product> products;
    private Order lastConfirmedOrder;

    private HomeView homeView;
    private CartView cartView;
    private DeliveryInfoView deliveryInfoView;
    private ConfirmationView confirmationView;

    /**
     * Crée le contrôleur avec ses repositories de persistance.
     *
     * @param productRepository repository des produits
     * @param orderRepository repository des commandes
     */
    public PurchaseController(ProductRepository productRepository, OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.cart = new Cart();
    }

    /**
     * Charge les produits depuis la base et affiche l'écran d'accueil.
     */
    public void showHome() {
        this.products = productRepository.findAll();
        hideOtherWindows(homeView);
        if (homeView == null) {
            homeView = new HomeView(this);
        }
        homeView.setProducts(products);
        homeView.updateCartCounter(cart.getTotalItemCount());
        homeView.clearMessage();
        homeView.display();
    }

    /**
     * Ajoute un produit au panier après contrôle de la saisie et du stock disponible.
     *
     * @param product produit sélectionné
     * @param quantityInput texte saisi pour la quantité
     */
    public void addToCart(Product product, String quantityInput) {
        if (product == null) {
            if (homeView != null) {
                homeView.showError("Produit invalide.");
            }
            return;
        }

        if (product.getStock() <= 0) {
            if (homeView != null) {
                homeView.showError("Produit en rupture de stock.");
            }
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityInput == null ? "" : quantityInput.trim());
        } catch (NumberFormatException e) {
            if (homeView != null) {
                homeView.showError("Veuillez saisir un entier valide");
            }
            return;
        }

        if (quantity <= 0) {
            if (homeView != null) {
                homeView.showError("La quantité doit être supérieure à zéro");
            }
            return;
        }

        boolean added = cart.addProduct(product, quantity);
        if (!added) {
            if (homeView != null) {
                homeView.showError("Stock insuffisant (reste : " + product.getStock() + ")");
            }
            return;
        }

        if (homeView != null) {
            homeView.updateCartCounter(cart.getTotalItemCount());
            homeView.showSuccess("Ajouté au panier : " + quantity + " x " + product.getName());
        }
    }

    /**
     * Affiche l'écran panier.
     */
    public void showCart() {
        hideOtherWindows(cartView);
        if (cartView == null) {
            cartView = new CartView(this);
        }
        cartView.setCart(cart);
        cartView.clearMessage();
        cartView.display();
    }

    /**
     * Valide le panier et ouvre l'écran « Informations de livraison » si le panier n'est pas vide.
     */
    public void validateCart() {
        if (cart.isEmpty()) {
            if (cartView != null) {
                cartView.showError("Votre panier est vide");
            }
            return;
        }

        hideOtherWindows(deliveryInfoView);
        if (deliveryInfoView == null) {
            deliveryInfoView = new DeliveryInfoView(this);
        }
        deliveryInfoView.setTotalAmount(cart.getTotal());
        deliveryInfoView.clearFields();
        deliveryInfoView.clearMessage();
        deliveryInfoView.display();
    }

    /**
     * Valide les informations acheteur, vérifie et décrémente les stocks,
     * enregistre la commande avec un numéro de transaction unique, vide le panier
     * et affiche l'écran de confirmation.
     *
     * @param lastName nom de l'acheteur
     * @param firstName prénom de l'acheteur
     * @param phoneNumber numéro de téléphone
     * @param email adresse mail
     * @param deliveryAddress adresse de livraison
     */
    public void validateOrder(
            String lastName,
            String firstName,
            String phoneNumber,
            String email,
            String deliveryAddress) {

        if (isBlank(lastName)
                || isBlank(firstName)
                || isBlank(phoneNumber)
                || isBlank(email)
                || isBlank(deliveryAddress)) {
            if (deliveryInfoView != null) {
                deliveryInfoView.showError("Information(s) manquante(s)");
            }
            return;
        }

        if (cart.isEmpty()) {
            if (deliveryInfoView != null) {
                deliveryInfoView.showError("Votre panier est vide");
            }
            return;
        }

        String transactionNumber = orderRepository.nextTransactionNumber();
        Order order = new Order(
                transactionNumber,
                lastName.trim(),
                firstName.trim(),
                phoneNumber.trim(),
                email.trim(),
                deliveryAddress.trim(),
                cart.getLines()
        );

        if (!order.confirm()) {
            if (deliveryInfoView != null) {
                deliveryInfoView.showError("Stock insuffisant pour valider la commande.");
            }
            return;
        }

        for (var line : order.getLines()) {
            productRepository.updateStock(line.getProduct());
        }

        orderRepository.saveOrder(order);
        this.lastConfirmedOrder = order;
        cart.clear();

        if (homeView != null) {
            homeView.setProducts(productRepository.findAll());
            homeView.updateCartCounter(0);
        }

        hideOtherWindows(confirmationView);
        if (confirmationView == null) {
            confirmationView = new ConfirmationView(this);
        }
        confirmationView.setOrder(order);
        confirmationView.display();
    }

    public Order getLastConfirmedOrder() {
        return lastConfirmedOrder;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void hideOtherWindows(Object keepOpen) {
        if (homeView != null && homeView != keepOpen) {
            homeView.hideWindow();
        }
        if (cartView != null && cartView != keepOpen) {
            cartView.hideWindow();
        }
        if (deliveryInfoView != null && deliveryInfoView != keepOpen) {
            deliveryInfoView.hideWindow();
        }
        if (confirmationView != null && confirmationView != keepOpen) {
            confirmationView.hideWindow();
        }
    }
}
