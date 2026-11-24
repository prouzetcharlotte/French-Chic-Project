package frenchchic.model;

/**
 * Ligne d'une commande (couche Model) : un produit, la quantité commandée et le prix unitaire
 * au moment de la commande. Correspond à la table order_line. Une ligne n'existe qu'à
 * l'intérieur d'une commande (composition Order ◆— OrderLine).
 */
public class OrderLine {

    /** Produit commandé. */
    private final Product product;
    /** Quantité commandée. */
    private final int quantity;
    /** Prix unitaire au moment de la commande, en euros. */
    private final double unitPrice;

    /**
     * Crée une ligne de commande (appelé uniquement par Order).
     *
     * @param product   produit commandé
     * @param quantity  quantité commandée
     * @param unitPrice prix unitaire du produit au moment de la commande, en euros
     */
    OrderLine(Product product, int quantity, double unitPrice) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    /**
     * Renvoie le produit commandé.
     *
     * @return le produit commandé
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Renvoie la quantité commandée.
     *
     * @return la quantité commandée
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Renvoie le prix unitaire au moment de la commande, en euros (enregistré en base).
     *
     * @return le prix unitaire au moment de la commande, en euros (enregistré en base)
     */
    public double getUnitPrice() {
        return unitPrice;
    }

    /**
     * Renvoie le sous-total de la ligne : prix unitaire multiplié par la quantité.
     *
     * @return le sous-total de la ligne : prix unitaire multiplié par la quantité
     */
    public double getSubtotal() {
        return unitPrice * quantity;
    }
}