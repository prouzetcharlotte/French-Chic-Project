package frenchchic.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Représente un produit du catalogue French Chic.
 * <p>
 * Conserve l'identifiant unique, le nom, le prix unitaire et la quantité en stock.
 */
public class Product {

    private final UUID id;
    private String name;
    private double price;
    private int stock;

    /**
     * Crée un produit avec un nouvel identifiant aléatoire.
     *
     * @param name nom du produit (non vide)
     * @param price prix unitaire (positif ou nul)
     * @param stock quantité disponible en stock (positive ou nulle)
     */
    public Product(String name, double price, int stock) {
        this(UUID.randomUUID(), name, price, stock);
    }

    /**
     * Crée un produit avec un identifiant existant (par exemple issu de la base de données).
     *
     * @param id identifiant unique du produit
     * @param name nom du produit (non vide)
     * @param price prix unitaire (positif ou nul)
     * @param stock quantité disponible en stock (positive ou nulle)
     */
    public Product(UUID id, String name, double price, int stock) {
        this.id = (id == null) ? UUID.randomUUID() : id;
        setName(name);
        setPrice(price);
        setStock(stock);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Définit le nom du produit.
     *
     * @param name nom non nul et non vide
     * @throws IllegalArgumentException si le nom est nul ou vide
     */
    public final void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom du produit ne peut pas être vide.");
        }
        this.name = name.trim();
    }

    public double getPrice() {
        return price;
    }

    /**
     * Définit le prix unitaire du produit.
     *
     * @param price prix positif ou nul (et non NaN)
     * @throws IllegalArgumentException si le prix est négatif ou NaN
     */
    public final void setPrice(double price) {
        if (price < 0 || Double.isNaN(price) || Double.isInfinite(price)) {
            throw new IllegalArgumentException("Prix invalide : " + price);
        }
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    /**
     * Définit la quantité en stock.
     *
     * @param stock quantité positive ou nulle
     * @throws IllegalArgumentException si le stock est négatif
     */
    public final void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Le stock ne peut pas être négatif : " + stock);
        }
        this.stock = stock;
    }

    /**
     * Décrémente le stock d'une quantité donnée si le stock est suffisant.
     *
     * @param quantity quantité à retirer (strictement positive)
     * @return {@code true} si le retrait a été effectué, {@code false} si stock insuffisant
     * @throws IllegalArgumentException si {@code quantity <= 0}
     */
    public boolean decrementStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à zéro : " + quantity);
        }
        if (quantity > this.stock) {
            return false;
        }
        this.stock -= quantity;
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}