package frenchchic.view;

import frenchchic.controller.PurchaseController;
import frenchchic.model.Order;
import frenchchic.model.OrderLine;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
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
 * Écran de confirmation : affiche le numéro de transaction unique, le récapitulatif,
 * le total à payer à la livraison, l'adresse de livraison et les stocks restants.
 */
public class ConfirmationView {

    private final PurchaseController controller;
    private final JFrame frame;
    private final JLabel transactionLabel;
    private final JPanel linesPanel;
    private final JLabel totalLabel;
    private final JLabel deliveryLabel;

    public ConfirmationView(PurchaseController controller) {
        this.controller = controller;
        this.frame = new JFrame("French Chic - Confirmation");
        this.frame.setSize(800, 620);
        this.frame.setLocationRelativeTo(null);
        this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(SwingTheme.BACKGROUND);
        root.setBorder(new EmptyBorder(12, 30, 18, 30));

        JPanel header = SwingTheme.createBrandHeader(740);
        header.setPreferredSize(new Dimension(740, 100));

        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(SwingTheme.CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SwingTheme.ACCENT, 1),
                new EmptyBorder(15, 22, 15, 22)
        ));

        JPanel topInfo = new JPanel(new GridLayout(2, 1, 0, 4));
        topInfo.setBackground(SwingTheme.CARD_BACKGROUND);
        JLabel thanksLabel = new JLabel("MERCI POUR VOTRE COMMANDE !", SwingConstants.CENTER);
        thanksLabel.setFont(new Font(SwingTheme.FONT_FAMILY, Font.BOLD, 16));
        thanksLabel.setForeground(SwingTheme.ACCENT_DARK);

        this.transactionLabel = new JLabel("N° de transaction : ", SwingConstants.CENTER);
        this.transactionLabel.setFont(new Font(SwingTheme.FONT_FAMILY, Font.BOLD, 15));
        this.transactionLabel.setForeground(SwingTheme.INK);

        topInfo.add(thanksLabel);
        topInfo.add(this.transactionLabel);

        JPanel tableHeader = new JPanel(new GridLayout(1, 5));
        tableHeader.setBackground(SwingTheme.CARD_BACKGROUND);
        tableHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, SwingTheme.ACCENT));
        tableHeader.add(createCol("PRODUIT", SwingConstants.LEFT));
        tableHeader.add(createCol("QUANTITÉ", SwingConstants.RIGHT));
        tableHeader.add(createCol("PRIX UNITAIRE", SwingConstants.RIGHT));
        tableHeader.add(createCol("SOUS-TOTAL", SwingConstants.RIGHT));
        tableHeader.add(createCol("STOCK RESTANT", SwingConstants.RIGHT));

        JPanel northSection = new JPanel(new BorderLayout(0, 8));
        northSection.setBackground(SwingTheme.CARD_BACKGROUND);
        northSection.add(topInfo, BorderLayout.NORTH);
        northSection.add(tableHeader, BorderLayout.SOUTH);

        this.linesPanel = new JPanel(new GridLayout(0, 1, 0, 6));
        this.linesPanel.setBackground(SwingTheme.CARD_BACKGROUND);

        JScrollPane scrollPane = new JScrollPane(this.linesPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(SwingTheme.CARD_BACKGROUND);

        JPanel southSection = new JPanel(new BorderLayout(0, 10));
        southSection.setBackground(SwingTheme.CARD_BACKGROUND);

        JPanel summaryRow = new JPanel(new BorderLayout());
        summaryRow.setBackground(SwingTheme.CARD_BACKGROUND);

        this.totalLabel = new JLabel("Total à payer à la livraison : 0,00 €");
        this.totalLabel.setFont(new Font(SwingTheme.FONT_FAMILY, Font.BOLD, 15));
        this.totalLabel.setForeground(SwingTheme.ACCENT_DARK);

        this.deliveryLabel = new JLabel("", SwingConstants.RIGHT);
        this.deliveryLabel.setFont(new Font(SwingTheme.FONT_FAMILY, Font.PLAIN, 13));
        this.deliveryLabel.setForeground(SwingTheme.SUBTLE_TEXT);

        summaryRow.add(this.totalLabel, BorderLayout.WEST);
        summaryRow.add(this.deliveryLabel, BorderLayout.EAST);

        JButton backHomeButton = SwingTheme.createSecondaryButton("← Retour à l'écran d'accueil");
        backHomeButton.setPreferredSize(new Dimension(230, 38));
        backHomeButton.setBorder(BorderFactory.createLineBorder(SwingTheme.ACCENT, 1));
        backHomeButton.addActionListener(e -> controller.showHome());

        southSection.add(summaryRow, BorderLayout.NORTH);
        southSection.add(backHomeButton, BorderLayout.SOUTH);

        card.add(northSection, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(southSection, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        this.frame.setContentPane(root);
    }

    /**
     * Remplit l'écran avec les détails de la commande confirmée.
     *
     * @param order commande confirmée
     */
    public void setOrder(Order order) {
        if (order == null) {
            return;
        }
        transactionLabel.setText("N° de transaction : " + order.getTransactionNumber());
        linesPanel.removeAll();
        for (OrderLine line : order.getLines()) {
            JPanel row = new JPanel(new GridLayout(1, 5));
            row.setBackground(Color.WHITE);
            row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, SwingTheme.CARD_BORDER));
            row.add(createRow(line.getProduct().getName(), SwingConstants.LEFT));
            row.add(createRow(String.valueOf(line.getQuantity()), SwingConstants.RIGHT));
            row.add(createRow(SwingTheme.formatEuro(line.getUnitPrice()), SwingConstants.RIGHT));
            row.add(createRow(SwingTheme.formatEuro(line.getSubtotal()), SwingConstants.RIGHT));
            row.add(createRow(String.valueOf(line.getProduct().getStock()), SwingConstants.RIGHT));
            linesPanel.add(row);
        }
        totalLabel.setText("Total à payer à la livraison : " + SwingTheme.formatEuro(order.getTotal()));
        deliveryLabel.setText(
                "<html>Livraison à : " + order.getFirstName() + " " + order.getLastName()
                        + "<br/>" + order.getDeliveryAddress() + "</html>"
        );
        linesPanel.revalidate();
        linesPanel.repaint();
    }

    private JLabel createCol(String text, int align) {
        JLabel l = new JLabel(text, align);
        l.setFont(new Font(SwingTheme.FONT_FAMILY, Font.BOLD, 12));
        l.setForeground(SwingTheme.ACCENT_DARK);
        return l;
    }

    private JLabel createRow(String text, int align) {
        JLabel l = new JLabel(text, align);
        l.setFont(new Font(SwingTheme.FONT_FAMILY, Font.PLAIN, 14));
        l.setForeground(SwingTheme.INK);
        return l;
    }

    public void display() {
        frame.setVisible(true);
    }

    public void hideWindow() {
        frame.setVisible(false);
    }
}

