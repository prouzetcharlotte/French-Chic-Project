package frenchchic.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import frenchchic.controller.PurchaseController;

/**
 * Écran de confirmation : numéro de transaction, récapitulatif de la commande, total à payer
 * à la livraison, adresse de livraison et stock restant de chaque produit.
 * La vue n'utilise que le contrôleur.
 */
public class ConfirmationView {

    private final PurchaseController controller;

    public ConfirmationView(PurchaseController controller) {
        this.controller = controller;
    }

    public void open() {
        JFrame frame = new JFrame("French Chic - Confirmation");
        frame.setSize(650, 500);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Commande confirmée");
        title.setFont(new Font("", Font.PLAIN, 30));
        title.setForeground(Color.PINK);
        content.add(title);
        content.add(new JLabel(" "));

        content.add(new JLabel("Numéro de transaction : " + controller.getTransactionNumber()));
        content.add(new JLabel(" "));

        content.add(boldLabel("Récapitulatif de la commande"));
        for (String[] line : controller.getOrderLines()) {
            // {libellé, quantité, prix unitaire, sous-total}
            content.add(new JLabel(line[0] + " : " + line[1] + " x " + line[2]
                    + " = " + line[3]));
        }
        content.add(new JLabel(" "));
        content.add(boldLabel("Total : " + Screens.price(controller.getOrderTotal())
                + " (paiement à la livraison)"));
        content.add(new JLabel(" "));

        content.add(new JLabel("Adresse de livraison : " + controller.getDeliveryAddress()));
        content.add(new JLabel(" "));

        // Le panier est vide : la quantité disponible de chaque produit est son stock restant
        content.add(boldLabel("Stock restant"));
        for (Object product : controller.getProducts()) {
            content.add(new JLabel(controller.getProductLabel(product) + " : "
                    + controller.getAvailableQuantity(product)));
        }

        JPanel root = new JPanel(new BorderLayout());
        root.add(new JScrollPane(content), BorderLayout.CENTER);
        frame.setContentPane(root);
        frame.setVisible(true);
    }

    private JLabel boldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        return label;
    }
}
