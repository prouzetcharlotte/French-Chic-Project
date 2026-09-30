package data;

import java.util.UUID;
import java.util.ArrayList;

/**
 * Article vendu dans la boutique
 * 
 * @author Yseult Canac--Pons
 */

public class Product {
    private static final ArrayList<Product> products = new ArrayList<>();
    
    private final UUID id = UUID.randomUUID();
    private String name;
    private String description;
    private int stock;
    private double price;
    private boolean ofTheDay = false;
    
    // ----- Constructeurs -----
    
    public Product() {
        this("Nom de l'article inconnu");
    }
    
    public Product(String name) {
        this(name, "");
    }
    
    public Product(String name, String description) {
        this(name, description, 0, 0.0);
    }
    
    public Product(String name, String description, int stock, double price) {
        setName(name);
        setDescription(description);
        setStock(stock);
        setPrice(price);
        products.add(this); // ajout automatique au catalogue
    }
    
    // ----- Getters / Setters -----
    
    public UUID getId() {
        return this.id;
    }
    
    public String getName() {
        return this.name;
    }
    
    /**
     * @param name nom de l'article, ni null ni vide
     * @throws IllegalArgumentException si le nom est null ou vide
     */
    public final void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'article ne peut pas être vide");
        }
        this.name = name;
    }
    
    public String getDescription() {
        return this.description;
    }
    
    /**
     * @param description description de l'article (null est remplacé par une chaîne vide)
     */
    public final void setDescription(String description) {
        this.description = (description == null) ? "" : description;
    }
    
    public int getStock() {
        return this.stock;
    }
    
    /** 
     * @param stock quantité en stock, positive ou nulle
     * @throws IllegalArgumentException si le stock est négatif
     */
    public final void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Le stock ne peut pas être négatif : " + stock);
        }
        this.stock = stock;
    }
    
    public double getPrice() {
        return this.price;
    }
    
    /**
     * @param price prix de l'article, positif ou nul
     * @throws IllegalArgumentException si le prix est négatif ou n'est pas un nombre
     */
    public final void setPrice(double price) {
        if (price < 0 || Double.isNaN(price)) {
            throw new IllegalArgumentException("Prix invalide : " + price);
        }
        this.price = price;
    }
    
    public boolean isOfTheDay() {
        return ofTheDay;
    }
    
    /**
     * Définit ce produit comme produit du jour ou non.
     * 
     * @param ofTheDay true pour en faire le produit du jour
     * Un seul produit du jour à la fois : les autres perdent ce statut.
     */
    public void setOfTheDay(boolean ofTheDay) {
        if (ofTheDay) {
            for (Product p : products) {
                p.ofTheDay = false;
            }
        }
        this.ofTheDay = ofTheDay;
    }
    
    public void toggleOfTheDay() {
        setOfTheDay(!ofTheDay);
    }
    
    // ----- Gestion du stock -----
    
    /**
     * Retire un article du stock.
     * 
     * @return false si le stock est vide (le stock est inchangé)
     */
    public boolean decrementStock() {
        return decrementStock(1);
    }
    
    /**
     * Retire une quantité du stock.
     * 
     * @param quantity nombre d'articles à retirer, strictement positif
     * @return false si le stock est insuffisant (le stock reste inchangé)
     * @throws IllegalArgumentException si la quantité est négative ou nulle
     */
    public boolean decrementStock(int quantity) {
        checkPositive(quantity);
        if (quantity > stock) {
            return false;
        }
        stock -= quantity;
        return true;
    }
    
    /** Ajoute un article au stock. */
    public void incrementStock() {
        incrementStock(1);
    }
    
    /**
     * Ajoute une quantité au stock.
     * 
     * @param quantity nombre d'articles à ajouter, strictement positif
     * @throws IllegalArgumentException si la quantité est négative ou nulle
     * @throws  ArithmeticException si le stock dépasse la valeur maximale d'un int
     */
    public void incrementStock(int quantity) {
        checkPositive(quantity);
        stock = Math.addExact(stock, quantity);
    }
    
    private static void checkPositive(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive : " + quantity);
        }
    }
    
    /** Vide le catalogue (utilisé par les tests). */
    static void clearCatalogue() {
        products.clear();
    }
    
    // ----- Rechercher Produit du jour -----
    
    /**
     * Recherche le produit du jour dans le catalogue.
     * 
     * @return le produit du jour, ou null s'il n'y en a pas
     */
    public static Product findProductOfTheDay() {
        for (Product p : products) {
            if (p.isOfTheDay()) {
                return p;
            }
        }
        return null;
    }
    
    // ----- Affichage -----
    
    @Override
    public String toString() {
        String s = "Nom : " + this.name + "\nDescription : " + this.description + "\nPrix : " + this.price + "\nStock restant : " + this.stock;
        return s;    
    }
}
