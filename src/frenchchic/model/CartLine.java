package frenchchic.model;

/**
 * Ligne du panier (couche Model) : un produit et la quantité choisie par le client.
 * Une ligne n'existe qu'à l'intérieur d'un panier (composition Cart ◆— CartLine).
 */
public class CartLine {

    /** Produit de la ligne. */
    private final Product product;
    /** Quantité de ce produit dans le panier. */
    private int quantity;

    /**
     * Crée une ligne de panier (appelé uniquement par Cart).
     *
     * @param product  produit choisi
     * @param quantity quantité choisie, strictement positive
     */
    CartLine(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    /**
     * Renvoie le produit de cette ligne.
     *
     * @return le produit de cette ligne
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Renvoie la quantité de ce produit dans le panier.
     *
     * @return la quantité de ce produit dans le panier
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Ajoute des exemplaires à cette ligne (appelé uniquement par Cart, quand le client
     * ajoute un produit déjà présent dans le panier).
     *
     * @param extra nombre d'exemplaires à ajouter
     */
    void addQuantity(int extra) {
        this.quantity += extra;
    }

    /**
     * Renvoie le sous-total de la ligne : prix unitaire du produit multiplié par la quantité.
     *
     * @return le sous-total de la ligne : prix unitaire du produit multiplié par la quantité
     */
    public double getSubtotal() {
        return product.getPrice() * quantity;
    }
}