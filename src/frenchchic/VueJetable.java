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

import data.Product;

public class VueJetable {

    private static JFrame frame;

    public static void afficherProduitDuJour(final Product produit) {
        if (produit == null) {
            return;
        }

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

        // Titre principal
        JLabel title = new JLabel("French Chic");
        title.setLocation(150, 30);
        title.setSize(1000, 100);
        title.setFont(new Font("", Font.PLAIN, 70));
        title.setForeground(Color.PINK);

        // Informations sur le produit issues de l'objet Product
        JLabel produitLabel = new JLabel("Produit du jour : " + produit.getName() + " au prix de " + produit.getPrice() + "€");
        produitLabel.setSize(500, 20);
        produitLabel.setLocation(150, 170);

        // Stock mis à jour dynamiquement depuis l'objet Product
        final JLabel stockLabel = new JLabel("Stock : " + produit.getStock() + " articles");
        stockLabel.setSize(500, 20);
        stockLabel.setLocation(150, 200);

        // Champ Quantité
        JLabel quantiteLabel = new JLabel("Quantité");
        quantiteLabel.setSize(120, 20);
        quantiteLabel.setLocation(150, 245);

        final JTextField quantiteField = new JTextField("1");
        quantiteField.setSize(50, 30);
        quantiteField.setLocation(220, 240);

        // Bouton Acheter
        JButton acheter = new JButton("Acheter");
        acheter.setSize(200, 30);
        acheter.setLocation(150, 290);

        // Zone de message d'information
        final JLabel message = new JLabel("");
        message.setSize(500, 30);
        message.setLocation(150, 340);

        // Action sur le bouton Acheter (Utilisation de la logique metier de Product)
        acheter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int quantite;
                try {
                    quantite = Integer.parseInt(quantiteField.getText());
                } catch (NumberFormatException ex) {
                    quantite = 0;
                }

                if (quantite < 1) {
                    message.setText("Veuillez entrer une quantité valide (au moins 1).");
                    return;
                }

                // Appel de la méthode métier decrementStock de la classe Product
                boolean succes = produit.decrementStock(quantite);

                if (succes) {
                    stockLabel.setText("Stock : " + produit.getStock() + " articles");
                    message.setText("Achat confirmé ! Il reste " + produit.getStock() + " articles.");
                } else {
                    message.setText("Quantité indisponible : il ne reste que " + produit.getStock() + " articles.");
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