package frenchchic.persistence;

import frenchchic.model.Category;
import jakarta.persistence.EntityManager;
import java.util.List;

/**
 * Accès aux catégories de produits enregistrées en base (couche Persistence).
 *
 * Sprint 3 : nouvelle classe. Elle relit les catégories (table category) via JPA, triées
 * par nom. Comme les autres dépôts, elle est destinée à être appelée par le contrôleur
 * (PurchaseController) et utilise les classes du métier (Category).
 */
public class CategoryRepository {

    /** Gestionnaire d'entités JPA utilisé pour interroger la base. */
    private final EntityManager entityManager;

    /**
     * Crée un dépôt de catégories avec l'EntityManager fourni.
     *
     * @param entityManager gestionnaire d'entités JPA
     */
    public CategoryRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    /**
     * Renvoie toutes les catégories enregistrées en base.
     *
     * @return liste des catégories
     */
    public List<Category> findAll() {
        return entityManager
                .createQuery("SELECT c FROM Category c ORDER BY c.name ASC", Category.class)
                .getResultList();
    }
}
