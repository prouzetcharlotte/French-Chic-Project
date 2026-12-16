package frenchchic.persistence;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import jakarta.persistence.EntityManager;

/**
 * Outil des tests qui utilisent la base : remet les données de départ avant chaque test,
 * sans toucher au vrai fichier frenchchic.db de l'application.
 * Placée dans le package persistence pour avoir accès à Database.
 */
public final class TestDatabase {

    /** Fichier de la base de l'application. */
    private static final Path DB_FILE = Paths.get("frenchchic.db");
    /** Copie du vrai fichier pendant les tests. */
    private static final Path BACKUP_FILE = Paths.get("frenchchic.db.sauvegarde-tests");

    /** Classe utilitaire : aucune instance. */
    private TestDatabase() {
    }

    /** Met de côté le vrai frenchchic.db pour partir d'une base neuve (dans le @BeforeClass). */
    public static void useTestDatabase() {
        try {
            if (Files.exists(BACKUP_FILE)) {
                Files.deleteIfExists(DB_FILE);
            } else if (Files.exists(DB_FILE)) {
                Files.move(DB_FILE, BACKUP_FILE);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de mettre de côté frenchchic.db", e);
        }
    }

    /** Supprime les commandes et remet les stocks à 12 / 5 / 0 (dans le @Before). */
    public static void reset() {
        Database.init();
        EntityManager em = Database.createEntityManager();
        try {
            em.getTransaction().begin();
            em.createQuery("DELETE FROM OrderLine").executeUpdate();
            em.createQuery("DELETE FROM CustomerOrder").executeUpdate();
            setStock(em, "Pull en lin", 12);
            setStock(em, "Robe en lin", 5);
            setStock(em, "Écharpe en laine", 0);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /** Supprime la base de test et remet le vrai frenchchic.db (dans le @AfterClass). */
    public static void restoreUserDatabase() {
        Database.close();
        try {
            Files.deleteIfExists(DB_FILE);
            if (Files.exists(BACKUP_FILE)) {
                Files.move(BACKUP_FILE, DB_FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Impossible de remettre frenchchic.db", e);
        }
    }

    /**
     * Fixe le stock d'un produit.
     * @param em    EntityManager ouvert
     * @param name  libellé du produit
     * @param stock nouveau stock
     */
    private static void setStock(EntityManager em, String name, int stock) {
        em.createQuery("UPDATE Product p SET p.stock = :stock WHERE p.name = :name")
                .setParameter("stock", stock)
                .setParameter("name", name)
                .executeUpdate();
    }
}
