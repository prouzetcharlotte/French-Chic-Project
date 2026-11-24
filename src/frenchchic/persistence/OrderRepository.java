package frenchchic.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import frenchchic.model.Order;
import frenchchic.model.OrderLine;

/**
 * Enregistre les commandes dans les tables customer_order et order_line.
 */
public class OrderRepository {

    /** Crée le repository et, au premier lancement, la base et ses produits de départ. */
    public OrderRepository() {
        Database.init();
    }

    /**
     * Calcule un nouveau numéro de transaction à partir des commandes déjà enregistrées
     * en base : il reste donc unique même après une relance de l'application.
     *
     * @return le nouveau numéro, au format TR-AAAAMMJJ-NNNN (date du jour, puis numéro
     *         d'ordre dans la journée), ex. « TR-20261124-0001 »
     */
    public String nextTransactionNumber() {
        String prefix = "TR-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT MAX(transaction_number) FROM customer_order "
                        + "WHERE transaction_number LIKE ?")) {
            ps.setString(1, prefix + "%");
            int last = 0;
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString(1) != null) {
                    last = Integer.parseInt(rs.getString(1).substring(prefix.length()));
                }
            }
            return prefix + String.format("%04d", last + 1);
        } catch (SQLException e) {
            throw new IllegalStateException("Génération du numéro de transaction impossible", e);
        }
    }

    /**
     * Enregistre la commande, les coordonnées de l'acheteur (table customer_order) et les
     * lignes de la commande (table order_line), en une seule transaction : soit tout est
     * enregistré, soit rien.
     *
     * @param order commande confirmée à enregistrer
     */
    public void saveOrder(Order order) {
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO customer_order (transaction_number, last_name, first_name, "
                        + "phone, email, delivery_address) VALUES (?, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, order.getTransactionNumber());
                    ps.setString(2, order.getLastName());
                    ps.setString(3, order.getFirstName());
                    ps.setString(4, order.getPhoneNumber());
                    ps.setString(5, order.getEmail());
                    ps.setString(6, order.getDeliveryAddress());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO order_line (transaction_number, product_id, quantity, unit_price) "
                        + "VALUES (?, ?, ?, ?)")) {
                    for (OrderLine line : order.getLines()) {
                        ps.setString(1, order.getTransactionNumber());
                        ps.setString(2, line.getProduct().getId().toString());
                        ps.setInt(3, line.getQuantity());
                        ps.setDouble(4, line.getUnitPrice());
                        ps.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Enregistrement de la commande impossible", e);
        }
    }
}