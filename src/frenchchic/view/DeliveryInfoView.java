package frenchchic.view;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import frenchchic.controller.PurchaseController;

/**
 * Écran « Informations de livraison » : les 5 champs de l'acheteur, le montant à payer
 * à la livraison (pas de carte bancaire) et le bouton « Valider ma commande ».
 * La vue n'utilise que le contrôleur.
 */
public class DeliveryInfoView {

    private final PurchaseController controller;
    private JFrame frame;

    public DeliveryInfoView(PurchaseController controller) {
        this.controller = controller;
    }

    public void open() {
        frame = new JFrame("French Chic - Informations de livraison");
        frame.setSize(650, 500);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        frame.setContentPane(panel);
        frame.setLayout(null);

        JLabel title = new JLabel("Informations de livraison");
        title.setBounds(150, 20, 450, 40);
        title.setFont(new Font("", Font.PLAIN, 28));
        title.setForeground(Color.PINK);

        JLabel total = new JLabel("Paiement à la livraison : "
                + Screens.price(controller.getCartTotal()));
        total.setBounds(150, 70, 400, 20);

        final JTextField lastName = addField("Nom", 105);
        final JTextField firstName = addField("Prénom", 145);
        final JTextField phone = addField("Téléphone", 185);
        final JTextField email = addField("Adresse mail", 225);
        final JTextField address = addField("Adresse de livraison", 265);

        JButton validate = new JButton("Valider ma commande");
        validate.setBounds(150, 320, 220, 30);

        final JLabel message = new JLabel("");
        message.setBounds(150, 365, 450, 30);
        message.setForeground(Color.RED);

        validate.addActionListener(e -> {
            String error = controller.validateOrder(lastName.getText(), firstName.getText(),
                    phone.getText(), email.getText(), address.getText());
            if (error != null) {
                message.setText(error);
                return;
            }
            frame.dispose();
            Screens.openCurrent(controller);
        });

        frame.add(title);
        frame.add(total);
        frame.add(validate);
        frame.add(message);
        frame.setVisible(true);
    }

    /** Crée un libellé et son champ de saisie, et les ajoute à la fenêtre. */
    private JTextField addField(String label, int y) {
        JLabel l = new JLabel(label);
        l.setBounds(20, y, 125, 25);
        l.setHorizontalAlignment(JLabel.RIGHT);
        JTextField field = new JTextField();
        field.setBounds(150, y, 300, 28);
        frame.add(l);
        frame.add(field);
        return field;
    }
}
