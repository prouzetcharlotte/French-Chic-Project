package frenchchic.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Constantes graphiques et composants utilitaires partagés par les écrans Swing French Chic.
 */
final class SwingTheme {

    static final Color BACKGROUND = new Color(252, 248, 241);
    static final Color CARD_BACKGROUND = Color.WHITE;
    static final Color CARD_BORDER = new Color(228, 220, 206);
    static final Color INK = new Color(30, 25, 22);
    static final Color SUBTLE_TEXT = new Color(120, 108, 96);
    static final Color ACCENT = new Color(107, 28, 36);
    static final Color ACCENT_DARK = new Color(74, 18, 24);
    static final Color STOCK_OK = new Color(130, 118, 106);
    static final Color ERROR = new Color(150, 36, 36);
    static final Color SUCCESS = new Color(34, 94, 64);

    static final String FONT_FAMILY = "Garamond";

    private static final NumberFormat EURO_FORMAT = NumberFormat.getCurrencyInstance(Locale.FRANCE);

    private SwingTheme() {
    }

    static String formatEuro(double amount) {
        return EURO_FORMAT.format(amount);
    }

    static JPanel createBrandHeader(int width) {
        JPanel header = new JPanel(null);
        header.setBackground(BACKGROUND);
        header.setBounds(0, 15, width, 115);

        JLabel titleLabel = new JLabel("French Chic", SwingConstants.CENTER);
        titleLabel.setBounds(0, 5, width, 55);
        titleLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 48));
        titleLabel.setForeground(INK);

        JPanel line = new JPanel();
        line.setBounds((width - 120) / 2, 64, 120, 2);
        line.setBackground(ACCENT);

        JLabel subtitleLabel = new JLabel("P r ê t - à - P o r t e r", SwingConstants.CENTER);
        subtitleLabel.setBounds(0, 72, width, 24);
        subtitleLabel.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
        subtitleLabel.setForeground(SUBTLE_TEXT);

        header.add(titleLabel);
        header.add(line);
        header.add(subtitleLabel);
        return header;
    }

    static JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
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
        return button;
    }

    static JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        button.setBackground(CARD_BACKGROUND);
        button.setForeground(INK);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}