package frenchchic.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Commande passée par un acheteur invité, payée à la livraison (couche Model).
 * Correspond à la table customer_order ; ses lignes correspondent à la table order_line.
 *
 * Sprint 3 : Order est une entité JPA. Son nom JPQL est « CustomerOrder », car « Order »
 * est un mot réservé du langage de requêtes (ORDER BY).
 */
@Entity(name = "CustomerOrder")
@Table(name = "customer_order")
public class Order {

    /** Numéro de transaction unique, clé primaire de la table customer_order. */
    @Id
    @Column(name = "transaction_number", length = 20)
    private String transactionNumber;
    /** Nom de l'acheteur. */
    @Column(name = "last_name", nullable = false)
    private String lastName;
    /** Prénom de l'acheteur. */
    @Column(name = "first_name", nullable = false)
    private String firstName;
    /** Numéro de téléphone de l'acheteur. */
    @Column(name = "phone", nullable = false)
    private String phoneNumber;
    /** Adresse mail de l'acheteur. */
    @Column(name = "email", nullable = false)
    private String email;
    /** Adresse de livraison. */
    @Column(name = "delivery_address", nullable = false)
    private String deliveryAddress;
    /**
     * Lignes de la commande : une par produit (composition Order ◆— OrderLine).
     * Enregistrées automatiquement avec la commande (cascade).
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderLine> lines = new ArrayList<>();

    /** Constructeur sans paramètre exigé par JPA. */
    protected Order() {
    }

    /**
     * Crée une commande à partir du contenu du panier. Le panier et les stocks ne sont pas
     * modifiés : le stock n'est décrémenté que par confirm().
     *
     * @param transactionNumber numéro de transaction unique, ex. « TR-20261124-0001 »
     * @param lastName          nom de l'acheteur
     * @param firstName         prénom de l'acheteur
     * @param phoneNumber       numéro de téléphone de l'acheteur
     * @param email             adresse mail de l'acheteur
     * @param deliveryAddress   adresse de livraison
     * @param cart              panier dont les lignes deviennent les lignes de la commande
     */
    public Order(String transactionNumber, String lastName, String firstName,
            String phoneNumber, String email, String deliveryAddress, Cart cart) {
        this.transactionNumber = transactionNumber;
        this.lastName = lastName;
        this.firstName = firstName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.deliveryAddress = deliveryAddress;
        for (CartLine line : cart.getLines()) {
            lines.add(new OrderLine(this, line.getProduct(), line.getQuantity(),
                    line.getProduct().getPrice()));
        }
    }

    /**
     * Confirme la commande en deux temps : vérifie d'abord le stock de chaque produit
     * commandé, puis, seulement si tous sont suffisants, décrémente chaque stock.
     *
     * @return true si tous les stocks ont été décrémentés, false si un stock est insuffisant
     *         (aucun stock n'est alors modifié)
     */
    public boolean confirm() {
        for (OrderLine line : lines) {
            if (line.getQuantity() > line.getProduct().getStock()) {
                return false;
            }
        }
        for (OrderLine line : lines) {
            line.getProduct().decrementStock(line.getQuantity());
        }
        return true;
    }

    /**
     * Renvoie une copie de la liste des lignes de la commande.
     *
     * @return une copie de la liste des lignes de la commande
     */
    public List<OrderLine> getLines() {
        return new ArrayList<>(lines);
    }

    /**
     * Renvoie le montant total de la commande, à payer à la livraison, en euros.
     *
     * @return le montant total de la commande, à payer à la livraison, en euros
     */
    public double getTotal() {
        double total = 0.0;
        for (OrderLine line : lines) {
            total += line.getSubtotal();
        }
        return total;
    }

    /**
     * Renvoie le numéro de transaction unique de la commande.
     *
     * @return le numéro de transaction unique de la commande
     */
    public String getTransactionNumber() {
        return transactionNumber;
    }

    /**
     * Renvoie le nom de l'acheteur.
     *
     * @return le nom de l'acheteur
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Renvoie le prénom de l'acheteur.
     *
     * @return le prénom de l'acheteur
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Renvoie le numéro de téléphone de l'acheteur.
     *
     * @return le numéro de téléphone de l'acheteur
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Renvoie l'adresse mail de l'acheteur.
     *
     * @return l'adresse mail de l'acheteur
     */
    public String getEmail() {
        return email;
    }

    /**
     * Renvoie l'adresse de livraison.
     *
     * @return l'adresse de livraison
     */
    public String getDeliveryAddress() {
        return deliveryAddress;
    }
}