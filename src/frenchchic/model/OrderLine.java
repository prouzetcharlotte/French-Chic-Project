package frenchchic.model;

import java.util.Objects;

/**
 * Représente une ligne d'une commande validée (fige le prix unitaire au moment de la commande).
 */
public class OrderLine {

    private final Product product;
    private final int quantity;
    private final double unitPrice;

    /**
     * Crée une ligne de commande.
     *
     * @param product produit commandé
     * @param quantity quantité commandée (strictement positive)
     * @param unitPrice prix unitaire (positif ou nul)
     */
    public OrderLine(Product product, int quantity, double unitPrice) {
        this.product = Objects.requireNonNull(product, "Le produit ne peut pas être nul.");
        if (quantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à zéro.");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Le prix unitaire ne peut pas être négatif.");
        }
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

    /**
     * Calcule le sous-total de cette ligne de commande.
     *
     * @return prix unitaire * quantité
     */
    public double getSubtotal() {
        return unitPrice * quantity;
    }
}

