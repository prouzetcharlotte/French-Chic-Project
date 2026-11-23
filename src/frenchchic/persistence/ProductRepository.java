package frenchchic.persistence;

import frenchchic.model.Product;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Accès aux données persistantes des produits dans la table {@code product}.
 */
public class ProductRepository {

    private final DatabaseManager dbManager;

    public ProductRepository(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Charge tous les produits enregistrés en base.
     *
     * @return liste des produits
     */
    public List<Product> findAll() {
        String sql = "SELECT id, name, price, stock FROM product ORDER BY rowid ASC";
        List<Product> products = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                UUID id = UUID.fromString(rs.getString("id"));
                String name = rs.getString("name");
                double price = rs.getDouble("price");
                int stock = rs.getInt("stock");
                products.add(new Product(id, name, price, stock));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de la lecture des produits : " + e.getMessage(), e);
        }
        return products;
    }

    /**
     * Met à jour le stock d'un produit en base de données.
     *
     * @param product produit dont le stock a été mis à jour
     */
    public void updateStock(Product product) {
        String sql = "UPDATE product SET stock = ? WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, product.getStock());
            ps.setString(2, product.getId().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lors de la mise à jour du stock : " + e.getMessage(), e);
        }
    }
}
