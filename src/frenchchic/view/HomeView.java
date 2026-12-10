package frenchchic.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.AbstractBorder;

import frenchchic.controller.PurchaseController;

/**
 * Écran d'accueil du sprint 3 : affiche les boutons de filtrage par catégorie
 * (« Tous », « Pulls », « Robes », « Accessoires »), la recherche par mot-clé,
 * la grille des cartes produits (avec bordure dorée pailletée et scintillante sur
 * le produit le plus populaire : catégorie, libellé, prix, quantité disponible,
 * quantité et bouton « Ajouter au panier »), le bouton « Mon panier (n) » et
 * la zone de messages. La vue n'interagit qu'avec {@link PurchaseController}.
 */
public class HomeView {

    /** Libellé du bouton permettant d'afficher toutes les catégories. */
    private static final String ALL_CATEGORIES = "Tous";

    /** Contrôleur du cas d'utilisation, seul interlocuteur de la vue. */
    private final PurchaseController controller;
    /** Fenêtre principale de l'écran d'accueil. */
    private JFrame frame;
    /** Bouton « Mon panier (n) ». */
    private JButton cartButton;
    /** Conteneur de la grille des cartes produits. */
    private JPanel productsGrid;
    /** Zone de message d'erreur ou d'information. */
    private JLabel message;
    /** Libellé du produit le plus populaire courant (null si aucune commande). */
    private String popularProductName;
    /** Champ de saisie du mot-clé de recherche. */
    private JTextField searchField;
    /** Boutons de catégorie indexés par libellé (« Tous » + catégories du catalogue). */
    private final Map<String, JButton> categoryButtons = new LinkedHashMap<>();
    /** Callbacks de rafraîchissement des stocks affichés sur les cartes courantes. */
    private final List<Runnable> stockRefreshers = new ArrayList<>();
    /** Catégorie sélectionnée (null lorsque « Tous » est actif). */
    private String selectedCategory = null;

    /**
     * Crée l'écran d'accueil sans l'afficher (l'affichage se fait via {@link #open()}).
     *
     * @param controller contrôleur du cas d'utilisation, seul interlocuteur de la vue
     */
    public HomeView(PurchaseController controller) {
        this.controller = controller;
    }

    /**
     * Construit et affiche la fenêtre d'accueil avec les catégories, la recherche et le catalogue.
     */
    public void open() {
        frame = SwingTheme.createFrame("French Chic - Accueil", 980, 740);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(SwingTheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        frame.setContentPane(root);

        root.add(createTopBar(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 14));
        centerPanel.setOpaque(false);
        centerPanel.add(createFilterBar(), BorderLayout.NORTH);

        productsGrid = new JPanel(new GridLayout(0, 3, 20, 20));
        productsGrid.setOpaque(false);

        JPanel gridContainer = new JPanel(new BorderLayout());
        gridContainer.setOpaque(false);
        gridContainer.add(productsGrid, BorderLayout.NORTH);

        message = SwingTheme.createMessageLabel();
        message.setVerticalAlignment(SwingConstants.TOP);
        message.setBorder(BorderFactory.createEmptyBorder(18, 0, 10, 0));
        gridContainer.add(message, BorderLayout.CENTER);

        centerPanel.add(gridContainer, BorderLayout.CENTER);
        root.add(centerPanel, BorderLayout.CENTER);

        popularProductName = controller.getMostPopularProductLabel();
        selectedCategory = null;
        updateCategoryButtonStyles();
        refreshProducts(controller.getProducts(), false);
        refreshCartButton();

        frame.setVisible(true);
    }

    /**
     * Construit l'en-tête supérieur avec le logo centré et le bouton « Mon panier (n) » à droite.
     *
     * @return panneau supérieur de la fenêtre
     */
    private JPanel createTopBar() {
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

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Box.createRigidArea(new Dimension(cartButton.getPreferredSize().width, 1)),
                BorderLayout.WEST);
        top.add(SwingTheme.createBrandHeader(), BorderLayout.CENTER);
        top.add(cartBar, BorderLayout.EAST);
        return top;
    }

    /**
     * Construit la barre de filtrage par catégorie et de recherche par mot-clé.
     *
     * @return panneau de filtres et de recherche
     */
    private JPanel createFilterBar() {
        JPanel bar = new JPanel(new BorderLayout(15, 8));
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SwingTheme.LIGHT_BORDER, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        bar.setBackground(SwingTheme.HIGHLIGHT_BACKGROUND);

        JPanel categoriesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        categoriesPanel.setOpaque(false);

        JLabel categoryLabel = new JLabel("Catégorie :");
        categoryLabel.setFont(SwingTheme.font(Font.PLAIN, 16));
        categoryLabel.setForeground(SwingTheme.SUBTLE_TEXT);
        categoriesPanel.add(categoryLabel);

        registerCategoryButton(categoriesPanel, ALL_CATEGORIES, null);
        for (String categoryName : controller.getCategories()) {
            registerCategoryButton(categoriesPanel, categoryName, categoryName);
        }

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);

        searchField = SwingTheme.createTextField("");
        searchField.setPreferredSize(new Dimension(190, 36));
        searchField.setToolTipText("Rechercher un produit...");

        JButton searchButton = SwingTheme.createPrimaryButton("Rechercher");
        searchButton.addActionListener(e -> applyFilters());
        searchField.addActionListener(e -> applyFilters());

        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        bar.add(categoriesPanel, BorderLayout.WEST);
        bar.add(searchPanel, BorderLayout.EAST);
        return bar;
    }

    /**
     * Crée et enregistre un bouton de catégorie dans la barre de filtres.
     *
     * @param container     panneau recevant le bouton
     * @param buttonText    texte affiché sur le bouton
     * @param categoryValue valeur transmise à {@code filterProducts}, ou {@code null} pour « Tous »
     */
    private void registerCategoryButton(JPanel container, String buttonText, String categoryValue) {
        JButton button = SwingTheme.createSecondaryButton(buttonText);
        button.addActionListener(e -> {
            selectedCategory = categoryValue;
            updateCategoryButtonStyles();
            applyFilters();
        });
        categoryButtons.put(buttonText, button);
        container.add(button);
    }

    /**
     * Met en évidence visuellement le bouton de catégorie actif.
     */
    private void updateCategoryButtonStyles() {
        String activeKey = (selectedCategory == null) ? ALL_CATEGORIES : selectedCategory;
        for (Map.Entry<String, JButton> entry : categoryButtons.entrySet()) {
            boolean isSelected = entry.getKey().equals(activeKey);
            JButton btn = entry.getValue();
            btn.setBackground(isSelected ? SwingTheme.ACCENT : SwingTheme.CARD_BACKGROUND);
            btn.setForeground(isSelected ? SwingTheme.CARD_BACKGROUND : SwingTheme.ACCENT);
        }
    }

    /**
     * Applique les filtres courants (catégorie sélectionnée et mot-clé saisi) via le contrôleur.
     */
    private void applyFilters() {
        String keyword = searchField.getText();
        List<Object> filtered = controller.filterProducts(selectedCategory, keyword);
        refreshProducts(filtered, true);
    }

    /**
     * Met à jour la grille des produits affichés et gère le message en cas d'absence de résultat.
     *
     * @param productsToDisplay liste de produits renvoyée par le contrôleur
     * @param showEmptyMessage  {@code true} pour afficher le message si la liste est vide
     */
    private void refreshProducts(List<Object> productsToDisplay, boolean showEmptyMessage) {
        stockRefreshers.clear();
        productsGrid.removeAll();

        if (productsToDisplay.isEmpty()) {
            if (showEmptyMessage) {
                message.setText("Aucun produit ne correspond à votre recherche");
            }
        } else {
            message.setText(" ");
            for (Object product : productsToDisplay) {
                productsGrid.add(createProductCard(product));
            }
        }

        productsGrid.revalidate();
        productsGrid.repaint();
    }

    /**
     * Construit la carte d'un produit : badge coup de cœur et bordure dorée pailletée
     * si populaire, catégorie, libellé, prix, disponibilité, quantité et bouton.
     *
     * @param product référence opaque du produit fournie par le contrôleur
     * @return panneau représentant la carte du produit
     */
    private JPanel createProductCard(final Object product) {
        String productLabel = controller.getProductLabel(product);
        boolean isPopular = popularProductName != null && popularProductName.equals(productLabel);

        JPanel card = SwingTheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        if (isPopular) {
            GlitterGoldBorder glitterBorder = new GlitterGoldBorder(5, 13);
            card.setBorder(glitterBorder);

            Timer shimmerTimer = new Timer(180, ev -> {
                if (!card.isShowing()) {
                    ((Timer) ev.getSource()).stop();
                    return;
                }
                glitterBorder.tick();
                card.repaint();
            });
            shimmerTimer.start();

            JLabel popularBadge = new JLabel("  \u2665 COUP DE C\u0152UR  ");
            popularBadge.setOpaque(true);
            popularBadge.setBackground(SwingTheme.HIGHLIGHT_BACKGROUND);
            popularBadge.setForeground(SwingTheme.ACCENT_DARK);
            popularBadge.setFont(SwingTheme.font(Font.BOLD, 11));
            popularBadge.setAlignmentX(Component.CENTER_ALIGNMENT);
            card.add(popularBadge);
            card.add(Box.createVerticalStrut(8));
        }

        String categoryName = controller.getProductCategory(product);
        JLabel categoryLabel = new JLabel(categoryName.toUpperCase());
        categoryLabel.setFont(SwingTheme.font(Font.BOLD, 12));
        categoryLabel.setForeground(SwingTheme.SUBTLE_TEXT);
        categoryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel name = new JLabel(productLabel);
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

        card.add(categoryLabel);
        card.add(Box.createVerticalStrut(4));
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

        final Runnable refresh = () -> {
            int available = controller.getAvailableQuantity(product);
            if (available <= 0) {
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
            if (controller.getAvailableQuantity(product) <= 0) {
                message.setText("Produit en rupture de stock");
                return;
            }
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

    /**
     * Met à jour le libellé du bouton panier avec le nombre total d'articles ajoutés.
     */
    private void refreshCartButton() {
        cartButton.setText("Mon panier (" + controller.getCartItemCount() + ")");
    }

    /**
     * Bordure dorée pailletée et scintillante réservée au produit le plus populaire.
     */
    private static final class GlitterGoldBorder extends AbstractBorder {

        /** Épaisseur du trait doré, en pixels. */
        private final int thickness;
        /** Marge intérieure entre la bordure et le contenu de la carte, en pixels. */
        private final int padding;
        /** Générateur aléatoire à graine fixe : les paillettes sont placées toujours au même endroit. */
        private final Random random = new Random(42L);
        /**
         * Paillettes de la bordure. Pour chacune : position le long du périmètre (en
         * millièmes), forme (0 : point, 1 : croix, 2 : losange) et décalage dans le cycle
         * de scintillement.
         */
        private final int[][] sparkles;
        /** Étape courante du cycle de scintillement (de 0 à 11). */
        private int phase = 0;

        /**
         * Crée la bordure et tire au hasard 48 paillettes.
         *
         * @param thickness épaisseur du trait doré, en pixels
         * @param padding marge intérieure entre la bordure et le contenu, en pixels
         */
        GlitterGoldBorder(int thickness, int padding) {
            this.thickness = thickness;
            this.padding = padding;
            this.sparkles = new int[48][3];
            for (int i = 0; i < sparkles.length; i++) {
                sparkles[i][0] = random.nextInt(1000);
                sparkles[i][1] = random.nextInt(3);
                sparkles[i][2] = random.nextInt(12);
            }
        }

        /**
         * Passe à l'étape suivante du cycle de scintillement. Appelée périodiquement par un
         * Timer Swing, suivie d'un repaint() de la carte.
         */
        void tick() {
            phase = (phase + 1) % 12;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            int total = thickness + padding;
            return new Insets(total, total, total, total);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            int total = thickness + padding;
            insets.set(total, total, total, total);
            return insets;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int inset = thickness / 2;
                int bw = width - thickness;
                int bh = height - thickness;

                g2.setColor(new Color(212, 168, 52));
                g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawRect(x + inset, y + inset, bw, bh);

                int perimeter = Math.max(1, 2 * (bw + bh));
                for (int[] sp : sparkles) {
                    int pos = (int) ((sp[0] / 1000.0) * perimeter);
                    int[] pt = pointOnPerimeter(x + inset, y + inset, bw, bh, pos);
                    int px = pt[0];
                    int py = pt[1];

                    int cycle = (phase + sp[2]) % 12;
                    Color sparkleColor;
                    if (cycle < 3) {
                        sparkleColor = new Color(255, 253, 235);
                    } else if (cycle < 7) {
                        sparkleColor = new Color(255, 223, 105);
                    } else {
                        sparkleColor = new Color(176, 126, 24);
                    }

                    g2.setColor(sparkleColor);
                    if (sp[1] == 0) {
                        g2.fillOval(px - 2, py - 2, 4, 4);
                    } else if (sp[1] == 1) {
                        g2.setStroke(new BasicStroke(1.4f));
                        g2.drawLine(px - 3, py, px + 3, py);
                        g2.drawLine(px, py - 3, px, py + 3);
                    } else {
                        int[] xs = {px, px + 3, px, px - 3};
                        int[] ys = {py - 3, py, py + 3, py};
                        g2.fillPolygon(xs, ys, 4);
                    }
                }
            } finally {
                g2.dispose();
            }
        }

        /**
         * Calcule le point situé à une distance donnée le long du contour d'un rectangle,
         * en partant du coin supérieur gauche et en tournant dans le sens des aiguilles
         * d'une montre.
         *
         * @param x abscisse du coin supérieur gauche
         * @param y ordonnée du coin supérieur gauche
         * @param w largeur du rectangle
         * @param h hauteur du rectangle
         * @param pos distance parcourue le long du contour, en pixels
         * @return coordonnées {x, y} du point
         */
        private static int[] pointOnPerimeter(int x, int y, int w, int h, int pos) {
            if (pos < w) {
                return new int[] {x + pos, y};
            }
            pos -= w;
            if (pos < h) {
                return new int[] {x + w, y + pos};
            }
            pos -= h;
            if (pos < w) {
                return new int[] {x + w - pos, y + h};
            }
            pos -= w;
            return new int[] {x, y + h - Math.min(pos, h)};
        }
    }
}