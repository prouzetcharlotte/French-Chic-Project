package frenchchic.controller;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import frenchchic.model.BuyerInfoValidator;
import frenchchic.model.Cart;
import frenchchic.model.CartLine;
import frenchchic.model.Category;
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

    /** Valeur de currentScreen : écran d'accueil. */
    public static final String HOME = "HOME";
    /** Valeur de currentScreen : écran panier. */
    public static final String CART = "CART";
    /** Valeur de currentScreen : écran « Informations de livraison ». */
    public static final String DELIVERY = "DELIVERY";
    /** Valeur de currentScreen : écran de confirmation. */
    public static final String CONFIRMATION = "CONFIRMATION";

    /** Accès aux produits en base. */
    private final ProductRepository productRepository = new ProductRepository();
    /** Accès aux commandes en base. */
    private final OrderRepository orderRepository = new OrderRepository();

    /** Panier de la session, gardé en mémoire uniquement. */
    private final Cart cart = new Cart();
    /** Produits du catalogue, chargés depuis la base au premier affichage de l'accueil. */
    private List<Product> products = new ArrayList<>();
    /** Dernière commande enregistrée, affichée par l'écran de confirmation. */
    private Order lastOrder;
    /** Écran à afficher : HOME, CART, DELIVERY ou CONFIRMATION (consulté par la vue). */
    private String currentScreen = HOME;

    /** Crée le contrôleur ; au premier lancement, la base et ses produits de départ sont créés. */
    public PurchaseController() {
    }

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

    /**
     * Renvoie les produits du catalogue, sous forme de références opaques pour la vue.
     *
     * @return les produits du catalogue, sous forme de références opaques pour la vue
     */
    public List<Object> getProducts() {
        return new ArrayList<Object>(products);
    }

    /**
     * Renvoie les noms des catégories, triés par ordre alphabétique, pour les boutons de
     * filtre de l'écran d'accueil.
     *
     * @return les noms des catégories, triés par ordre alphabétique
     */
    public List<String> getCategories() {
        if (products.isEmpty()) {
            products = productRepository.findAll();
        }
        Set<String> names = new java.util.TreeSet<>();
        for (Product product : products) {
            Category category = product.getCategory();
            if (category != null) {
                names.add(category.getName());
            }
        }
        return new ArrayList<>(names);
    }

    /**
     * Renvoie les produits d'une catégorie dont le libellé contient un mot-clé (recherche
     * faite en base, par ProductRepository.search()). Les deux critères sont facultatifs et se
     * cumulent. Les produits renvoyés sont les mêmes objets que ceux de getProducts() : le
     * panier et les stocks restent donc cohérents, quel que soit le filtre affiché.
     *
     * @param category nom d'une catégorie obtenu par getCategories() ; null ou vide : toutes
     *                 les catégories
     * @param keyword  mot-clé saisi par le client, sans tenir compte des majuscules ; null ou
     *                 vide : tous les libellés
     * @return les produits trouvés, sous forme de références opaques pour la vue, dans l'ordre
     *         du catalogue (liste vide s'il n'y en a aucun)
     */
    public List<Object> filterProducts(String category, String keyword) {
        if (products.isEmpty()) {
            products = productRepository.findAll();
        }
        Set<UUID> foundIds = new HashSet<>();
        for (Product found : productRepository.search(category, keyword)) {
            foundIds.add(found.getId());
        }
        List<Object> result = new ArrayList<>();
        for (Product product : products) {
            if (foundIds.contains(product.getId())) {
                result.add(product);
            }
        }
        return result;
    }

    /**
     * Renvoie le nom de la catégorie du produit.
     *
     * @param product produit, sous forme de référence opaque obtenue par getProducts() ou
     *                filterProducts()
     * @return le nom de la catégorie du produit, ou une chaîne vide s'il n'en a pas
     */
    public String getProductCategory(Object product) {
        Category category = asProduct(product).getCategory();
        return (category == null) ? "" : category.getName();
    }

    /**
     * Renvoie le libellé du produit.
     *
     * @param product produit, sous forme de référence opaque obtenue par getProducts()
     * @return le libellé du produit
     */
    public String getProductLabel(Object product) {
        return asProduct(product).getName();
    }

    /**
     * Renvoie le prix unitaire du produit, en euros.
     *
     * @param product produit, sous forme de référence opaque obtenue par getProducts()
     * @return le prix unitaire du produit, en euros
     */
    public double getProductPrice(Object product) {
        return asProduct(product).getPrice();
    }

    /**
     * Renvoie la quantité encore disponible : stock moins quantité déjà dans le panier.
     *
     * @param product produit, sous forme de référence opaque obtenue par getProducts()
     * @return la quantité encore disponible : stock moins quantité déjà dans le panier
     */
    public int getAvailableQuantity(Object product) {
        return cart.getAvailableQuantity(asProduct(product));
    }

    /**
     * Renvoie le libellé du produit le plus populaire d'après les commandes enregistrées,
     * ou {@code null} s'il n'y a encore aucune commande.
     *
     * @return le libellé du produit le plus populaire, ou {@code null} si aucun achat enregistré
     */
    public String getMostPopularProductLabel() {
        Product popular = productRepository.findMostPopularProduct();
        return (popular == null) ? null : popular.getName();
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
        if (!cart.addProduct(p, quantity)) {
            return "Stock insuffisant (reste : " + cart.getAvailableQuantity(p) + ")";
        }
        return null;
    }

    /**
     * Renvoie le nombre total d'articles dans le panier, affiché sur le bouton « Mon panier ».
     *
     * @return le nombre total d'articles dans le panier, affiché sur le bouton « Mon panier »
     */
    public int getCartItemCount() {
        return cart.getItemCount();
    }

    // ----- Écran panier -----

    /** Demande l'affichage de l'écran panier (currentScreen passe à CART). */
    public void showCart() {
        currentScreen = CART;
    }

    /**
     * Renvoie une ligne par produit du panier : {libellé, quantité, prix unitaire, sous-total}.
     *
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

    /**
     * Renvoie le montant total du panier, en euros.
     *
     * @return le montant total du panier, en euros
     */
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
     * @param lastName  nom saisi par l'acheteur
     * @param firstName prénom saisi par l'acheteur
     * @param phone     numéro de téléphone saisi par l'acheteur
     * @param email     adresse mail saisie par l'acheteur
     * @param address   adresse de livraison saisie par l'acheteur
     * @return null si la commande est enregistrée, sinon le message d'erreur à afficher
     *         (l'écran reste « informations de livraison »)
     */
    public String validateOrder(String lastName, String firstName, String phone,
            String email, String address) {
        String validationError = BuyerInfoValidator.validate(
                lastName, firstName, phone, email, address);
        if (validationError != null) {
            return validationError;
        }

        String transactionNumber = orderRepository.nextTransactionNumber();
        Order order = new Order(transactionNumber, lastName.trim(), firstName.trim(),
                phone.trim(), email.trim(), address.trim(), cart);

        // Le modèle ne connaît pas la persistance : Order.confirm() décrémente les stocks en
        // mémoire, puis saveOrder() enregistre les stocks, la commande et ses lignes en une
        // seule transaction JPA (sprint 3 : updateStock() est supprimée).
        if (!order.confirm()) {
            return stockErrorMessage(order);
        }
        orderRepository.saveOrder(order);

        lastOrder = order;
        cart.clear();
        currentScreen = CONFIRMATION;
        return null;
    }

    // ----- Écran de confirmation -----

    /**
     * Renvoie le numéro de transaction de la dernière commande enregistrée.
     *
     * @return le numéro de transaction de la dernière commande enregistrée
     */
    public String getTransactionNumber() {
        return lastOrder.getTransactionNumber();
    }

    /**
     * Renvoie une ligne par produit commandé : {libellé, quantité, prix unitaire, sous-total}.
     *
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

    /**
     * Renvoie le montant total de la dernière commande, à payer à la livraison, en euros.
     *
     * @return le montant total de la dernière commande, à payer à la livraison, en euros
     */
    public double getOrderTotal() {
        return lastOrder.getTotal();
    }

    /**
     * Renvoie le prénom et le nom de l'acheteur de la dernière commande, ex. « Marie Dupont ».
     *
     * @return le prénom et le nom de l'acheteur de la dernière commande, ex. « Marie Dupont »
     */
    public String getCustomerName() {
        return lastOrder.getFirstName() + " " + lastOrder.getLastName();
    }

    /**
     * Renvoie l'adresse de livraison de la dernière commande.
     *
     * @return l'adresse de livraison de la dernière commande
     */
    public String getDeliveryAddress() {
        return lastOrder.getDeliveryAddress();
    }

    // ----- Navigation -----

    /**
     * Renvoie l'écran à afficher : HOME, CART, DELIVERY ou CONFIRMATION.
     *
     * @return l'écran à afficher : HOME, CART, DELIVERY ou CONFIRMATION
     */
    public String getCurrentScreen() {
        return currentScreen;
    }

    // ----- Méthodes privées -----

    /**
     * Renvoie le même objet, vu comme un Product.
     *
     * @param product référence opaque reçue de la vue
     * @return le même objet, vu comme un Product
     */
    private static Product asProduct(Object product) {
        return (Product) product;
    }

    /**
     * Renvoie le montant au format français, ex. « 29,99 € ».
     *
     * @param price montant en euros
     * @return le montant au format français, ex. « 29,99 € »
     */
    private static String formatPrice(double price) {
        return String.format(Locale.FRANCE, "%.2f €", price);
    }

    /**
     * Renvoie le message « Stock insuffisant (reste : n) » pour la première ligne dont le stock est trop bas.
     *
     * @param order commande dont la confirmation a échoué
     * @return le message « Stock insuffisant (reste : n) » pour la première ligne dont le
     *         stock est trop bas
     */
    private static String stockErrorMessage(Order order) {
        for (OrderLine line : order.getLines()) {
            if (line.getQuantity() > line.getProduct().getStock()) {
                return "Stock insuffisant (reste : " + line.getProduct().getStock() + ")";
            }
        }
        return "Stock insuffisant";
    }
}