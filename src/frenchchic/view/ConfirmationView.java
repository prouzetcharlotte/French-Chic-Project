package frenchchic.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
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
 * Écran de confirmation : numéro de transaction, lignes de la commande avec le stock restant,
 * total à payer à la livraison, adresse de livraison et bouton de retour à l'accueil.
 * La vue n'utilise que le contrôleur.
 */
public class ConfirmationView {

    /** Contrôleur du cas d'utilisation, seul interlocuteur de la vue. */
    private final PurchaseController controller;
    /** Fenêtre de cet écran. */
    private JFrame frame;

    /**
     * Crée l'écran, sans l'afficher (l'affichage se fait avec open()).
     *
     * @param controller contrôleur du cas d'utilisation, seul interlocuteur de la vue
     */
    public ConfirmationView(PurchaseController controller) {
        this.controller = controller;
    }

    /** Construit et affiche la fenêtre de confirmation. */
    public void open() {
        frame = SwingTheme.createFrame("French Chic - Confirmation", 900, 680);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(SwingTheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(15, 50, 25, 50));
        frame.setContentPane(root);
        root.add(SwingTheme.createBrandHeader(), BorderLayout.NORTH);

        JPanel card = SwingTheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(SwingTheme.createSectionTitle("Merci pour votre commande !"));
        card.add(Box.createVerticalStrut(8));

        JLabel transaction = new JLabel("<html>N° de transaction : <b><font color='#4A1218'>"
                + controller.getTransactionNumber() + "</font></b></html>");
        transaction.setFont(SwingTheme.font(Font.PLAIN, 20));
        transaction.setForeground(SwingTheme.INK);
        transaction.setHorizontalAlignment(SwingConstants.CENTER);
        transaction.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(transaction);
        card.add(Box.createVerticalStrut(10));

        // Tableau : produit / quantité / prix unitaire / sous-total / stock restant
        JPanel table = SwingTheme.createTable();
        int row = 0;
        SwingTheme.addTableRow(table, row++,
                SwingTheme.headerCell("Produit", SwingConstants.LEFT),
                SwingTheme.headerCell("Quantité", SwingConstants.RIGHT),
                SwingTheme.headerCell("Prix unitaire", SwingConstants.RIGHT),
                SwingTheme.headerCell("Sous-total", SwingConstants.RIGHT),
                SwingTheme.headerCell("Stock restant", SwingConstants.RIGHT));
        SwingTheme.addTableLine(table, row++, 5, SwingTheme.ACCENT, 1);

        // Chaque ligne du contrôleur vaut {libellé, quantité, prix unitaire, sous-total}.
        // Le panier est vide : la quantité disponible de chaque produit est son stock restant.
        for (String[] line : controller.getOrderLines()) {
            JLabel stock = SwingTheme.cell(remainingStock(line[0]), SwingConstants.RIGHT);
            stock.setForeground(SwingTheme.SUBTLE_TEXT);
            SwingTheme.addTableRow(table, row++,
                    SwingTheme.cell(line[0], SwingConstants.LEFT),
                    SwingTheme.cell(line[1], SwingConstants.RIGHT),
                    SwingTheme.cell(line[2], SwingConstants.RIGHT),
                    SwingTheme.cell(line[3], SwingConstants.RIGHT),
                    stock);
            SwingTheme.addTableLine(table, row++, 5, SwingTheme.LIGHT_BORDER, 1);
        }
        table.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(table);
        card.add(Box.createVerticalStrut(15));

        // Total à payer (à gauche) et adresse de livraison (à droite)
        JLabel total = new JLabel("<html>Total à payer à la livraison : <b><font color='#4A1218'>"
                + SwingTheme.price(controller.getOrderTotal()) + "</font></b></html>");
        total.setFont(SwingTheme.font(Font.PLAIN, 18));
        total.setForeground(SwingTheme.INK);
        JPanel totalBox = new JPanel(new BorderLayout());
        totalBox.setBackground(SwingTheme.HIGHLIGHT_BACKGROUND);
        totalBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SwingTheme.LIGHT_BORDER, 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));
        totalBox.add(total, BorderLayout.CENTER);

        JLabel delivery = new JLabel("<html><div style='text-align:right'>Livraison à : "
                + controller.getCustomerName() + "<br>" + controller.getDeliveryAddress()
                + "</div></html>", SwingConstants.RIGHT);
        delivery.setFont(SwingTheme.font(Font.PLAIN, 17));
        delivery.setForeground(SwingTheme.SUBTLE_TEXT);

        JPanel summary = new JPanel(new BorderLayout(20, 0));
        summary.setOpaque(false);
        summary.add(totalBox, BorderLayout.WEST);
        summary.add(delivery, BorderLayout.CENTER);
        summary.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(summary);
        card.add(Box.createVerticalStrut(20));

        // Retour à l'accueil, avec un panier vide
        JButton back = SwingTheme.createSecondaryButton("← Retour à l'écran d'accueil");
        JPanel backRow = new JPanel(new BorderLayout());
        backRow.setOpaque(false);
        backRow.add(back, BorderLayout.WEST);
        backRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(backRow);

        JPanel cardWrapper = new JPanel(new BorderLayout());
        cardWrapper.setOpaque(false);
        cardWrapper.add(card, BorderLayout.NORTH);
        root.add(cardWrapper, BorderLayout.CENTER);

        back.addActionListener(e -> {
            controller.showHome();
            if (PurchaseController.HOME.equals(controller.getCurrentScreen())) {
                frame.dispose();
                new HomeView(controller).open();
            }
        });

        frame.setVisible(true);
    }

    /**
     * Cherche le stock restant d'un produit commandé, à partir de son libellé.
     *
     * @param label libellé du produit, tel que renvoyé par getOrderLines()
     * @return le stock restant du produit, en texte
     */
    private String remainingStock(String label) {
        for (Object product : controller.getProducts()) {
            if (controller.getProductLabel(product).equals(label)) {
                return String.valueOf(controller.getAvailableQuantity(product));
            }
        }
        return "";
    }
}