package frenchchic.view;

import frenchchic.controller.PurchaseController;
import java.awt.Color;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import frenchchic.model.Product;

/**
 * Vue de la fenêtre « Produit du jour ».
 * <p>
 * Affiche le nom, le prix et le stock du produit du jour, ainsi qu'un champ
 * de saisie de quantité et un bouton « Acheter ». La vue ne contient aucune
 * logique métier : elle transmet le clic au {@link PurchaseController} et
 * se met à jour quand celui-ci le lui demande.
 */
public class ProductOfTheDayView {

    private final JFrame frame;
    private final JLabel stockLabel;
    private final JLabel messageLabel;
    private final JTextField quantityField;
    private final JButton buyButton;

    /**
     * Construit la fenêtre et ses composants, sans l'afficher.
     *
     * @param product le produit du jour à présenter
     */
    public ProductOfTheDayView(Product product) {
        frame = new JFrame();
        frame.setTitle("French Chic - Produit du jour"); // TODO : vérifier le titre d'origine
        frame.setSize(650, 500);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // TODO : vérifier l'option d'origine

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        frame.setContentPane(panel);
        frame.setLayout(null);

        // Titre principal
        JLabel titleLabel = new JLabel("French Chic");
        titleLabel.setLocation(150, 30);
        titleLabel.setSize(1000, 100);
        titleLabel.setFont(new Font("", Font.PLAIN, 40)); // TODO : vérifier la taille d'origine
        titleLabel.setForeground(Color.PINK);

        // Informations sur le produit
        JLabel productLabel = new JLabel("Produit : " + product.getName() + " - " + String.format("%.2f €", product.getPrice()));        
        productLabel.setSize(500, 20);                
        productLabel.setLocation(150, 170);

        // Stock, mis à jour après chaque achat
        stockLabel = new JLabel();
        stockLabel.setSize(500, 20);
        stockLabel.setLocation(150, 200);
        updateStock(product.getStock());

        // Champ quantité
        JLabel quantityLabel = new JLabel("Quantité :");
        quantityLabel.setSize(120, 20);
        quantityLabel.setLocation(150, 245);

        quantityField = new JTextField("1");
        quantityField.setSize(50, 30);
        quantityField.setLocation(220, 240);

        // Bouton Acheter
        buyButton = new JButton("Acheter");
        buyButton.setSize(200, 30);
        buyButton.setLocation(150, 290);

        // Zone de message d'information
        messageLabel = new JLabel();
        messageLabel.setSize(500, 30);
        messageLabel.setLocation(150, 340);

        frame.add(titleLabel);
        frame.add(productLabel);
        frame.add(stockLabel);
        frame.add(quantityLabel);
        frame.add(quantityField);
        frame.add(buyButton);
        frame.add(messageLabel);
    }

    /**
     * Branche le bouton « Acheter » sur le contrôleur.
     *
     * @param controller le contrôleur qui gère les achats
     */
    public void setController(PurchaseController controller) {
        buyButton.addActionListener(e -> controller.buy(quantityField.getText()));
    }

    /**
     * Met à jour le stock affiché.
     *
     * @param stock la quantité restante en stock
     */
    public void updateStock(int stock) {
        stockLabel.setText("Stock disponible : " + stock);
    }

    /**
     * Affiche un message d'information sous le bouton « Acheter ».
     *
     * @param text le message à afficher
     */
    public void showMessage(String text) {
        messageLabel.setText(text);
    }

    /**
     * Rend la fenêtre visible.
     */
    public void display() {
        frame.setVisible(true);
    }
}