package frenchchic.model;

/**
 * Ligne du panier : un produit et la quantité choisie par le client.
 */
public class CartLine {

    private final Product product;
    private int quantity;

    CartLine(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    /** Ajoute des exemplaires à cette ligne (appelé uniquement par Cart). */
    void addQuantity(int extra) {
        this.quantity += extra;
    }

    /** @return prix unitaire du produit multiplié par la quantité */
    public double getSubtotal() {
        return product.getPrice() * quantity;
    }
}
