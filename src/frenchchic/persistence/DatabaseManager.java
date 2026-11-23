package frenchchic.persistence;

import frenchchic.model.Product;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Gère la connexion JDBC vers la base SQLite locale stockée sur disque
 * et l'initialisation du schéma relationnel (conservation durable des données métier).
 */
public class DatabaseManager {

    private static final String DEFAULT_DB_FILE = "frenchchic_10ans.db";
    private final String jdbcUrl;

    public DatabaseManager() {
        this(DEFAULT_DB_FILE);
    }

    public DatabaseManager(String dbFilePath) {
        File file = new File(dbFilePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        this.jdbcUrl = "jdbc:sqlite:" + file.getPath();
        initializeSchema();
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    private void initializeSchema() {
        String createProductTable = "CREATE TABLE IF NOT EXISTS product ("
                + "id TEXT PRIMARY KEY, "
                + "name TEXT NOT NULL, "
                + "price REAL NOT NULL, "
                + "stock INTEGER NOT NULL)";

        String createOrderTable = "CREATE TABLE IF NOT EXISTS customer_order ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "transaction_number TEXT NOT NULL UNIQUE, "
                + "last_name TEXT NOT NULL, "
                + "first_name TEXT NOT NULL, "
                + "phone_number TEXT NOT NULL, "
                + "email TEXT NOT NULL, "
                + "delivery_address TEXT NOT NULL, "
                + "total_amount REAL NOT NULL, "
                + "payment_mode TEXT NOT NULL, "
                + "order_date TEXT NOT NULL)";

        String createOrderLineTable = "CREATE TABLE IF NOT EXISTS order_line ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "order_id INTEGER NOT NULL, "
                + "product_id TEXT NOT NULL, "
                + "product_name TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL, "
                + "unit_price REAL NOT NULL, "
                + "subtotal REAL NOT NULL, "
                + "FOREIGN KEY (order_id) REFERENCES customer_order(id), "
                + "FOREIGN KEY (product_id) REFERENCES product(id))";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createProductTable);
            stmt.execute(createOrderTable);
            stmt.execute(createOrderLineTable);
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible d'initialiser la base de données SQLite : " + e.getMessage(), e);
        }
    }

    public void seedDefaultProductsIfEmpty(List<Product> initialProducts) {
        String countSql = "SELECT COUNT(*) FROM product";
        String insertSql = "INSERT INTO product (id, name, price, stock) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {

            if (rs.next() && rs.getInt(1) == 0 && initialProducts != null) {
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    for (Product p : initialProducts) {
                        ps.setString(1, p.getId().toString());
                        ps.setString(2, p.getName());
                        ps.setDouble(3, p.getPrice());
                        ps.setInt(4, p.getStock());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de l'initialisation du catalogue : " + e.getMessage(), e);
        }
    }
}
