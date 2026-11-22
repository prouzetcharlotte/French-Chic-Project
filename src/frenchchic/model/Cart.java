package frenchchic.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Panier du client. Il reste en mémoire le temps de la session : il n'est pas
 * enregistré en base (exigence de conservation des 10 ans : hors panier).
 *
 * Règle métier : on ne peut pas mettre dans le panier plus d'exemplaires que le stock.
 */
public class Cart {

    private final List<CartLine> lines = new ArrayList<>();

    /**
     * Ajoute un produit au panier, sans toucher au stock.
     *
     * @param product  produit à ajouter
     * @param quantity quantité à ajouter, strictement positive
     * @return false si la quantité dépasse la quantité encore disponible
     *         (le panier reste inchangé)
     */
    public boolean addProduct(Product product, int quantity) {
        if (quantity <= 0 || quantity > getAvailableQuantity(product)) {
            return false;
        }
        CartLine line = findLine(product);
        if (line == null) {
            lines.add(new CartLine(product, quantity));
        } else {
            line.addQuantity(quantity);
        }
        return true;
    }

    /** @return quantité de ce produit déjà dans le panier (0 s'il n'y est pas) */
    public int getQuantity(Product product) {
        CartLine line = findLine(product);
        return (line == null) ? 0 : line.getQuantity();
    }

    /** @return stock du produit moins la quantité déjà dans le panier */
    public int getAvailableQuantity(Product product) {
        return product.getStock() - getQuantity(product);
    }

    /** @return nombre total d'articles dans le panier (somme des quantités) */
    public int getItemCount() {
        int count = 0;
        for (CartLine line : lines) {
            count += line.getQuantity();
        }
        return count;
    }

    public List<CartLine> getLines() {
        return new ArrayList<>(lines);
    }

    /** @return montant total du panier */
    public double getTotal() {
        double total = 0.0;
        for (CartLine line : lines) {
            total += line.getSubtotal();
        }
        return total;
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    /** Vide le panier. */
    public void clear() {
        lines.clear();
    }

    // Les produits sont comparés par identifiant : l'objet Product peut avoir été relu en base.
    private CartLine findLine(Product product) {
        for (CartLine line : lines) {
            if (line.getProduct().getId().equals(product.getId())) {
                return line;
            }
        }
        return null;
    }
}
