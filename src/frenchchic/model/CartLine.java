package frenchchic.model;

import java.util.Objects;

/**
 * Représente une ligne du panier : un produit et la quantité sélectionnée.
 */
public class CartLine {

    private final Product product;
    private int quantity;

    /**
     * Crée une ligne de panier.
     *
     * @param product produit sélectionné
     * @param quantity quantité (strictement positive)
     */
    public CartLine(Product product, int quantity) {
        this.product = Objects.requireNonNull(product, "Le produit ne peut pas être nul.");
        setQuantity(quantity);
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    /**
     * Met à jour la quantité de la ligne.
     *
     * @param quantity nouvelle quantité (strictement positive)
     * @throws IllegalArgumentException si {@code quantity <= 0}
     */
    public final void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à zéro.");
        }
        this.quantity = quantity;
    }

    /**
     * Ajoute une quantité supplémentaire à cette ligne.
     *
     * @param additionalQuantity quantité à ajouter (strictement positive)
     */
    public void addQuantity(int additionalQuantity) {
        if (additionalQuantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à zéro.");
        }
        this.quantity += additionalQuantity;
    }

    /**
     * Calcule le sous-total de la ligne (prix unitaire * quantité).
     *
     * @return sous-total en euros
     */
    public double getSubtotal() {
        return product.getPrice() * quantity;
    }
}
