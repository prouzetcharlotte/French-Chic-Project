package frenchchic.persistence;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import frenchchic.model.Order;
import frenchchic.model.OrderLine;

/**
 * Enregistre les commandes (tables customer_order et order_line) par JPA.
 */
public class OrderRepository {

    /** Crée le repository et, au premier lancement, la base et ses produits de départ. */
    public OrderRepository() {
        Database.init();
    }

    /**
     * Calcule un nouveau numéro de transaction à partir des commandes déjà enregistrées
     * en base : il reste donc unique même après une relance de l'application.
     *
     * @return le nouveau numéro, au format TR-AAAAMMJJ-NNNN (date du jour, puis numéro
     *         d'ordre dans la journée), ex. « TR-20261124-0001 »
     */
    public String nextTransactionNumber() {
        String prefix = "TR-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        EntityManager em = Database.createEntityManager();
        try {
            String max = em.createQuery(
                    "SELECT MAX(o.transactionNumber) FROM CustomerOrder o "
                    + "WHERE o.transactionNumber LIKE :prefix", String.class)
                    .setParameter("prefix", prefix + "%")
                    .getSingleResult();
            int last = (max == null) ? 0 : Integer.parseInt(max.substring(prefix.length()));
            return prefix + String.format("%04d", last + 1);
        } finally {
            em.close();
        }
    }

    /**
     * Enregistre, en une seule transaction JPA, le nouveau stock de chaque produit commandé,
     * la commande avec les coordonnées de l'acheteur, et ses lignes (enregistrées avec elle
     * grâce à la cascade) : soit tout est enregistré, soit rien.
     *
     * @param order commande confirmée (stocks déjà décrémentés par Order.confirm())
     */
    public void saveOrder(Order order) {
        EntityManager em = Database.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            for (OrderLine line : order.getLines()) {
                em.merge(line.getProduct());
            }
            em.merge(order);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new IllegalStateException("Enregistrement de la commande impossible", e);
        } finally {
            em.close();
        }
    }
}