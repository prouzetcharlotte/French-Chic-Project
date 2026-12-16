package frenchchic.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Produit du catalogue (couche Model). Correspond à la table product.
 *
 * Sprint 2 : le produit du jour disparaît (attribut ofTheDay supprimé) et le catalogue
 * n'est plus une liste en mémoire : il est enregistré en base par la couche Persistence
 * (ProductRepository).
 *
 * Sprint 3 : Product est une entité JPA associée à une catégorie (Category) et entretient
 * une relation bidirectionnelle avec les lignes de commande (OrderLine) pour permettre la
 * recherche du produit le plus populaire.
 */
@Entity
@Table(name = "product")
public class Product {

    /** Identifiant unique, clé primaire de la table product (enregistré sous forme de texte). */
    @Id
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "id", length = 36)
    private UUID id;
    /** Libellé du produit. */
    @Column(name = "name", nullable = false)
    private String name;
    /** Description du produit (non affichée). */
    @Column(name = "description", nullable = false)
    private String description;
    /** Prix unitaire, en euros. */
    @Column(name = "price", nullable = false)
    private double price;
    /** Quantité en stock. */
    @Column(name = "stock", nullable = false)
    private int stock;
    /** Catégorie du produit (clé étrangère category_id). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
    /** Lignes de commande associées à ce produit (relation bidirectionnelle avec OrderLine). */
    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    private List<OrderLine> orderLines = new ArrayList<>();

    /** Constructeur sans paramètre exigé par JPA pour recréer un produit lu en base. */
    protected Product() {
    }

    /**
     * Crée un produit (utilisé à l'initialisation de la base et dans les tests).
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
     * Renvoie la description du produit, enregistrée en base (non affichée).
     *
     * @return la description du produit, enregistrée en base (non affichée)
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
     * Renvoie la catégorie associée au produit.
     *
     * @return la catégorie du produit, ou null si aucune catégorie n'est associée
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Associe une catégorie au produit.
     *
     * @param category catégorie à associer au produit
     */
    public void setCategory(Category category) {
        this.category = category;
    }

    /**
     * Renvoie les lignes de commande associées à ce produit (lecture seule).
     *
     * @return liste non modifiable des lignes de commande liées à ce produit
     */
    public List<OrderLine> getOrderLines() {
        return Collections.unmodifiableList(orderLines);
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