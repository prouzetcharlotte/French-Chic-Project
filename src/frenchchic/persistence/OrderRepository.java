package frenchchic.persistence;

import frenchchic.model.Order;
import frenchchic.model.OrderLine;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Accès aux données persistantes des commandes et des paiements (tables
 * {@code customer_order} et {@code order_line}), incluant la génération d'un
 * numéro de transaction unique.
 */
public class OrderRepository {

    private final DatabaseManager dbManager;

    public OrderRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public String nextTransactionNumber() {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String shortUuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "TR-" + datePart + "-" + shortUuid;
    }

    public void saveOrder(Order order) {
        String insertOrderSql = "INSERT INTO customer_order ("
                + "transaction_number, last_name, first_name, phone_number, "
                + "email, delivery_address, total_amount, payment_mode, order_date"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String insertLineSql = "INSERT INTO order_line ("
                + "order_id, product_id, product_name, quantity, unit_price, subtotal"
                + ") VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long orderId;
                try (PreparedStatement psOrder = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                    psOrder.setString(1, order.getTransactionNumber());
                    psOrder.setString(2, order.getLastName());
                    psOrder.setString(3, order.getFirstName());
                    psOrder.setString(4, order.getPhoneNumber());
                    psOrder.setString(5, order.getEmail());
                    psOrder.setString(6, order.getDeliveryAddress());
                    psOrder.setDouble(7, order.getTotal());
                    psOrder.setString(8, "A_LA_LIVRAISON");
                    psOrder.setString(9, order.getOrderDate().toString());
                    psOrder.executeUpdate();

                    try (ResultSet keys = psOrder.getGeneratedKeys()) {
                        if (keys.next()) {
                            orderId = keys.getLong(1);
                        } else {
                            throw new SQLException("Aucun identifiant généré pour la commande.");
                        }
                    }
                }

                try (PreparedStatement psLine = conn.prepareStatement(insertLineSql)) {
                    for (OrderLine line : order.getLines()) {
                        psLine.setLong(1, orderId);
                        psLine.setString(2, line.getProduct().getId().toString());
                        psLine.setString(3, line.getProduct().getName());
                        psLine.setInt(4, line.getQuantity());
                        psLine.setDouble(5, line.getUnitPrice());
                        psLine.setDouble(6, line.getSubtotal());
                        psLine.addBatch();
                    }
                    psLine.executeBatch();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de l'enregistrement de la commande : " + e.getMessage(), e);
        }
    }
}
