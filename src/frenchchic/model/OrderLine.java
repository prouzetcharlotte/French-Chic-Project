package frenchchic.model;

/**
 * Ligne d'une commande : un produit, la quantité commandée et le prix unitaire
 * au moment de la commande. Correspond à la table order_line.
 */
public class OrderLine {

    private final Product product;
    private final int quantity;
    private final double unitPrice;

    OrderLine(Product product, int quantity, double unitPrice) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getSubtotal() {
        return unitPrice * quantity;
    }
}
