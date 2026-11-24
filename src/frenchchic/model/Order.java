package frenchchic.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Commande passée par un acheteur invité, payée à la livraison (couche Model).
 * Correspond à la table customer_order ; ses lignes correspondent à la table order_line.
 */
public class Order {

    /** Numéro de transaction unique, clé primaire de la table customer_order. */
    private final String transactionNumber;
    /** Nom de l'acheteur. */
    private final String lastName;
    /** Prénom de l'acheteur. */
    private final String firstName;
    /** Numéro de téléphone de l'acheteur. */
    private final String phoneNumber;
    /** Adresse mail de l'acheteur. */
    private final String email;
    /** Adresse de livraison. */
    private final String deliveryAddress;
    /** Lignes de la commande : une par produit (composition Order ◆— OrderLine). */
    private final List<OrderLine> lines = new ArrayList<>();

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
            lines.add(new OrderLine(line.getProduct(), line.getQuantity(),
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