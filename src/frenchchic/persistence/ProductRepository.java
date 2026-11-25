package frenchchic.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import frenchchic.model.Product;

/**
 * Enregistre et relit les produits dans la table product.
 */
public class ProductRepository {

    /** Crée le repository et, au premier lancement, la base et ses produits de départ. */
    public ProductRepository() {
        Database.init();
    }

    /**
     * Relit tous les produits de la base, dans leur ordre d'insertion.
     *
     * @return les produits, avec leur stock actuel
     */
    public List<Product> findAll() {
        List<Product> products = new ArrayList<>();
        try (Connection c = Database.getConnection();
                Statement st = c.createStatement();
                ResultSet rs = st.executeQuery(
                        "SELECT id, name, description, price, stock FROM product ORDER BY rowid")) {
            while (rs.next()) {
                products.add(new Product(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getInt("stock"),
                        rs.getDouble("price")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture des produits impossible", e);
        }
        return products;
    }

    /**
     * Enregistre en base le stock actuel du produit (appelé par le contrôleur après
     * Order.confirm(), pour que le modèle ne dépende pas de la persistance).
     *
     * @param product produit dont le stock a changé
     */
    public void updateStock(Product product) {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement("UPDATE product SET stock = ? WHERE id = ?")) {
            ps.setInt(1, product.getStock());
            ps.setString(2, product.getId().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Mise à jour du stock impossible", e);
        }
    }
}