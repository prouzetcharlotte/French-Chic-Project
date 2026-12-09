package frenchchic.persistence;

import frenchchic.model.Category;
import jakarta.persistence.EntityManager;
import java.util.List;

public class CategoryRepository {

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
