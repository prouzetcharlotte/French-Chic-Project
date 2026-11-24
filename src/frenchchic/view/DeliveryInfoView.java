package frenchchic.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import frenchchic.controller.PurchaseController;

/**
 * Écran « Informations de livraison » : achat en tant qu'invité, les 5 champs obligatoires
 * de l'acheteur, le montant à payer à la livraison et le bouton « Valider ma commande ».
 * La vue n'utilise que le contrôleur.
 */
public class DeliveryInfoView {

    /** Contrôleur du cas d'utilisation, seul interlocuteur de la vue. */
    private final PurchaseController controller;
    /** Fenêtre de cet écran. */
    private JFrame frame;

    /**
     * Crée l'écran, sans l'afficher (l'affichage se fait avec open()).
     *
     * @param controller contrôleur du cas d'utilisation, seul interlocuteur de la vue
     */
    public DeliveryInfoView(PurchaseController controller) {
        this.controller = controller;
    }

    /** Construit et affiche la fenêtre des informations de livraison. */
    public void open() {
        frame = SwingTheme.createFrame("French Chic - Informations de livraison", 900, 760);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(SwingTheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(15, 50, 25, 50));
        frame.setContentPane(root);
        root.add(SwingTheme.createBrandHeader(), BorderLayout.NORTH);

        JPanel card = SwingTheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(SwingTheme.createSectionTitle("Informations de livraison"));
        card.add(Box.createVerticalStrut(6));

        JLabel guest = new JLabel("Achat en tant qu'invité : aucun compte n'est nécessaire.");
        guest.setFont(SwingTheme.font(Font.ITALIC, 16));
        guest.setForeground(SwingTheme.SUBTLE_TEXT);
        guest.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(guest);
        card.add(Box.createVerticalStrut(15));

        // Formulaire : les 5 champs sont obligatoires
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        final JTextField lastName = addField(form, 0, "Nom *");
        final JTextField firstName = addField(form, 1, "Prénom *");
        final JTextField phone = addField(form, 2, "Numéro de téléphone *");
        final JTextField email = addField(form, 3, "Adresse mail *");
        final JTextField address = addField(form, 4, "Adresse de livraison *");
        form.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(form);
        card.add(Box.createVerticalStrut(15));

        // Encadré du paiement à la livraison, avec le total du panier
        JLabel payment = new JLabel("<html>Paiement à la livraison : <b><font color='#4A1218'>"
                + SwingTheme.price(controller.getCartTotal())
                + "</font></b> à régler à la réception du colis (aucune carte bancaire demandée).</html>");
        payment.setFont(SwingTheme.font(Font.PLAIN, 16));
        payment.setForeground(SwingTheme.INK);
        JPanel paymentBox = new JPanel(new BorderLayout());
        paymentBox.setBackground(SwingTheme.HIGHLIGHT_BACKGROUND);
        paymentBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SwingTheme.LIGHT_BORDER, 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));
        paymentBox.add(payment, BorderLayout.CENTER);
        paymentBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        paymentBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        card.add(paymentBox);

        // Zone de message d'erreur
        final JLabel message = SwingTheme.createMessageLabel();
        card.add(Box.createVerticalStrut(10));
        card.add(message);
        card.add(Box.createVerticalStrut(10));

        JButton validate = SwingTheme.createPrimaryButton("Valider ma commande");
        validate.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(validate);

        JPanel cardWrapper = new JPanel(new BorderLayout());
        cardWrapper.setOpaque(false);
        cardWrapper.add(card, BorderLayout.NORTH);
        root.add(cardWrapper, BorderLayout.CENTER);

        validate.addActionListener(e -> {
            String error = controller.validateOrder(lastName.getText(), firstName.getText(),
                    phone.getText(), email.getText(), address.getText());
            if (error != null) {
                message.setText(error);
                return;
            }
            if (PurchaseController.CONFIRMATION.equals(controller.getCurrentScreen())) {
                frame.dispose();
                new ConfirmationView(controller).open();
            }
        });

        frame.setVisible(true);
    }

    /**
     * Ajoute une ligne « libellé + champ de saisie » au formulaire.
     *
     * @param form  formulaire
     * @param row   numéro de la ligne
     * @param label libellé affiché à gauche
     * @return le champ de saisie créé
     */
    private JTextField addField(JPanel form, int row, String label) {
        JLabel text = new JLabel(label);
        text.setFont(SwingTheme.font(Font.PLAIN, 17));
        text.setForeground(SwingTheme.SUBTLE_TEXT);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(6, 0, 6, 25);
        form.add(text, c);

        JTextField field = SwingTheme.createTextField("");
        field.setPreferredSize(new Dimension(400, 36));
        c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = row;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        form.add(field, c);
        return field;
    }
}