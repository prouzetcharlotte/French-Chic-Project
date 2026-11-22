package frenchchic.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import frenchchic.model.Order;
import frenchchic.model.OrderLine;

/**
 * Enregistre les commandes dans les tables customer_order et order_line.
 */
public class OrderRepository {

    public OrderRepository() {
        Database.init();
    }

    /**
     * @return un nouveau numéro de transaction, unique même après relance de l'application
     *         (il est calculé à partir des commandes déjà enregistrées), ex. « CMD-000001 »
     */
    public String nextTransactionNumber() {
        try (Connection c = Database.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM customer_order")) {
            int count = rs.next() ? rs.getInt(1) : 0;
            return String.format("CMD-%06d", count + 1);
        } catch (SQLException e) {
            throw new IllegalStateException("Génération du numéro de transaction impossible", e);
        }
    }

    /** Enregistre la commande, ses lignes et les coordonnées de l'acheteur, en une transaction. */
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
