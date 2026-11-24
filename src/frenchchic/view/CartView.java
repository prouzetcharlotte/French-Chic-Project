package frenchchic.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import frenchchic.controller.PurchaseController;

/**
 * Écran panier : produits, prix unitaires, quantités, sous-totaux et total, avec les boutons
 * « Continuer mes achats » et « Valider mon panier ». La vue n'utilise que le contrôleur.
 */
public class CartView {

    /** Contrôleur du cas d'utilisation, seul interlocuteur de la vue. */
    private final PurchaseController controller;
    /** Fenêtre de cet écran. */
    private JFrame frame;
    /** Zone de message d'erreur. */
    private JLabel message;

    /**
     * Crée l'écran, sans l'afficher (l'affichage se fait avec open()).
     *
     * @param controller contrôleur du cas d'utilisation, seul interlocuteur de la vue
     */
    public CartView(PurchaseController controller) {
        this.controller = controller;
    }

    /** Construit et affiche la fenêtre du panier. */
    public void open() {
        frame = SwingTheme.createFrame("French Chic - Panier", 900, 680);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(SwingTheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(15, 50, 25, 50));
        frame.setContentPane(root);
        root.add(SwingTheme.createBrandHeader(), BorderLayout.NORTH);

        JPanel card = SwingTheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(SwingTheme.createSectionTitle("Mon panier"));
        card.add(Box.createVerticalStrut(10));

        // Tableau : produit / prix unitaire / quantité / sous-total
        JPanel table = SwingTheme.createTable();
        int row = 0;
        SwingTheme.addTableRow(table, row++,
                SwingTheme.headerCell("Produit", SwingConstants.LEFT),
                SwingTheme.headerCell("Prix unitaire", SwingConstants.RIGHT),
                SwingTheme.headerCell("Quantité", SwingConstants.RIGHT),
                SwingTheme.headerCell("Sous-total", SwingConstants.RIGHT));
        SwingTheme.addTableLine(table, row++, 4, SwingTheme.ACCENT, 1);

        // Chaque ligne du contrôleur vaut {libellé, quantité, prix unitaire, sous-total}
        List<String[]> lines = controller.getCartLines();
        for (String[] line : lines) {
            SwingTheme.addTableRow(table, row++,
                    SwingTheme.cell(line[0], SwingConstants.LEFT),
                    SwingTheme.cell(line[2], SwingConstants.RIGHT),
                    SwingTheme.cell(line[1], SwingConstants.RIGHT),
                    SwingTheme.cell(line[3], SwingConstants.RIGHT));
            SwingTheme.addTableLine(table, row++, 4, SwingTheme.LIGHT_BORDER, 1);
        }

        // Ligne du total
        JLabel totalLabel = SwingTheme.cell("Total", SwingConstants.RIGHT);
        totalLabel.setFont(SwingTheme.font(Font.BOLD, 19));
        JLabel totalValue = SwingTheme.cell(SwingTheme.price(controller.getCartTotal()),
                SwingConstants.RIGHT);
        totalValue.setFont(SwingTheme.font(Font.BOLD, 21));
        totalValue.setForeground(SwingTheme.ACCENT_DARK);
        SwingTheme.addTableRow(table, row++, new JLabel(), new JLabel(), totalLabel, totalValue);

        table.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(table);

        // Zone de message d'erreur
        message = SwingTheme.createMessageLabel();
        card.add(Box.createVerticalStrut(10));
        card.add(message);
        card.add(Box.createVerticalStrut(15));

        // Boutons
        JButton continueShopping = SwingTheme.createSecondaryButton("← Continuer mes achats");
        JButton validate = SwingTheme.createPrimaryButton("Valider mon panier");
        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setOpaque(false);
        buttons.add(continueShopping, BorderLayout.WEST);
        buttons.add(validate, BorderLayout.EAST);
        buttons.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(buttons);

        JPanel cardWrapper = new JPanel(new BorderLayout());
        cardWrapper.setOpaque(false);
        cardWrapper.add(card, BorderLayout.NORTH);
        root.add(cardWrapper, BorderLayout.CENTER);

        continueShopping.addActionListener(e -> {
            controller.showHome();
            if (PurchaseController.HOME.equals(controller.getCurrentScreen())) {
                frame.dispose();
                new HomeView(controller).open();
            }
        });
        validate.addActionListener(e -> {
            String error = controller.validateCart();
            if (error != null) {
                message.setText(error);
                return;
            }
            if (PurchaseController.DELIVERY.equals(controller.getCurrentScreen())) {
                frame.dispose();
                new DeliveryInfoView(controller).open();
            }
        });

        frame.setVisible(true);
    }
}