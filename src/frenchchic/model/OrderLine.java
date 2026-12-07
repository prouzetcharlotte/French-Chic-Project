package frenchchic.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Ligne d'une commande (couche Model) : un produit, la quantité commandée et le prix unitaire
 * au moment de la commande. Correspond à la table order_line. Une ligne n'existe qu'à
 * l'intérieur d'une commande (composition Order ◆— OrderLine).
 *
 * Sprint 3 : OrderLine est une entité JPA ; elle gagne un identifiant technique (id),
 * généré par la base, et connaît sa commande (clé étrangère order_id).
 */
@Entity
@Table(name = "order_line")
public class OrderLine {

    /** Identifiant technique, clé primaire de la table order_line (généré par la base). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /** Commande à laquelle appartient la ligne (clé étrangère order_id). */
    @ManyToOne(optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    /** Produit commandé (clé étrangère product_id). */
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    /** Quantité commandée. */
    @Column(name = "quantity", nullable = false)
    private int quantity;
    /** Prix unitaire au moment de la commande, en euros. */
    @Column(name = "unit_price", nullable = false)
    private double unitPrice;

    /** Constructeur sans paramètre exigé par JPA. */
    protected OrderLine() {
    }

    /**
     * Crée une ligne de commande (appelé uniquement par Order).
     *
     * @param order     commande à laquelle appartient la ligne
     * @param product   produit commandé
     * @param quantity  quantité commandée
     * @param unitPrice prix unitaire du produit au moment de la commande, en euros
     */
    OrderLine(Order order, Product product, int quantity, double unitPrice) {
        this.order = order;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    /**
     * Renvoie le produit commandé.
     *
     * @return le produit commandé
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Renvoie la quantité commandée.
     *
     * @return la quantité commandée
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Renvoie le prix unitaire au moment de la commande, en euros (enregistré en base).
     *
     * @return le prix unitaire au moment de la commande, en euros (enregistré en base)
     */
    public double getUnitPrice() {
        return unitPrice;
    }

    /**
     * Renvoie le sous-total de la ligne : prix unitaire multiplié par la quantité.
     *
     * @return le sous-total de la ligne : prix unitaire multiplié par la quantité
     */
    public double getSubtotal() {
        return unitPrice * quantity;
    }
}