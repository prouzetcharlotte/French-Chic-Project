package frenchchic.persistence;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import frenchchic.model.Product;

/**
 * Relit les produits de la table product, par JPA.
 *
 * Sprint 3 : updateStock() est supprimée ; les stocks sont enregistrés par
 * OrderRepository.saveOrder(), dans la même transaction que la commande.
 * La recherche de produits par catégorie et par mot-clé est faite en JPQL par search(),
 * et le produit le plus populaire est recherché via la relation bidirectionnelle
 * Product - OrderLine.
 */
public class ProductRepository {

    /** Caractère d'échappement des jokers « % » et « _ » dans la requête LIKE de search(). */
    private static final char LIKE_ESCAPE = '!';

    /**
     * Lettres accentuées (en minuscules) et leur équivalent sans accent. SQLite ne met en
     * minuscules que les lettres sans accent : search() remplace donc les lettres accentuées
     * du libellé avant de comparer (voir NAME_WITHOUT_ACCENTS).
     */
    private static final String[][] ACCENTS = {
        {"à", "a"}, {"â", "a"}, {"ä", "a"}, {"é", "e"}, {"è", "e"}, {"ê", "e"}, {"ë", "e"},
        {"î", "i"}, {"ï", "i"}, {"ô", "o"}, {"ö", "o"}, {"ù", "u"}, {"û", "u"}, {"ü", "u"},
        {"ÿ", "y"}, {"ç", "c"}, {"œ", "oe"}, {"æ", "ae"}
    };

    /** Expression JPQL : libellé du produit, en minuscules et sans accent. */
    private static final String NAME_WITHOUT_ACCENTS = buildNameWithoutAccents();

    /** Crée le repository et, au premier lancement, les produits de départ. */
    public ProductRepository() {
        Database.init();
    }

    /**
     * Relit tous les produits de la base, avec leur catégorie.
     *
     * @return les produits, avec leur stock actuel et leur catégorie
     */
    public List<Product> findAll() {
        return search(null, null);
    }

    /**
     * Recherche les produits d'une catégorie dont le libellé contient un mot-clé. Les deux
     * critères sont facultatifs et se cumulent (ET). La catégorie des produits est chargée
     * avec eux, pour pouvoir être lue après la fermeture de l'EntityManager.
     *
     * @param category nom exact de la catégorie ; null ou vide : toutes les catégories
     * @param keyword  mot-clé cherché dans le libellé, sans tenir compte des majuscules ni des
     *                 accents (« echarpe » trouve « Écharpe ») ; null ou vide : tous les libellés
     * @return les produits trouvés (liste vide s'il n'y en a aucun)
     */
    public List<Product> search(String category, String keyword) {
        boolean hasCategory = category != null && !category.isBlank();
        boolean hasKeyword = keyword != null && !keyword.isBlank();

        StringBuilder jpql = new StringBuilder("SELECT p FROM Product p LEFT JOIN FETCH p.category c");
        String separator = " WHERE ";
        if (hasCategory) {
            jpql.append(separator).append("c.name = :category");
            separator = " AND ";
        }
        if (hasKeyword) {
            jpql.append(separator).append(NAME_WITHOUT_ACCENTS).append(" LIKE :keyword ESCAPE '")
                    .append(LIKE_ESCAPE).append("'");
        }

        EntityManager em = Database.createEntityManager();
        try {
            TypedQuery<Product> query = em.createQuery(jpql.toString(), Product.class);
            if (hasCategory) {
                query.setParameter("category", category.trim());
            }
            if (hasKeyword) {
                query.setParameter("keyword",
                        "%" + escapeLike(withoutAccents(keyword)) + "%");
            }
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Recherche le produit le plus populaire (plus grande quantité totale commandée)
     * en s'appuyant sur la relation bidirectionnelle entre {@link Product} et
     * {@link frenchchic.model.OrderLine}.
     *
     * @return le produit le plus commandé, ou {@code null} si aucune commande n'existe
     */
    public Product findMostPopularProduct() {
        String jpql = "SELECT p FROM Product p JOIN p.orderLines ol "
                + "GROUP BY p.id, p.name, p.description, p.price, p.stock, p.category "
                + "ORDER BY SUM(ol.quantity) DESC, p.name ASC";

        EntityManager em = Database.createEntityManager();
        try {
            TypedQuery<Product> query = em.createQuery(jpql, Product.class);
            query.setMaxResults(1);
            List<Product> results = query.getResultList();
            return results.isEmpty() ? null : results.get(0);
        } finally {
            em.close();
        }
    }

    /**
     * Construit l'expression JPQL qui renvoie le libellé du produit en minuscules et sans
     * accent : les lettres accentuées (minuscules et majuscules) sont remplacées une à une,
     * puis le reste est mis en minuscules.
     *
     * @return l'expression JPQL, à placer dans une clause WHERE
     */
    private static String buildNameWithoutAccents() {
        String expression = "p.name";
        for (String[] accent : ACCENTS) {
            expression = "REPLACE(" + expression + ", '" + accent[0] + "', '" + accent[1] + "')";
            expression = "REPLACE(" + expression + ", '" + accent[0].toUpperCase(Locale.FRANCE)
                    + "', '" + accent[1] + "')";
        }
        return "LOWER(" + expression + ")";
    }

    /**
     * Met le texte en minuscules et retire ses accents, comme NAME_WITHOUT_ACCENTS le fait
     * pour le libellé, pour que les deux soient comparables.
     *
     * @param text mot-clé saisi par le client
     * @return le mot-clé en minuscules et sans accent
     */
    private static String withoutAccents(String text) {
        String decomposed = Normalizer.normalize(text.trim(), Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}", "")
                .toLowerCase(Locale.FRANCE)
                .replace("œ", "oe")
                .replace("æ", "ae");
    }

    /**
     * Protège les caractères spéciaux de LIKE (« % », « _ » et le caractère d'échappement
     * lui-même), pour que le mot-clé saisi soit cherché tel quel.
     *
     * @param text mot-clé saisi
     * @return le mot-clé, prêt à être placé dans un motif LIKE
     */
    private static String escapeLike(String text) {
        return text.replace(String.valueOf(LIKE_ESCAPE), "" + LIKE_ESCAPE + LIKE_ESCAPE)
                .replace("%", LIKE_ESCAPE + "%")
                .replace("_", LIKE_ESCAPE + "_");
    }
}