package frenchchic.view;

import frenchchic.controller.PurchaseController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Écran « Informations de livraison » : saisie simplifiée sans création de compte
 * et paiement à la livraison (aucune carte bancaire demandée).
 */
public class DeliveryInfoView {

    private final PurchaseController controller;
    private final JFrame frame;
    private final JTextField lastNameField;
    private final JTextField firstNameField;
    private final JTextField phoneField;
    private final JTextField emailField;
    private final JTextField addressField;
    private final JLabel paymentInfoLabel;
    private final JLabel messageLabel;

    public DeliveryInfoView(PurchaseController controller) {
        this.controller = controller;
        this.frame = new JFrame("French Chic - Informations de livraison");
        this.frame.setSize(760, 620);
        this.frame.setLocationRelativeTo(null);
        this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(SwingTheme.BACKGROUND);
        root.setBorder(new EmptyBorder(12, 35, 18, 35));

        JPanel header = SwingTheme.createBrandHeader(690);
        header.setPreferredSize(new Dimension(690, 100));

        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(SwingTheme.CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SwingTheme.ACCENT, 1),
                new EmptyBorder(15, 25, 15, 25)
        ));

        JPanel topTexts = new JPanel(new BorderLayout(0, 4));
        topTexts.setBackground(SwingTheme.CARD_BACKGROUND);
        JLabel title = new JLabel("INFORMATIONS DE LIVRAISON", SwingConstants.CENTER);
        title.setFont(new Font(SwingTheme.FONT_FAMILY, Font.BOLD, 16));
        title.setForeground(SwingTheme.ACCENT_DARK);

        JLabel guestNote = new JLabel("Achat en tant qu'invité : aucun compte n'est nécessaire.", SwingConstants.CENTER);
        guestNote.setFont(new Font(SwingTheme.FONT_FAMILY, Font.ITALIC, 12));
        guestNote.setForeground(SwingTheme.SUBTLE_TEXT);

        topTexts.add(title, BorderLayout.NORTH);
        topTexts.add(guestNote, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(SwingTheme.CARD_BACKGROUND);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        this.lastNameField = new JTextField();
        this.firstNameField = new JTextField();
        this.phoneField = new JTextField();
        this.emailField = new JTextField();
        this.addressField = new JTextField();

        addFieldRow(form, gbc, 0, "Nom *", lastNameField);
        addFieldRow(form, gbc, 1, "Prénom *", firstNameField);
        addFieldRow(form, gbc, 2, "Numéro de téléphone *", phoneField);
        addFieldRow(form, gbc, 3, "Adresse mail *", emailField);
        addFieldRow(form, gbc, 4, "Adresse de livraison *", addressField);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 8));
        bottomPanel.setBackground(SwingTheme.CARD_BACKGROUND);

        this.paymentInfoLabel = new JLabel(
                "Paiement à la livraison : 0,00 € à régler à la réception du colis (aucune carte bancaire demandée).",
                SwingConstants.CENTER
        );
        this.paymentInfoLabel.setFont(new Font(SwingTheme.FONT_FAMILY, Font.PLAIN, 13));
        this.paymentInfoLabel.setForeground(SwingTheme.INK);
        this.paymentInfoLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SwingTheme.CARD_BORDER, 1),
                new EmptyBorder(8, 10, 8, 10)
        ));

        this.messageLabel = new JLabel("", SwingConstants.CENTER);
        this.messageLabel.setFont(new Font(SwingTheme.FONT_FAMILY, Font.PLAIN, 13));
        this.messageLabel.setForeground(SwingTheme.ERROR);

        JPanel buttonsRow = new JPanel(new BorderLayout());
        buttonsRow.setBackground(SwingTheme.CARD_BACKGROUND);

        JButton backButton = SwingTheme.createSecondaryButton("← Retour au panier");
        backButton.setPreferredSize(new Dimension(170, 38));
        backButton.setBorder(BorderFactory.createLineBorder(SwingTheme.ACCENT, 1));
        backButton.addActionListener(e -> controller.showCart());

        JButton submitButton = SwingTheme.createPrimaryButton("Valider ma commande");
        submitButton.setPreferredSize(new Dimension(210, 38));
        submitButton.addActionListener(e -> controller.validateOrder(
                lastNameField.getText(),
                firstNameField.getText(),
                phoneField.getText(),
                emailField.getText(),
                addressField.getText()
        ));

        buttonsRow.add(backButton, BorderLayout.WEST);
        buttonsRow.add(submitButton, BorderLayout.EAST);

        bottomPanel.add(this.paymentInfoLabel, BorderLayout.NORTH);
        bottomPanel.add(this.messageLabel, BorderLayout.CENTER);
        bottomPanel.add(buttonsRow, BorderLayout.SOUTH);

        card.add(topTexts, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(bottomPanel, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        this.frame.setContentPane(root);
    }

    private void addFieldRow(JPanel form, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.35;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font(SwingTheme.FONT_FAMILY, Font.PLAIN, 14));
        label.setForeground(SwingTheme.INK);
        form.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        field.setFont(new Font(SwingTheme.FONT_FAMILY, Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(260, 30));
        form.add(field, gbc);
    }

    public void setTotalAmount(double total) {
        paymentInfoLabel.setText(
                "Paiement à la livraison : " + SwingTheme.formatEuro(total)
                        + " à régler à la réception du colis (aucune carte bancaire demandée)."
        );
    }

    public void clearFields() {
        lastNameField.setText("");
        firstNameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");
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