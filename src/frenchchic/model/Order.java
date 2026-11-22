package frenchchic.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Commande passée par un acheteur invité (paiement à la livraison).
 * Correspond à la table customer_order.
 */
public class Order {

    private final String transactionNumber;
    private final String lastName;
    private final String firstName;
    private final String phoneNumber;
    private final String email;
    private final String deliveryAddress;
    private final List<OrderLine> lines = new ArrayList<>();

    /**
     * Crée une commande à partir du contenu du panier (le panier n'est pas modifié).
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
     * Confirme la commande en deux temps : vérifie d'abord le stock de chaque produit,
     * puis, seulement si tous sont suffisants, décrémente chaque stock.
     *
     * @return false si un stock est insuffisant (aucun stock n'est alors modifié)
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

    public List<OrderLine> getLines() {
        return new ArrayList<>(lines);
    }

    public double getTotal() {
        double total = 0.0;
        for (OrderLine line : lines) {
            total += line.getSubtotal();
        }
        return total;
    }

    public String getTransactionNumber() {
        return transactionNumber;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }
}
