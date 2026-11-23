package frenchchic.view;

import frenchchic.controller.PurchaseController;
import frenchchic.model.Product;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Écran d'accueil : affiche la liste des produits (libellé, prix, stock),
 * permet d'ajouter au panier et donne accès au bouton « Mon panier ».
 */
public class HomeView {

    private final PurchaseController controller;
    private final JFrame frame;
    private final JButton cartButton;
    private final JPanel productsGrid;
    private final JLabel messageLabel;

    /**
     * Construit la fenêtre d'accueil associée au contrôleur.
     *
     * @param controller contrôleur gérant les actions utilisateur
     */
    public HomeView(PurchaseController controller) {
        this.controller = controller;
        this.frame = new JFrame("French Chic - Accueil");
        this.frame.setSize(820, 620);
        this.frame.setLocationRelativeTo(null);
        this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(SwingTheme.BACKGROUND);
        root.setBorder(new EmptyBorder(15, 25, 15, 25));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(SwingTheme.BACKGROUND);

        JPanel cartBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        cartBar.setBackground(SwingTheme.BACKGROUND);
        this.cartButton = SwingTheme.createSecondaryButton("Mon panier (0)");
        this.cartButton.setBorder(BorderFactory.createLineBorder(SwingTheme.ACCENT, 1));
        this.cartButton.setPreferredSize(new Dimension(150, 34));
        this.cartButton.addActionListener(e -> controller.showCart());
        cartBar.add(this.cartButton);

        JPanel brandHeader = SwingTheme.createBrandHeader(770);
        brandHeader.setPreferredSize(new Dimension(770, 105));

        topPanel.add(cartBar, BorderLayout.NORTH);
        topPanel.add(brandHeader, BorderLayout.CENTER);

        this.productsGrid = new JPanel(new GridLayout(0, 3, 18, 18));
        this.productsGrid.setBackground(SwingTheme.BACKGROUND);
        this.productsGrid.setBorder(new EmptyBorder(10, 5, 10, 5));

        JScrollPane scrollPane = new JScrollPane(this.productsGrid);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(SwingTheme.BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(SwingTheme.BACKGROUND);
        bottomPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createDashedBorder(SwingTheme.CARD_BORDER, 1, 4, 4, true),
                new EmptyBorder(8, 12, 8, 12)
        ));

        this.messageLabel = new JLabel("", SwingConstants.CENTER);
        this.messageLabel.setFont(new Font(SwingTheme.FONT_FAMILY, Font.PLAIN, 13));
        bottomPanel.add(this.messageLabel, BorderLayout.CENTER);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        root.add(bottomPanel, BorderLayout.SOUTH);

        this.frame.setContentPane(root);
    }

    /**
     * Met à jour la liste des produits affichés sur l'écran d'accueil.
     *
     * @param products produits du catalogue
     */
    public void setProducts(List<Product> products) {
        productsGrid.removeAll();
        if (products != null) {
            for (Product product : products) {
                productsGrid.add(createProductCard(product));
            }
        }
        productsGrid.revalidate();
        productsGrid.repaint();
    }

    private JPanel createProductCard(Product product) {
        JPanel card = new JPanel();
        card.setLayout(null);
        card.setPreferredSize(new Dimension(220, 235));
        card.setBackground(SwingTheme.CARD_BACKGROUND);
        card.setBorder(BorderFactory.createLineBorder(SwingTheme.ACCENT, 1));

        JLabel nameLabel = new JLabel(product.getName(), SwingConstants.CENTER);
        nameLabel.setBounds(10, 18, 200, 32);
        nameLabel.setFont(new Font(SwingTheme.FONT_FAMILY, Font.PLAIN, 22));
        nameLabel.setForeground(SwingTheme.INK);

        JPanel divider = new JPanel();
        divider.setBounds(65, 56, 90, 1);
        divider.setBackground(SwingTheme.ACCENT);

        JLabel priceLabel = new JLabel(SwingTheme.formatEuro(product.getPrice()), SwingConstants.CENTER);
        priceLabel.setBounds(10, 66, 200, 26);
        priceLabel.setFont(new Font(SwingTheme.FONT_FAMILY, Font.BOLD, 18));
        priceLabel.setForeground(SwingTheme.ACCENT_DARK);

        boolean outOfStock = product.getStock() <= 0;
        JLabel stockLabel = new JLabel(
                outOfStock ? "Rupture de stock" : "Stock : " + product.getStock() + " articles",
                SwingConstants.CENTER
        );
        stockLabel.setBounds(10, 96, 200, 20);
        stockLabel.setFont(new Font(SwingTheme.FONT_FAMILY, outOfStock ? Font.ITALIC : Font.PLAIN, 12));
        stockLabel.setForeground(outOfStock ? SwingTheme.ERROR : SwingTheme.STOCK_OK);

        JLabel qtyLabel = new JLabel("Quantité :", SwingConstants.RIGHT);
        qtyLabel.setBounds(35, 128, 70, 26);
        qtyLabel.setFont(new Font(SwingTheme.FONT_FAMILY, Font.PLAIN, 12));
        qtyLabel.setForeground(SwingTheme.SUBTLE_TEXT);

        JTextField qtyField = new JTextField("1");
        qtyField.setBounds(112, 128, 55, 26);
        qtyField.setHorizontalAlignment(JTextField.CENTER);
        qtyField.setFont(new Font(SwingTheme.FONT_FAMILY, Font.PLAIN, 13));
        qtyField.setEnabled(!outOfStock);

        JButton addButton = SwingTheme.createPrimaryButton("Ajouter au panier");
        addButton.setBounds(25, 170, 170, 36);
        if (outOfStock) {
            addButton.setEnabled(false);
            addButton.setBackground(new Color(200, 200, 200));
            addButton.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        } else {
            addButton.addActionListener(e -> controller.addToCart(product, qtyField.getText()));
        }

        card.add(nameLabel);
        card.add(divider);
        card.add(priceLabel);
        card.add(stockLabel);
        card.add(qtyLabel);
        card.add(qtyField);
        card.add(addButton);
        return card;
    }

    /**
     * Met à jour le compteur affiché sur le bouton « Mon panier ».
     *
     * @param totalItems nombre d'articles dans le panier
     */
    public void updateCartCounter(int totalItems) {
        cartButton.setText("Mon panier (" + totalItems + ")");
    }

    public void showError(String text) {
        messageLabel.setForeground(SwingTheme.ERROR);
        messageLabel.setText(text);
    }

    public void showSuccess(String text) {
        messageLabel.setForeground(SwingTheme.SUCCESS);
        messageLabel.setText(text);
    }

    public void clearMessage() {
        messageLabel.setText("");
    }

    public void display() {
        frame.setVisible(true);
    }

    public void hideWindow() {
        frame.setVisible(false);
    }
}
