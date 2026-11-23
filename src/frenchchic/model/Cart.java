package frenchchic.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Panier temporaire conservé en mémoire pendant la session client.
 * <p>
 * Permet d'ajouter plusieurs produits différents et de calculer le montant total.
 */
public class Cart {

    private final List<CartLine> lines = new ArrayList<>();

    /**
     * Ajoute un produit et une quantité au panier si le stock global le permet
     * (en tenant compte de la quantité déjà présente dans le panier).
     *
     * @param product produit à ajouter
     * @param quantity quantité demandée (strictement positive)
     * @return {@code true} si l'ajout est accepté, {@code false} si le stock disponible est insuffisant
     * @throws IllegalArgumentException si {@code quantity <= 0}
     */
    public boolean addProduct(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Produit invalide.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à zéro.");
        }

        int existingQuantity = getQuantity(product);
        if (existingQuantity + quantity > product.getStock()) {
            return false;
        }

        for (CartLine line : lines) {
            if (line.getProduct().equals(product)) {
                line.addQuantity(quantity);
                return true;
            }
        }
        lines.add(new CartLine(product, quantity));
        return true;
    }

    /**
     * Retourne la quantité déjà présente dans le panier pour un produit donné.
     *
     * @param product produit recherché
     * @return quantité dans le panier (0 si absent)
     */
    public int getQuantity(Product product) {
        if (product == null) {
            return 0;
        }
        for (CartLine line : lines) {
            if (line.getProduct().equals(product)) {
                return line.getQuantity();
            }
        }
        return 0;
    }

    /**
     * Retourne le nombre total d'articles (somme des quantités) dans le panier.
     *
     * @return nombre total d'articles
     */
    public int getTotalItemCount() {
        int count = 0;
        for (CartLine line : lines) {
            count += line.getQuantity();
        }
        return count;
    }

    /**
     * Retourne la liste non modifiable des lignes du panier.
     *
     * @return lignes du panier
     */
    public List<CartLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    /**
     * Calcule le montant total du panier.
     *
     * @return montant total
     */
    public double getTotal() {
        double total = 0.0;
        for (CartLine line : lines) {
            total += line.getSubtotal();
        }
        return total;
    }

    /**
     * Indique si le panier est vide.
     *
     * @return {@code true} si le panier ne contient aucune ligne
     */
    public boolean isEmpty() {
        return lines.isEmpty();
    }

    /**
     * Vide le panier.
     */
    public void clear() {
        lines.clear();
    }
}
