package frenchchic;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class VueJetable {

    static JFrame frame;

    // Produit du jour
    static String nomProduit = "Pull en lin"; //titre
    static double prixProduit = 29.99;   //prix
    static int stock = 12;    //stock total

    public static void main(String[] args) {
        afficherProduitDuJour();
    }

    private static void afficherProduitDuJour() {
        frame = new JFrame();
        frame.setTitle("French Chic - Produit du jour");
        frame.setSize(650, 500);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        frame.setContentPane(panel);
        frame.setLayout(null);

        // Titre
        JLabel title = new JLabel("French Chic");
        title.setLocation(150, 30);
        title.setSize(1000, 100);
        title.setFont(new Font("", Font.PLAIN, 70));
        title.setForeground(Color.PINK);

        // Produit du jour
        JLabel produitLabel = new JLabel("Produit du jour : " + nomProduit + " au prix de " + prixProduit + "€");
        produitLabel.setSize(500, 20);
        produitLabel.setLocation(150, 170);

        // Stock
        final JLabel stockLabel = new JLabel("Stock : " + stock + " articles");
        stockLabel.setSize(500, 20);
        stockLabel.setLocation(150, 200);

        // Quantité
        JLabel quantiteLabel = new JLabel("Quantite");
        quantiteLabel.setSize(120, 20);
        quantiteLabel.setLocation(150, 245);

        final JTextField quantiteField = new JTextField("1");
        quantiteField.setSize(50, 30);
        quantiteField.setLocation(220, 240);

        // Bouton acheter
        JButton acheter = new JButton("Acheter");
        acheter.setSize(200, 30);
        acheter.setLocation(150, 290);

        // Message de confirmation ou d'erreur
        final JLabel message = new JLabel("");
        message.setSize(500, 30);
        message.setLocation(150, 340);

        acheter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int quantite;
                try {
                    quantite = Integer.parseInt(quantiteField.getText());
                } catch (NumberFormatException ex) {
                    quantite = 0;
                }

                if (quantite >= 1 && quantite <= stock) {
                    stock = stock - quantite;
                    stockLabel.setText("Stock : " + stock + " articles");
                    message.setText("Achat confirmé ! Il reste " + stock + " articles.");
                } else {
                    message.setText("Quantité indisponible : il ne reste que " + stock + " articles.");
                }
            }
        });

        frame.add(title);
        frame.add(produitLabel);
        frame.add(stockLabel);
        frame.add(quantiteLabel);
        frame.add(quantiteField);
        frame.add(acheter);
        frame.add(message);
        frame.setVisible(true);
    }
}