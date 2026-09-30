
import java.awt.Color;
import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import data.Product;

/**
 *
 * @author Yseult Canac--Pons
 */
public class Sprint12026 {
    static JFrame frame;
    /**
     * @param args the command line arguments
     */
    
    private static void afficherEcranAccueil() {
        frame = new JFrame();
        frame.setTitle("French Chic - Accueil");
        frame.setSize(650, 500);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel accueilPanel = new JPanel();
        accueilPanel.setBackground(new Color(253, 248, 245));
        frame.setContentPane(accueilPanel);
        frame.setLayout(null);
        //initialiserPanel();

        JLabel title = new JLabel("French Chic");
        title.setLocation(0, 40);
        title.setSize(650, 110);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        Font f = new Font("Georgia",Font.PLAIN, 80);
        title.setFont(f);
        title.setForeground(new Color(0, 0, 0));
        
        JPanel ligne = new JPanel();
        ligne.setLocation(125, 150);
        ligne.setSize(400, 2);
        ligne.setBackground(new Color(0, 0, 0)); 
        
        JLabel subtitle = new JLabel("P r ê t - à - P o r t e r");
        subtitle.setLocation(0, 160);
        subtitle.setSize(650, 30);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        Font f2 = new Font("Georgia", Font.PLAIN, 14);
        subtitle.setFont(f2);
        subtitle.setForeground(new Color(0, 0, 0)); 
        
        JLabel libelleProduitDuJour = new JLabel("Produit du jour");
        libelleProduitDuJour.setSize(120, 20);
        libelleProduitDuJour.setLocation(150, 200);
        
        frame.add(title);
        frame.add(ligne);
        frame.add(subtitle);
        //frame.add(libelleProduitDuJour);
        
        frame.setVisible(true);
    }
    
    public static void main(String[] args) {
        
        //afficherEcranAccueil();
    }
    
}


