package frenchchic.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente une commande passée en tant qu'invité avec paiement à la livraison.
 */
public class Order {

    private final String transactionNumber;
    private final String lastName;
    private final String firstName;
    private final String phoneNumber;
    private final String email;
    private final String deliveryAddress;
    private final LocalDateTime orderDate;
    private final List<OrderLine> lines = new ArrayList<>();
    private boolean confirmed;

    /**
     * Construit une commande à partir des informations acheteur et des lignes du panier.
     *
     * @param transactionNumber identifiant unique de transaction
     * @param lastName nom de l'acheteur
     * @param firstName prénom de l'acheteur
     * @param phoneNumber numéro de téléphone
     * @param email adresse mail
     * @param deliveryAddress adresse de livraison
     * @param cartLines lignes issues du panier
     */
    public Order(
            String transactionNumber,
            String lastName,
            String firstName,
            String phoneNumber,
            String email,
            String deliveryAddress,
            List<CartLine> cartLines) {
        this.transactionNumber = transactionNumber;
        this.lastName = lastName;
        this.firstName = firstName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.deliveryAddress = deliveryAddress;
        this.orderDate = LocalDateTime.now();

        if (cartLines != null) {
            for (CartLine cartLine : cartLines) {
                lines.add(new OrderLine(
                        cartLine.getProduct(),
                        cartLine.getQuantity(),
                        cartLine.getProduct().getPrice()
                ));
            }
        }
    }

    /**
     * Vérifie la disponibilité des stocks pour chaque ligne et décrémente les stocks
     * si toutes les lignes peuvent être honorées.
     *
     * @return {@code true} si tous les stocks ont pu être décrémentés, {@code false} sinon
     */
    public boolean confirm() {
        if (lines.isEmpty()) {
            return false;
        }
        for (OrderLine line : lines) {
            if (line.getQuantity() > line.getProduct().getStock()) {
                return false;
            }
        }
        for (OrderLine line : lines) {
            boolean ok = line.getProduct().decrementStock(line.getQuantity());
            if (!ok) {
                return false;
            }
        }
        this.confirmed = true;
        return true;
    }

    /**
     * Calcule le montant total de la commande.
     *
     * @return montant total
     */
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

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public List<OrderLine> getLines() {
        return Collections.unmodifiableList(lines);
    }
}
