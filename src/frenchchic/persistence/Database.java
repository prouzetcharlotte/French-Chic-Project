package frenchchic.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

/**
 * Accès à la base de données (SQLite embarquée, stockée dans le fichier frenchchic.db).
 * Seul le package persistence utilise JDBC.
 *
 * Pour passer à H2, il suffit de changer URL (ex. "jdbc:h2:./frenchchic") et d'ajouter le jar H2.
 */
final class Database {

    private static final String URL = "jdbc:sqlite:frenchchic.db";

    private Database() {
    }

    /** Ouvre une connexion vers la base. */
    static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    /**
     * Crée les trois tables si elles n'existent pas, et insère les produits de départ
     * uniquement si la table product est vide. Peut être appelée plusieurs fois.
     */
    static void init() {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS product ("
                    + "id TEXT PRIMARY KEY, "
                    + "name TEXT NOT NULL, "
                    + "description TEXT NOT NULL, "
                    + "price REAL NOT NULL, "
                    + "stock INTEGER NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS customer_order ("
                    + "transaction_number TEXT PRIMARY KEY, "
                    + "last_name TEXT NOT NULL, "
                    + "first_name TEXT NOT NULL, "
                    + "phone TEXT NOT NULL, "
                    + "email TEXT NOT NULL, "
                    + "delivery_address TEXT NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS order_line ("
                    + "transaction_number TEXT NOT NULL REFERENCES customer_order(transaction_number), "
                    + "product_id TEXT NOT NULL REFERENCES product(id), "
                    + "quantity INTEGER NOT NULL, "
                    + "unit_price REAL NOT NULL, "
                    + "PRIMARY KEY (transaction_number, product_id))");

            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM product")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    insertProduct(c, "Pull en lin", "Pull léger et confortable", 29.99, 12);
                    insertProduct(c, "Robe en lin", "", 45.00, 5);
                    insertProduct(c, "Écharpe en laine", "", 15.00, 0);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Initialisation de la base impossible", e);
        }
    }

    private static void insertProduct(Connection c, String name, String description,
            double price, int stock) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO product (id, name, description, price, stock) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, UUID.randomUUID().toString());
            ps.setString(2, name);
            ps.setString(3, description);
            ps.setDouble(4, price);
            ps.setInt(5, stock);
            ps.executeUpdate();
        }
    }
}
