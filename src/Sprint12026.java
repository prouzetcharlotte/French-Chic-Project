
import data.Product;
import frenchchic.VueJetable;

/**
 *
 * @author Charlotte Prouzet
 */

public class Sprint12026 {
    public static void main(String[] args){
        //On instancie le produit du jour (Données métier)
        Product produitDuJour = new Product("Pull en lin", "Pull léger et confortable", 12, 29.99);
        produitDuJour.setOfTheDay(true);

        //Lancement de la vue affichant le produit du jour
        VueJetable.afficherProduitDuJour(produitDuJour);
    }
}