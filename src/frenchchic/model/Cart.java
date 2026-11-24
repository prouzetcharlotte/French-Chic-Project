package frenchchic.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Panier du client (couche Model). Il reste en mémoire le temps de la session : il n'est pas
 * enregistré en base (l'exigence de conservation pendant 10 ans ne concerne pas le panier).
 *
 * Règle métier : on ne peut pas mettre dans le panier plus d'exemplaires d'un produit
 * que son stock.
 */
public class Cart {

    /** Lignes du panier : une par produit (composition Cart ◆— CartLine). */
    private final List<CartLine> lines = new ArrayList<>();

    /** Crée un panier vide. */
    public Cart() {
    }

    /**
     * Ajoute un produit au panier, sans modifier le stock. Si le produit est déjà dans le
     * panier, la quantité de sa ligne augmente.
     *
     * @param product  produit à ajouter
     * @param quantity quantité à ajouter, strictement positive
     * @return true si le produit est ajouté, false si la quantité est négative ou nulle ou
     *         dépasse la quantité encore disponible (le panier reste alors inchangé)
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

    /**
     * Renvoie la quantité de ce produit déjà dans le panier (0 s'il n'y est pas).
     *
     * @param product produit recherché
     * @return la quantité de ce produit déjà dans le panier (0 s'il n'y est pas)
     */
    public int getQuantity(Product product) {
        CartLine line = findLine(product);
        return (line == null) ? 0 : line.getQuantity();
    }

    /**
     * Calcule la quantité encore disponible d'un produit pour ce client. Elle sert à
     * l'affichage de l'accueil et à la vérification de l'ajout au panier.
     *
     * @param product produit concerné
     * @return le stock du produit moins la quantité déjà dans le panier
     */
    public int getAvailableQuantity(Product product) {
        return product.getStock() - getQuantity(product);
    }

    /**
     * Renvoie le nombre total d'articles dans le panier (somme des quantités de toutes les
     * lignes), affiché sur le bouton « Mon panier ».
     *
     * @return le nombre total d'articles dans le panier (somme des quantités de toutes les
     *         lignes), affiché sur le bouton « Mon panier »
     */
    public int getItemCount() {
        int count = 0;
        for (CartLine line : lines) {
            count += line.getQuantity();
        }
        return count;
    }

    /**
     * Renvoie une copie de la liste des lignes du panier, dans l'ordre d'ajout.
     *
     * @return une copie de la liste des lignes du panier, dans l'ordre d'ajout
     */
    public List<CartLine> getLines() {
        return new ArrayList<>(lines);
    }

    /**
     * Renvoie le montant total du panier, en euros (somme des sous-totaux).
     *
     * @return le montant total du panier, en euros (somme des sous-totaux)
     */
    public double getTotal() {
        double total = 0.0;
        for (CartLine line : lines) {
            total += line.getSubtotal();
        }
        return total;
    }

    /**
     * Renvoie true si le panier ne contient aucune ligne.
     *
     * @return true si le panier ne contient aucune ligne
     */
    public boolean isEmpty() {
        return lines.isEmpty();
    }

    /** Vide le panier (appelé après l'enregistrement de la commande). */
    public void clear() {
        lines.clear();
    }

    /**
     * Cherche la ligne d'un produit. Les produits sont comparés par identifiant.
     *
     * @param product produit recherché
     * @return la ligne du produit, ou null s'il n'est pas dans le panier
     */
    private CartLine findLine(Product product) {
        for (CartLine line : lines) {
            if (line.getProduct().getId().equals(product.getId())) {
                return line;
            }
        }
        return null;
    }
}