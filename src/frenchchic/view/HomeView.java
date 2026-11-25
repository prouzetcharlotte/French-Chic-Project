package frenchchic.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import frenchchic.controller.PurchaseController;

/**
 * Écran d'accueil : une carte par produit (libellé, prix, quantité disponible), avec sa quantité
 * et un bouton « Ajouter au panier », et le bouton « Mon panier (n) » en haut à droite.
 * Remplace ProductOfTheDayView du sprint 1. La vue n'utilise que le contrôleur.
 */
public class HomeView {

    /** Contrôleur du cas d'utilisation, seul interlocuteur de la vue. */
    private final PurchaseController controller;
    /** Fenêtre de cet écran. */
    private JFrame frame;
    /** Bouton « Mon panier (n) ». */
    private JButton cartButton;
    /** Zone de message d'erreur. */
    private JLabel message;
    /** Mises à jour de l'affichage de la quantité disponible, une par produit. */
    private final List<Runnable> stockRefreshers = new ArrayList<>();

    /**
     * Crée l'écran, sans l'afficher (l'affichage se fait avec open()).
     *
     * @param controller contrôleur du cas d'utilisation, seul interlocuteur de la vue
     */
    public HomeView(PurchaseController controller) {
        this.controller = controller;
    }

    /** Construit et affiche la fenêtre d'accueil. */
    public void open() {
        frame = SwingTheme.createFrame("French Chic - Accueil", 960, 640);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(SwingTheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        frame.setContentPane(root);

        // En-tête : marque au centre, bouton « Mon panier » en haut à droite
        cartButton = SwingTheme.createSecondaryButton("Mon panier (0)");
        cartButton.addActionListener(e -> {
            controller.showCart();
            if (PurchaseController.CART.equals(controller.getCurrentScreen())) {
                frame.dispose();
                new CartView(controller).open();
            }
        });
        JPanel cartBar = new JPanel(new BorderLayout());
        cartBar.setOpaque(false);
        cartBar.add(cartButton, BorderLayout.NORTH);

        // Bloc vide à gauche, de la même largeur que le bouton, pour garder le titre centré
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Box.createRigidArea(new Dimension(cartButton.getPreferredSize().width, 1)),
                BorderLayout.WEST);
        top.add(SwingTheme.createBrandHeader(), BorderLayout.CENTER);
        top.add(cartBar, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        // Cartes des produits, trois par ligne
        JPanel grid = new JPanel(new GridLayout(0, 3, 20, 20));
        grid.setOpaque(false);
        for (Object product : controller.getProducts()) {
            grid.add(createProductCard(product));
        }
        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setOpaque(false);
        gridWrapper.add(grid, BorderLayout.NORTH);

        // Zone de message d'erreur, juste sous les cartes
        message = SwingTheme.createMessageLabel();
        message.setVerticalAlignment(SwingConstants.TOP);
        message.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        gridWrapper.add(message, BorderLayout.CENTER);
        root.add(gridWrapper, BorderLayout.CENTER);

        refreshCartButton();
        frame.setVisible(true);
    }

    /**
     * Renvoie la carte du produit : libellé, prix, quantité disponible, quantité et bouton.
     *
     * @param product produit, sous forme de référence opaque fournie par le contrôleur
     * @return la carte du produit : libellé, prix, quantité disponible, quantité et bouton
     */
    private JPanel createProductCard(final Object product) {
        JPanel card = SwingTheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(controller.getProductLabel(product));
        name.setFont(SwingTheme.font(Font.PLAIN, 24));
        name.setForeground(SwingTheme.INK);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel divider = SwingTheme.createLine(SwingTheme.ACCENT, 90, 1);
        divider.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel price = new JLabel(SwingTheme.price(controller.getProductPrice(product)));
        price.setFont(SwingTheme.font(Font.BOLD, 24));
        price.setForeground(SwingTheme.ACCENT_DARK);
        price.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JLabel stock = new JLabel(" ");
        stock.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Quantité (1 par défaut)
        final JTextField quantity = SwingTheme.createTextField("1");
        quantity.setHorizontalAlignment(JTextField.CENTER);
        quantity.setPreferredSize(new Dimension(60, 34));
        JLabel quantityLabel = new JLabel("Quantité :");
        quantityLabel.setFont(SwingTheme.font(Font.PLAIN, 16));
        quantityLabel.setForeground(SwingTheme.SUBTLE_TEXT);
        JPanel quantityRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        quantityRow.setOpaque(false);
        quantityRow.add(quantityLabel);
        quantityRow.add(quantity);
        quantityRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        quantityRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        final JButton add = SwingTheme.createPrimaryButton("Ajouter au panier");
        add.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(name);
        card.add(Box.createVerticalStrut(8));
        card.add(divider);
        card.add(Box.createVerticalStrut(12));
        card.add(price);
        card.add(Box.createVerticalStrut(6));
        card.add(stock);
        card.add(Box.createVerticalStrut(14));
        card.add(quantityRow);
        card.add(Box.createVerticalStrut(16));
        card.add(add);

        // Quantité disponible (stock moins panier) et activation du bouton
        final Runnable refresh = () -> {
            int available = controller.getAvailableQuantity(product);
            if (available == 0) {
                stock.setText("Rupture de stock");
                stock.setFont(SwingTheme.font(Font.ITALIC, 16));
                stock.setForeground(SwingTheme.ERROR);
            } else {
                stock.setText("Disponible : " + available + " articles");
                stock.setFont(SwingTheme.font(Font.PLAIN, 16));
                stock.setForeground(SwingTheme.SUBTLE_TEXT);
            }
            add.setEnabled(available > 0);
            quantity.setEnabled(available > 0);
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

    /** Met à jour le nombre d'articles affiché sur le bouton « Mon panier ». */
    private void refreshCartButton() {
        cartButton.setText("Mon panier (" + controller.getCartItemCount() + ")");
    }
}