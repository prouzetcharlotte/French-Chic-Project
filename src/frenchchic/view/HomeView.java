package frenchchic.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import frenchchic.controller.PurchaseController;

/**
 * Écran d'accueil : une carte par produit (libellé, prix, stock disponible), avec sa quantité
 * et un bouton « Ajouter au panier ». Remplace ProductOfTheDayView du sprint 1.
 * La vue n'utilise que le contrôleur.
 */
public class HomeView {

    private final PurchaseController controller;
    private JFrame frame;
    private JButton cartButton;
    private JLabel message;
    /** Mises à jour de l'affichage du stock, une par produit. */
    private final List<Runnable> stockRefreshers = new ArrayList<>();

    public HomeView(PurchaseController controller) {
        this.controller = controller;
    }

    public void open() {
        frame = new JFrame("French Chic - Accueil");
        frame.setSize(650, 500);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        frame.setContentPane(root);

        // En-tête : titre et bouton « Mon panier »
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        JLabel title = new JLabel("French Chic");
        title.setFont(new Font("", Font.PLAIN, 40));
        title.setForeground(Color.PINK);
        cartButton = new JButton();
        cartButton.addActionListener(e -> {
            controller.showCart();
            goToCurrentScreen();
        });
        header.add(title, BorderLayout.WEST);
        header.add(cartButton, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Liste des produits, défilement vertical
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Color.WHITE);
        for (Object product : controller.getProducts()) {
            list.add(createProductCard(product));
            list.add(Box.createVerticalStrut(8));
        }
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        // Zone de message d'erreur générique
        message = new JLabel(" ");
        message.setForeground(Color.RED);
        message.setBorder(BorderFactory.createEmptyBorder(5, 20, 10, 20));
        root.add(message, BorderLayout.SOUTH);

        refreshCartButton();
        frame.setVisible(true);
    }

    private JPanel createProductCard(final Object product) {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        // Libellé, prix unitaire, stock
        JPanel infos = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        infos.setBackground(Color.WHITE);
        JPanel texts = new JPanel();
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.setBackground(Color.WHITE);
        JLabel name = new JLabel(controller.getProductLabel(product));
        name.setFont(name.getFont().deriveFont(Font.BOLD, 14f));
        JLabel price = new JLabel(Screens.price(controller.getProductPrice(product)));
        final JLabel stock = new JLabel();
        texts.add(name);
        texts.add(price);
        texts.add(stock);
        infos.add(texts);

        // Quantité et bouton « Ajouter au panier »
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        actions.setBackground(Color.WHITE);
        final JTextField quantity = new JTextField("1", 3);
        final JButton add = new JButton("Ajouter au panier");
        actions.add(new JLabel("Quantité"));
        actions.add(quantity);
        actions.add(add);

        card.add(infos, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);

        // Affichage du stock disponible et activation du bouton
        final Runnable refresh = () -> {
            int available = controller.getAvailableQuantity(product);
            if (available == 0) {
                stock.setText("Rupture de stock");
            } else {
                stock.setText("Stock : " + available + " articles");
            }
            add.setEnabled(available > 0);
        };
        stockRefreshers.add(refresh);
        refresh.run();

        add.addActionListener(e -> {
            String error = controller.addToCart(product, quantity.getText());
            if (error != null) {
                message.setText(error);
                return;
            }
            message.setText(" ");
            for (Runnable r : stockRefreshers) {
                r.run();
            }
            refreshCartButton();
        });
        return card;
    }

    private void refreshCartButton() {
        cartButton.setText("Mon panier (" + controller.getCartItemCount() + ")");
    }

    private void goToCurrentScreen() {
        frame.dispose();
        Screens.openCurrent(controller);
    }
}
