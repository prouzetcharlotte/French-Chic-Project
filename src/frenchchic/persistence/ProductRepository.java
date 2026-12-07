package frenchchic.persistence;

import java.util.List;

import jakarta.persistence.EntityManager;

import frenchchic.model.Product;

/**
 * Relit les produits de la table product, par JPA.
 *
 * Sprint 3 : updateStock() est supprimée ; les stocks sont enregistrés par
 * OrderRepository.saveOrder(), dans la même transaction que la commande.
 */
public class ProductRepository {

    /** Crée le repository et, au premier lancement, les produits de départ. */
    public ProductRepository() {
        Database.init();
    }

    /**
     * Relit tous les produits de la base.
     *
     * @return les produits, avec leur stock actuel
     */
    public List<Product> findAll() {
        EntityManager em = Database.createEntityManager();
        try {
            return em.createQuery("SELECT p FROM Product p", Product.class).getResultList();
        } finally {
            em.close();
        }
    }
}