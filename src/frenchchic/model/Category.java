package frenchchic.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Catégorie de produits (couche Model) : Pulls, Robes, Accessoires. Correspond à la
 * table category.
 *
 * Sprint 3 : nouvelle classe. Chaque produit (Product) appartient à une seule catégorie ;
 * l'écran d'accueil propose un bouton par catégorie pour filtrer le catalogue
 * (exigence « recherche par catégorie » et ajout au panier en 3 clics maximum).
 * Les catégories enregistrées peuvent être relues en base par CategoryRepository.
 */
@Entity
@Table(name = "category")
public class Category {

    /** Identifiant unique, clé primaire de la table category (généré par la base). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Nom de la catégorie, affiché sur le bouton de filtre (unique en base). */
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    /** Constructeur sans paramètre exigé par JPA pour recréer une catégorie lue en base. */
    protected Category() {
    }

    /**
     * Crée une catégorie, sans identifiant : celui-ci est attribué par la base lors de
     * son premier enregistrement.
     *
     * @param name nom de la catégorie (par exemple « Robes »)
     */
    public Category(String name) {
        this.name = name;
    }

    /**
     * Renvoie l'identifiant de la catégorie.
     *
     * @return identifiant en base, ou null si la catégorie n'a pas encore été enregistrée
     */
    public Long getId() {
        return id;
    }

    /**
     * Renvoie le nom de la catégorie.
     *
     * @return nom de la catégorie
     */
    public String getName() {
        return name;
    }

    /**
     * Modifie le nom de la catégorie.
     *
     * @param name nouveau nom de la catégorie
     */
    public void setName(String name) {
        this.name = name;
    }
}
