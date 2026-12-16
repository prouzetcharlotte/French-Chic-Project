package frenchchic.persistence;

import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import frenchchic.model.Category;
import frenchchic.model.Product;

/**
 * Accès à la base de données (SQLite embarquée, fichier frenchchic.db) par JPA.
 * Seul le package persistence utilise JPA.
 *
 * Sprint 3 : les requêtes JDBC écrites à la main sont remplacées par JPA (Hibernate).
 * Les tables sont créées par Hibernate à partir des entités (voir META-INF/persistence.xml).
 */
final class Database {

    /** Nom de l'unité de persistance déclarée dans META-INF/persistence.xml. */
    private static final String PERSISTENCE_UNIT = "frenchchicPU";

    /** Fabrique d'EntityManager, créée une seule fois (coûteuse à créer). */
    private static EntityManagerFactory factory;

    /** Classe utilitaire : aucune instance n'est créée. */
    private Database() {
    }

    /**
     * Ouvre un EntityManager sur la base. La fabrique est créée au premier appel et
     * fermée automatiquement à l'arrêt de l'application.
     *
     * @return un EntityManager ouvert, à fermer par l'appelant
     */
    static synchronized EntityManager createEntityManager() {
        if (factory == null) {
            factory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
            Runtime.getRuntime().addShutdownHook(new Thread(Database::close));
        }
        return factory.createEntityManager();
    }

    /** Ferme la fabrique d'EntityManager (appelé à l'arrêt de l'application). */
    static synchronized void close() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }

    /**
     * Insère les catégories et les produits de départ uniquement si la table product est vide.
     * Peut être appelée plusieurs fois.
     */
    static void init() {
        EntityManager em = createEntityManager();
        try {
            long count = em.createQuery("SELECT COUNT(p) FROM Product p", Long.class)
                    .getSingleResult();
            if (count == 0) {
                em.getTransaction().begin();

                Category pulls = new Category("Pulls");
                Category robes = new Category("Robes");
                Category accessoires = new Category("Accessoires");
                em.persist(pulls);
                em.persist(robes);
                em.persist(accessoires);

                Product pull = new Product(UUID.randomUUID(), "Pull en lin",
                        "Pull léger et confortable", 12, 29.99);
                pull.setCategory(pulls);

                Product robe = new Product(UUID.randomUUID(), "Robe en lin", "", 5, 45.00);
                robe.setCategory(robes);

                Product echarpe = new Product(UUID.randomUUID(), "Écharpe en laine", "", 0, 15.00);
                echarpe.setCategory(accessoires);

                em.persist(pull);
                em.persist(robe);
                em.persist(echarpe);

                em.getTransaction().commit();
            }
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new IllegalStateException("Initialisation de la base impossible", e);
        } finally {
            em.close();
        }
    }
}
