package frenchchic.model;

import java.util.UUID;

/**
 * Produit du catalogue (couche Model). Correspond à la table product.
 *
 * Sprint 2 : le produit du jour disparaît (attribut ofTheDay supprimé) et le catalogue
 * n'est plus une liste en mémoire : il est enregistré en base par la couche Persistence
 * (ProductRepository). Le modèle ne dépend pas de la base de données.
 */
public class Product {

    /** Identifiant unique, clé primaire de la table product. */
    private final UUID id;
    /** Libellé du produit. */
    private final String name;
    /** Description du produit (non affichée au sprint 2). */
    private final String description;
    /** Prix unitaire, en euros. */
    private final double price;
    /** Quantité en stock. */
    private int stock;

    /**
     * Crée un produit tel qu'il est enregistré en base (utilisé par ProductRepository).
     *
     * @param id          identifiant unique du produit
     * @param name        libellé du produit, ni null ni vide
     * @param description description du produit (null est remplacé par une chaîne vide)
     * @param stock       quantité en stock, positive ou nulle
     * @param price       prix unitaire en euros, positif ou nul
     * @throws IllegalArgumentException si le libellé est vide, ou si le stock ou le prix est négatif
     */
    public Product(UUID id, String name, String description, int stock, double price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'article ne peut pas être vide");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Le stock ne peut pas être négatif : " + stock);
        }
        if (price < 0 || Double.isNaN(price)) {
            throw new IllegalArgumentException("Prix invalide : " + price);
        }
        this.id = id;
        this.name = name;
        this.description = (description == null) ? "" : description;
        this.stock = stock;
        this.price = price;
    }

    /**
     * Renvoie l'identifiant unique du produit (clé primaire de la table product).
     *
     * @return l'identifiant unique du produit (clé primaire de la table product)
     */
    public UUID getId() {
        return id;
    }

    /**
     * Renvoie le libellé du produit, ex. « Pull en lin ».
     *
     * @return le libellé du produit, ex. « Pull en lin »
     */
    public String getName() {
        return name;
    }

    /**
     * Renvoie la description du produit, enregistrée en base (non affichée au sprint 2).
     *
     * @return la description du produit, enregistrée en base (non affichée au sprint 2)
     */
    public String getDescription() {
        return description;
    }

    /**
     * Renvoie le prix unitaire du produit, en euros.
     *
     * @return le prix unitaire du produit, en euros
     */
    public double getPrice() {
        return price;
    }

    /**
     * Renvoie la quantité actuellement en stock.
     *
     * @return la quantité actuellement en stock
     */
    public int getStock() {
        return stock;
    }

    /**
     * Retire une quantité du stock (appelé par Order.confirm() à la validation de la commande).
     *
     * @param quantity nombre d'articles à retirer, strictement positif
     * @return true si le stock a été décrémenté, false s'il est insuffisant (le stock reste inchangé)
     * @throws IllegalArgumentException si la quantité est négative ou nulle
     */
    public boolean decrementStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive : " + quantity);
        }
        if (quantity > stock) {
            return false;
        }
        stock -= quantity;
        return true;
    }
}