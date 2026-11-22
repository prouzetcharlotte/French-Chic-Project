package frenchchic.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import frenchchic.controller.PurchaseController;

/**
 * Écran panier : produits, quantités, prix unitaires, sous-totaux et montant final.
 * La vue n'utilise que le contrôleur.
 */
public class CartView {

    private final PurchaseController controller;
    private JFrame frame;
    private JLabel message;

    public CartView(PurchaseController controller) {
        this.controller = controller;
    }

    public void open() {
        frame = new JFrame("French Chic - Mon panier");
        frame.setSize(650, 500);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        frame.setContentPane(root);

        JLabel title = new JLabel("Mon panier");
        title.setFont(new Font("", Font.PLAIN, 30));
        title.setForeground(Color.PINK);
        root.add(title, BorderLayout.NORTH);

        // Tableau des lignes du panier
        DefaultTableModel model = new DefaultTableModel(
                new String[] {"Produit", "Quantité", "Prix unitaire", "Sous-total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        List<String[]> lines = controller.getCartLines();
        for (String[] line : lines) {
            model.addRow(line);
        }
        root.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        // Bas : total, message, boutons
        JPanel bottom = new JPanel();
        bottom.setLayout(new javax.swing.BoxLayout(bottom, javax.swing.BoxLayout.Y_AXIS));
        bottom.setBackground(Color.WHITE);

        JLabel total = new JLabel("Total : " + Screens.price(controller.getCartTotal()));
        total.setFont(total.getFont().deriveFont(Font.BOLD, 14f));
        message = new JLabel(" ");
        message.setForeground(Color.RED);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setBackground(Color.WHITE);
        JButton continueShopping = new JButton("Continuer mes achats");
        JButton validate = new JButton("Valider mon panier");
        buttons.add(continueShopping);
        buttons.add(validate);

        bottom.add(total);
        bottom.add(message);
        bottom.add(buttons);
        root.add(bottom, BorderLayout.SOUTH);

        continueShopping.addActionListener(e -> {
            controller.showHome();
            goToCurrentScreen();
        });
        validate.addActionListener(e -> {
            String error = controller.validateCart();
            if (error != null) {
                message.setText(error);
                return;
            }
            goToCurrentScreen();
        });

        frame.setVisible(true);
    }

    private void goToCurrentScreen() {
        frame.dispose();
        Screens.openCurrent(controller);
    }
}
