package frenchchic.view;

import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import frenchchic.controller.PurchaseController;
import frenchchic.model.Product;

/**
 * Vue de la fenêtre d'accueil, qui présente le produit du jour.
 * <p>
 * Affiche le produit dans une carte (nom, description, prix, stock),
 * avec un champ quantité et un bouton « Acheter ». La vue ne contient
 * aucune logique métier : elle transmet le clic au {@link PurchaseController}
 * et se met à jour quand celui-ci le lui demande.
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
        frame.setTitle("French Chic - Accueil");
        frame.setSize(650, 540);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(253, 248, 245));
        panel.setLayout(null);
        frame.setContentPane(panel);

        // ----- En-tête -----

        JLabel titleLabel = new JLabel("French Chic", SwingConstants.CENTER);
        titleLabel.setBounds(0, 25, 650, 70);
        titleLabel.setFont(new Font("Georgia", Font.PLAIN, 60));
        titleLabel.setForeground(Color.BLACK);

        JPanel line = new JPanel();
        line.setBounds(175, 100, 300, 2);
        line.setBackground(Color.BLACK);

        JLabel subtitleLabel = new JLabel("P r ê t - à - P o r t e r", SwingConstants.CENTER);
        subtitleLabel.setBounds(0, 110, 650, 25);
        subtitleLabel.setFont(new Font("Georgia", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(70, 70, 70));

        panel.add(titleLabel);
        panel.add(line);
        panel.add(subtitleLabel);

        // ----- Carte produit -----

        JPanel card = new JPanel();
        card.setBounds(95, 150, 460, 330);
        card.setBackground(Color.WHITE);
        card.setLayout(null);
        card.setBorder(BorderFactory.createLineBorder(new Color(225, 220, 215), 1));

        JLabel badgeLabel = new JLabel("PRODUIT DU JOUR", SwingConstants.CENTER);
        badgeLabel.setBounds(0, 15, 460, 18);
        badgeLabel.setFont(new Font("Georgia", Font.BOLD, 11));
        badgeLabel.setForeground(new Color(170, 125, 80));

        JLabel nameLabel = new JLabel(product.getName(), SwingConstants.CENTER);
        nameLabel.setBounds(20, 35, 420, 30);
        nameLabel.setFont(new Font("Georgia", Font.BOLD, 20));

        JLabel descriptionLabel = new JLabel(
            "<html><p style='text-align: center; width: 320px;'>"
            + product.getDescription()
            + "</p></html>",
            SwingConstants.CENTER
        );
        descriptionLabel.setBounds(20, 70, 420, 35);
        descriptionLabel.setFont(new Font("Georgia", Font.ITALIC, 12));
        descriptionLabel.setForeground(new Color(100, 100, 100));

        JLabel priceLabel = new JLabel(String.format("%.2f €", product.getPrice()), SwingConstants.CENTER);
        priceLabel.setBounds(20, 110, 420, 25);
        priceLabel.setFont(new Font("Georgia", Font.BOLD, 20));

        stockLabel = new JLabel("", SwingConstants.CENTER);
        stockLabel.setBounds(20, 140, 420, 20);
        stockLabel.setFont(new Font("Georgia", Font.PLAIN, 12));

        JLabel quantityLabel = new JLabel("Quantité :");
        quantityLabel.setBounds(160, 180, 70, 25);

        quantityField = new JTextField("1");
        quantityField.setBounds(240, 178, 50, 28);
        quantityField.setHorizontalAlignment(JTextField.CENTER);

        buyButton = new JButton("Acheter");
        buyButton.setBounds(140, 220, 180, 32);
        buyButton.setFont(new Font("Georgia", Font.BOLD, 13));
        buyButton.setBackground(new Color(30, 30, 30));
        buyButton.setForeground(Color.WHITE);

        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setBounds(20, 265, 420, 45);
        messageLabel.setFont(new Font("Georgia", Font.PLAIN, 12));

        card.add(badgeLabel);
        card.add(nameLabel);
        card.add(descriptionLabel);
        card.add(priceLabel);
        card.add(stockLabel);
        card.add(quantityLabel);
        card.add(quantityField);
        card.add(buyButton);
        card.add(messageLabel);

        panel.add(card);

        updateStock(product.getStock());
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
        stockLabel.setText("Stock : " + stock + " articles");
    }

    /**
     * Affiche la rupture de stock et désactive le bouton « Acheter ».
     */
    public void showOutOfStock() {
        buyButton.setEnabled(false);
        stockLabel.setText("Rupture de stock");
        stockLabel.setForeground(Color.RED);
    }

    /**
     * Affiche un message d'erreur, en rouge.
     *
     * @param text le message à afficher
     */
    public void showError(String text) {
        messageLabel.setForeground(Color.RED);
        messageLabel.setText(text);
    }

    /**
     * Affiche un message de confirmation, en vert.
     *
     * @param text le message à afficher
     */
    public void showSuccess(String text) {
        messageLabel.setForeground(new Color(40, 130, 50));
        messageLabel.setText(text);
    }

    /**
     * Rend la fenêtre visible.
     */
    public void display() {
        frame.setVisible(true);
    }
}