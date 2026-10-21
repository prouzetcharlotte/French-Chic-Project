package frenchchic.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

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
    
    // ----- Constantes de couleur -----
    
    private static final Color BACKGROUND = new Color(252, 248, 241);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color CARD_BORDER = new Color(228, 220, 206);
    private static final Color INK = new Color(30, 25, 22);
    private static final Color SUBTLE_TEXT = new Color(120, 108, 96);
    private static final Color ACCENT = new Color(107, 28, 36);
    private static final Color ACCENT_DARK = new Color(74, 18, 24);
    private static final Color STOCK_OK = new Color(130, 118, 106);
    private static final Color ERROR = new Color(150, 36, 36);
    private static final Color SUCCESS = new Color(34, 94, 64);
    private static final Color SHADOW_COLOR = new Color(30, 20, 15, 12);

    private static final String FONT_FAMILY = "Garamond";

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
        frame.setSize(650, 560);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setBackground(BACKGROUND);
        panel.setLayout(null);
        frame.setContentPane(panel);

        // ----- En-tête -----

        JLabel titleLabel = new JLabel("French Chic", SwingConstants.CENTER);
        titleLabel.setBounds(0, 30, 650, 70);
        titleLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 60));
        titleLabel.setForeground(INK);

        JPanel line = new JPanel();
        line.setBounds(265, 104, 120, 2);
        line.setBackground(ACCENT);

        JLabel subtitleLabel = new JLabel("P r ê t - à - P o r t e r", SwingConstants.CENTER);
        subtitleLabel.setBounds(0, 114, 650, 25);
        subtitleLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        subtitleLabel.setForeground(SUBTLE_TEXT);

        panel.add(titleLabel);
        panel.add(line);
        panel.add(subtitleLabel);

        // ----- Ombre et carte produit -----
        
        ShadowPanel cardShadow = new ShadowPanel();
        cardShadow.setBounds(85, 155, 470, 350);

        JPanel card = new JPanel();
        card.setBounds(95, 160, 460, 340);
        card.setBackground(CARD_BACKGROUND);
        card.setLayout(null);
        card.setBorder(BorderFactory.createLineBorder(ACCENT, 1));

        JLabel badgeLabel = new JLabel("PRODUIT DU JOUR", SwingConstants.CENTER);
        badgeLabel.setBounds(0, 15, 460, 18);
        badgeLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        badgeLabel.setForeground(ACCENT_DARK);

        JLabel nameLabel = new JLabel(product.getName(), SwingConstants.CENTER);
        nameLabel.setBounds(20, 42, 420, 42);
        nameLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 28));

        JLabel descriptionLabel = new JLabel(
            "<html><p style='text-align: center; width: 320px;'>"
            + product.getDescription()
            + "</p></html>",
            SwingConstants.CENTER
        );
        descriptionLabel.setBounds(20, 82, 420, 22);
        descriptionLabel.setFont(new Font(FONT_FAMILY, Font.ITALIC, 12));
        descriptionLabel.setForeground(SUBTLE_TEXT);

        JPanel divider = new JPanel();
        divider.setBounds(180, 124, 100, 1);
        divider.setBackground(ACCENT);
        
        JLabel priceLabel = new JLabel(String.format("%.2f €", product.getPrice()), SwingConstants.CENTER);
        priceLabel.setBounds(20, 138, 420, 28);
        priceLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 22));
        priceLabel.setForeground(ACCENT_DARK);

        stockLabel = new JLabel("", SwingConstants.CENTER);
        stockLabel.setBounds(20, 170, 420, 20);
        stockLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        stockLabel.setForeground(STOCK_OK);

        JLabel quantityLabel = new JLabel("Quantité :");
        quantityLabel.setBounds(165, 211, 70, 28);
        quantityLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        quantityLabel.setForeground(SUBTLE_TEXT);
        quantityLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        quantityField = new JTextField("1");
        quantityField.setBounds(240, 210, 55, 30);
        quantityField.setHorizontalAlignment(JTextField.CENTER);
        quantityField.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        quantityField.setCaretPosition(quantityField.getText().length());
        
        quantityField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER, 1),
            BorderFactory.createEmptyBorder(2, 4, 2, 4)
        ));

        buyButton = new JButton("Acheter");
        buyButton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        buyButton.setBounds(130, 255, 200, 36);
        buyButton.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        buyButton.setBackground(ACCENT);
        buyButton.setForeground(Color.WHITE);
        buyButton.setFocusPainted(false);
        buyButton.setBorderPainted(false);
        buyButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        buyButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (buyButton.isEnabled()) {
                    buyButton.setBackground(ACCENT_DARK);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (buyButton.isEnabled()) {
                    buyButton.setBackground(ACCENT);
                }
            }
        });

        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setBounds(20, 300, 420, 35);
        messageLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));

        card.add(badgeLabel);
        card.add(nameLabel);
        card.add(descriptionLabel);
        card.add(divider);
        card.add(priceLabel);
        card.add(stockLabel);
        card.add(quantityLabel);
        card.add(quantityField);
        card.add(buyButton);
        card.add(messageLabel);

        panel.add(card);
        panel.add(cardShadow);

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
        stockLabel.setForeground(STOCK_OK);
        stockLabel.setText("Stock : " + stock + " articles");
    }

    /**
     * Affiche la rupture de stock et désactive le bouton « Acheter ».
     */
    public void showOutOfStock() {
        buyButton.setEnabled(false);
        buyButton.setBackground(new Color(200, 200, 200));
        buyButton.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        stockLabel.setText("Rupture de stock");
        stockLabel.setForeground(ERROR);
    }

    /**
     * Affiche un message d'erreur, en rouge.
     *
     * @param text le message à afficher
     */
    public void showError(String text) {
        messageLabel.setForeground(ERROR);
        messageLabel.setText(text);
    }

    /**
     * Affiche un message de confirmation, en vert.
     *
     * @param text le message à afficher
     */
    public void showSuccess(String text) {
        messageLabel.setForeground(SUCCESS);
        messageLabel.setText(text);
    }

    /**
     * Rend la fenêtre visible.
     */
    public void display() {
        frame.setVisible(true);
    }
    
    /**
     * Panneau qui dessine une ombre portée douce, en superposant plusieurs
     * rectangles arrondis semi-transparents dont les bords se fondent.
     */
    private static class ShadowPanel extends JPanel {

        ShadowPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int layers = 12;
            for (int i = layers; i > 0; i--) {
                g2.setColor(SHADOW_COLOR);
                g2.fillRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, 14, 14);
            }
            g2.dispose();
        }
    }
}