package frenchchic.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Charte graphique commune aux quatre écrans, reprise des maquettes du sprint 2 :
 * couleurs, polices, en-tête « French Chic / Prêt-à-Porter », cartes, boutons et tableaux.
 * Cette classe ne dépend ni du contrôleur ni du métier : elle ne fait que de l'affichage.
 */
final class SwingTheme {

    /** Fond crème des fenêtres. */
    static final Color BACKGROUND = new Color(252, 248, 241);
    /** Fond blanc des cartes. */
    static final Color CARD_BACKGROUND = Color.WHITE;
    /** Bordeaux de la marque (bordures, boutons, titres de colonnes). */
    static final Color ACCENT = new Color(107, 28, 36);
    /** Bordeaux foncé (prix, survol des boutons). */
    static final Color ACCENT_DARK = new Color(74, 18, 24);
    /** Texte principal. */
    static final Color INK = new Color(30, 25, 22);
    /** Texte secondaire (sous-titre, libellés, stock). */
    static final Color SUBTLE_TEXT = new Color(120, 108, 96);
    /** Bordures et séparateurs discrets. */
    static final Color LIGHT_BORDER = new Color(228, 220, 206);
    /** Fond des encadrés « paiement à la livraison » et « total ». */
    static final Color HIGHLIGHT_BACKGROUND = new Color(250, 245, 238);
    /** Fond d'un bouton désactivé. */
    static final Color DISABLED = new Color(200, 196, 190);
    /** Couleur des messages d'erreur et de « Rupture de stock ». */
    static final Color ERROR = new Color(150, 36, 36);

    /** Police des maquettes (Garamond), ou une police à empattements si elle n'est pas installée. */
    static final String FONT_FAMILY = chooseFontFamily();

    /** Classe utilitaire : aucune instance n'est créée. */
    private SwingTheme() {
    }

    /**
     * Renvoie le montant affiché à la française, ex. « 29,99 € ».
     *
     * @param amount montant en euros
     * @return le montant affiché à la française, ex. « 29,99 € »
     */
    static String price(double amount) {
        return String.format(Locale.FRANCE, "%.2f €", amount);
    }

    /**
     * Renvoie la police de la charte, au style et à la taille demandés.
     *
     * @param style Font.PLAIN, Font.BOLD ou Font.ITALIC
     * @param size  taille en points
     * @return la police de la charte, au style et à la taille demandés
     */
    static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    /**
     * Crée une fenêtre centrée sur l'écran, au fond crème. Fermer la fenêtre quitte l'application.
     *
     * @param title  titre de la fenêtre, ex. « French Chic - Accueil »
     * @param width  largeur en pixels
     * @param height hauteur en pixels
     * @return la fenêtre, pas encore visible
     */
    static JFrame createFrame(String title, int width, int height) {
        JFrame frame = new JFrame(title);
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(BACKGROUND);
        return frame;
    }

    /**
     * Renvoie l'en-tête des maquettes : « French Chic », un trait bordeaux et « Prêt-à-Porter ».
     *
     * @return l'en-tête des maquettes : « French Chic », un trait bordeaux et « Prêt-à-Porter »
     */
    static JPanel createBrandHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel title = new JLabel("French Chic");
        title.setFont(font(Font.PLAIN, 52));
        title.setForeground(INK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel line = createLine(ACCENT, 130, 2);
        line.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("P r ê t - à - P o r t e r");
        subtitle.setFont(font(Font.PLAIN, 14));
        subtitle.setForeground(SUBTLE_TEXT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(line);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(18));
        return header;
    }

    /**
     * Renvoie un trait horizontal de taille fixe.
     *
     * @param color     couleur du trait
     * @param width     largeur en pixels
     * @param thickness épaisseur en pixels
     * @return un trait horizontal de taille fixe
     */
    static JPanel createLine(Color color, int width, int thickness) {
        JPanel line = new JPanel();
        line.setBackground(color);
        Dimension size = new Dimension(width, thickness);
        line.setPreferredSize(size);
        line.setMinimumSize(size);
        line.setMaximumSize(size);
        return line;
    }

    /**
     * Renvoie une carte blanche bordée de bordeaux, avec une marge intérieure.
     *
     * @return une carte blanche bordée de bordeaux, avec une marge intérieure
     */
    static JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT, 1),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)));
        return card;
    }

    /**
     * Renvoie le titre en majuscules, bordeaux, gras et centré.
     *
     * @param text titre de section, ex. « Mon panier »
     * @return le titre en majuscules, bordeaux, gras et centré
     */
    static JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text.toUpperCase(), SwingConstants.CENTER);
        label.setFont(font(Font.BOLD, 16));
        label.setForeground(ACCENT);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    /**
     * Renvoie la zone de message d'erreur, vide au départ, centrée sous le contenu.
     *
     * @return la zone de message d'erreur, vide au départ, centrée sous le contenu
     */
    static JLabel createMessageLabel() {
        JLabel label = new JLabel(" ", SwingConstants.CENTER);
        label.setFont(font(Font.PLAIN, 16));
        label.setForeground(ERROR);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    /**
     * Crée un bouton plein bordeaux (action principale). Quand il est désactivé, il devient gris.
     *
     * @param text texte du bouton
     * @return le bouton
     */
    static JButton createPrimaryButton(String text) {
        final JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(font(Font.BOLD, 16));
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(ACCENT_DARK);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(ACCENT);
                }
            }
        });
        // Gris quand le bouton est désactivé (produit en rupture de stock)
        button.addPropertyChangeListener("enabled", e -> {
            button.setBackground(button.isEnabled() ? ACCENT : DISABLED);
            button.setCursor(new Cursor(button.isEnabled() ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        });
        return button;
    }

    /**
     * Renvoie un bouton blanc bordé de bordeaux (action secondaire : « Mon panier », retours).
     *
     * @param text texte du bouton
     * @return un bouton blanc bordé de bordeaux (action secondaire : « Mon panier », retours)
     */
    static JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(font(Font.BOLD, 16));
        button.setBackground(CARD_BACKGROUND);
        button.setForeground(ACCENT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT, 1),
                BorderFactory.createEmptyBorder(9, 24, 9, 24)));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * Renvoie un champ de saisie bordé de beige, dans la police de la charte.
     *
     * @param text texte initial du champ
     * @return un champ de saisie bordé de beige, dans la police de la charte
     */
    static JTextField createTextField(String text) {
        JTextField field = new JTextField(text);
        field.setFont(font(Font.PLAIN, 16));
        field.setForeground(INK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LIGHT_BORDER, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        return field;
    }

    /**
     * Renvoie un panneau transparent prêt à recevoir un tableau (lignes ajoutées avec addTableRow).
     *
     * @return un panneau transparent prêt à recevoir un tableau (lignes ajoutées avec addTableRow)
     */
    static JPanel createTable() {
        JPanel table = new JPanel(new GridBagLayout());
        table.setOpaque(false);
        return table;
    }

    /**
     * Renvoie le titre de colonne, en majuscules, bordeaux et gras.
     *
     * @param text  titre de colonne
     * @param align SwingConstants.LEFT ou SwingConstants.RIGHT
     * @return le titre de colonne, en majuscules, bordeaux et gras
     */
    static JLabel headerCell(String text, int align) {
        JLabel label = new JLabel(text.toUpperCase(), align);
        label.setFont(font(Font.BOLD, 13));
        label.setForeground(ACCENT);
        return label;
    }

    /**
     * Renvoie une cellule de tableau.
     *
     * @param text  contenu de la cellule
     * @param align SwingConstants.LEFT ou SwingConstants.RIGHT
     * @return une cellule de tableau
     */
    static JLabel cell(String text, int align) {
        JLabel label = new JLabel(text, align);
        label.setFont(font(Font.PLAIN, 17));
        label.setForeground(INK);
        return label;
    }

    /**
     * Ajoute une ligne de cellules au tableau. La première colonne prend la place restante.
     *
     * @param table tableau créé par createTable()
     * @param row   numéro de la ligne (0, 1, 2…)
     * @param cells cellules de la ligne, de gauche à droite
     */
    static void addTableRow(JPanel table, int row, JLabel... cells) {
        for (int col = 0; col < cells.length; col++) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = col;
            c.gridy = row;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = (col == 0) ? 1.0 : 0.0;
            c.insets = new Insets(10, (col == 0) ? 10 : 30, 10, 10);
            table.add(cells[col], c);
        }
    }

    /**
     * Ajoute un trait horizontal sur toute la largeur du tableau.
     *
     * @param table     tableau créé par createTable()
     * @param row       numéro de la ligne occupée par le trait
     * @param columns   nombre de colonnes du tableau
     * @param color     couleur du trait
     * @param thickness épaisseur en pixels
     */
    static void addTableLine(JPanel table, int row, int columns, Color color, int thickness) {
        JPanel line = new JPanel();
        line.setBackground(color);
        line.setPreferredSize(new Dimension(1, thickness));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = columns;
        c.fill = GridBagConstraints.HORIZONTAL;
        table.add(line, c);
    }

    /**
     * Cherche Garamond, puis Georgia ; sinon prend la police à empattements par défaut de Java.
     *
     * @return le nom de la famille de polices à utiliser
     */
    private static String chooseFontFamily() {
        String[] installed = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String wanted : new String[] {"Garamond", "EB Garamond", "Georgia"}) {
            for (String family : installed) {
                if (family.equalsIgnoreCase(wanted)) {
                    return family;
                }
            }
        }
        return Font.SERIF;
    }
}