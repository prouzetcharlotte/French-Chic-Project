package frenchchic.view;

import frenchchic.controller.PurchaseController;
import frenchchic.model.Cart;
import frenchchic.model.CartLine;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Écran panier : affiche les lignes sélectionnées, les sous-totaux, le montant total,
 * le bouton « Continuer mes achats » et le bouton « Valider mon panier ».
 */
public class CartView {

    private final PurchaseController controller;
    private final JFrame frame;
    private final JPanel linesPanel;
    private final JLabel totalLabel;
    private final JLabel messageLabel;

    public CartView(PurchaseController controller) {
        this.controller = controller;
        this.frame = new JFrame("French Chic - Panier");
        this.frame.setSize(760, 580);
        this.frame.setLocationRelativeTo(null);
        this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(SwingTheme.BACKGROUND);
        root.setBorder(new EmptyBorder(15, 30, 20, 30));

        JPanel header = SwingTheme.createBrandHeader(700);
        header.setPreferredSize(new Dimension(700, 105));

        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(SwingTheme.CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SwingTheme.ACCENT, 1),
                new EmptyBorder(18, 22, 18, 22)
        ));

        JLabel title = new JLabel("MON PANIER", SwingConstants.CENTER);
        title.setFont(new Font(SwingTheme.FONT_FAMILY, Font.BOLD, 16));
        title.setForeground(SwingTheme.ACCENT_DARK);

        JPanel tableHeader = new JPanel(new GridLayout(1, 4));
        tableHeader.setBackground(SwingTheme.CARD_BACKGROUND);
        tableHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, SwingTheme.ACCENT));
        tableHeader.add(createColLabel("PRODUIT", SwingConstants.LEFT));
        tableHeader.add(createColLabel("PRIX UNITAIRE", SwingConstants.RIGHT));
        tableHeader.add(createColLabel("QUANTITÉ", SwingConstants.RIGHT));
        tableHeader.add(createColLabel("SOUS-TOTAL", SwingConstants.RIGHT));

        JPanel topCard = new JPanel(new BorderLayout(0, 10));
        topCard.setBackground(SwingTheme.CARD_BACKGROUND);
        topCard.add(title, BorderLayout.NORTH);
        topCard.add(tableHeader, BorderLayout.SOUTH);

        this.linesPanel = new JPanel();
        this.linesPanel.setLayout(new GridLayout(0, 1, 0, 6));
        this.linesPanel.setBackground(SwingTheme.CARD_BACKGROUND);

        JScrollPane scrollPane = new JScrollPane(this.linesPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(SwingTheme.CARD_BACKGROUND);

        JPanel footerCard = new JPanel(new BorderLayout(0, 8));
        footerCard.setBackground(SwingTheme.CARD_BACKGROUND);

        JPanel totalRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 4));
        totalRow.setBackground(SwingTheme.CARD_BACKGROUND);
        JLabel totalCaption = new JLabel("Total");
        totalCaption.setFont(new Font(SwingTheme.FONT_FAMILY, Font.BOLD, 16));
        totalCaption.setForeground(SwingTheme.INK);

        this.totalLabel = new JLabel("0,00 €");
        this.totalLabel.setFont(new Font(SwingTheme.FONT_FAMILY, Font.BOLD, 20));
        this.totalLabel.setForeground(SwingTheme.ACCENT_DARK);

        totalRow.add(totalCaption);
        totalRow.add(this.totalLabel);

        this.messageLabel = new JLabel("", SwingConstants.CENTER);
        this.messageLabel.setFont(new Font(SwingTheme.FONT_FAMILY, Font.PLAIN, 13));
        this.messageLabel.setForeground(SwingTheme.ERROR);

        JPanel actionsRow = new JPanel(new BorderLayout());
        actionsRow.setBackground(SwingTheme.CARD_BACKGROUND);

        JButton continueButton = SwingTheme.createSecondaryButton("← Continuer mes achats");
        continueButton.setPreferredSize(new Dimension(200, 38));
        continueButton.setBorder(BorderFactory.createLineBorder(SwingTheme.ACCENT, 1));
        continueButton.addActionListener(e -> controller.showHome());

        JButton validateButton = SwingTheme.createPrimaryButton("Valider mon panier");
        validateButton.setPreferredSize(new Dimension(200, 38));
        validateButton.addActionListener(e -> controller.validateCart());

        actionsRow.add(continueButton, BorderLayout.WEST);
        actionsRow.add(validateButton, BorderLayout.EAST);

        footerCard.add(totalRow, BorderLayout.NORTH);
        footerCard.add(this.messageLabel, BorderLayout.CENTER);
        footerCard.add(actionsRow, BorderLayout.SOUTH);

        card.add(topCard, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(footerCard, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        this.frame.setContentPane(root);
    }

    /**
     * Met à jour l'affichage des lignes et du montant total à partir du panier.
     *
     * @param cart panier courant
     */
    public void setCart(Cart cart) {
        linesPanel.removeAll();
        if (cart == null || cart.isEmpty()) {
            JLabel emptyLabel = new JLabel("Votre panier est vide", SwingConstants.CENTER);
            emptyLabel.setFont(new Font(SwingTheme.FONT_FAMILY, Font.ITALIC, 14));
            emptyLabel.setForeground(SwingTheme.SUBTLE_TEXT);
            linesPanel.add(emptyLabel);
            totalLabel.setText(SwingTheme.formatEuro(0.0));
        } else {
            for (CartLine line : cart.getLines()) {
                JPanel row = new JPanel(new GridLayout(1, 4));
                row.setBackground(Color.WHITE);
                row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, SwingTheme.CARD_BORDER));
                row.add(createRowLabel(line.getProduct().getName(), SwingConstants.LEFT));
                row.add(createRowLabel(SwingTheme.formatEuro(line.getProduct().getPrice()), SwingConstants.RIGHT));
                row.add(createRowLabel(String.valueOf(line.getQuantity()), SwingConstants.RIGHT));
                row.add(createRowLabel(SwingTheme.formatEuro(line.getSubtotal()), SwingConstants.RIGHT));
                linesPanel.add(row);
            }
            totalLabel.setText(SwingTheme.formatEuro(cart.getTotal()));
        }
        linesPanel.revalidate();
        linesPanel.repaint();
    }

    private JLabel createColLabel(String text, int align) {
        JLabel l = new JLabel(text, align);
        l.setFont(new Font(SwingTheme.FONT_FAMILY, Font.BOLD, 12));
        l.setForeground(SwingTheme.ACCENT_DARK);
        return l;
    }

    private JLabel createRowLabel(String text, int align) {
        JLabel l = new JLabel(text, align);
        l.setFont(new Font(SwingTheme.FONT_FAMILY, Font.PLAIN, 15));
        l.setForeground(SwingTheme.INK);
        return l;
    }

    public void showError(String text) {
        messageLabel.setForeground(SwingTheme.ERROR);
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

