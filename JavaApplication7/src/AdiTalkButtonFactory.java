import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class AdiTalkButtonFactory {
    private static final int CORNER_RADIUS = 12;
    private static final Color BUTTON_PRIMARY = new Color(0x8B6F47); // Marron chaud
    private static final Color BUTTON_PRIMARY_HOVER = new Color(0xA0826D); // Marron clair
    private static final Color BUTTON_SECONDARY = new Color(0xB8A082); // Beige marron
    private static final Color BUTTON_SECONDARY_HOVER = new Color(0xC9B8A0); // Beige marron clair
    
    public static JButton createPrimaryButton(String text) {
        return createUniformButton(text, BUTTON_PRIMARY, Color.WHITE, BUTTON_PRIMARY_HOVER);
    }
    
    public static JButton createSecondaryButton(String text) {
        return createUniformButton(text, BUTTON_SECONDARY, AdiTalkTheme.COLOR_TEXT_DARK, BUTTON_SECONDARY_HOVER);
    }
    
    public static JButton createGhostButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setUI(new BasicButtonUI());
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setForeground(AdiTalkTheme.COLOR_TEXT_DARK);
        button.setFont(AdiTalkTheme.UI_FONT.deriveFont(Font.BOLD, 13f));
        button.setBorder(new CompoundBorder(
            new AdiTalkUIStyles.RoundedBorder(CORNER_RADIUS, new Color(0x8B6F47, true)),
            new EmptyBorder(10, 18, 10, 18)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(false);
        
        final Color hoverColor = new Color(0xD4C4B0); // Beige moyen
        final Color pressedColor = new Color(0xC9B8A0); // Beige marron clair
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setContentAreaFilled(true);
                button.setOpaque(true);
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setContentAreaFilled(false);
                button.setOpaque(false);
                button.setBackground(new Color(0, 0, 0, 0));
            }

            @Override
            public void mousePressed(MouseEvent e) {
                button.setContentAreaFilled(true);
                button.setOpaque(true);
                button.setBackground(pressedColor);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!button.contains(e.getPoint())) {
                    button.setContentAreaFilled(false);
                    button.setOpaque(false);
                } else {
                    button.setContentAreaFilled(true);
                    button.setOpaque(true);
                    button.setBackground(hoverColor);
                }
            }
        });
        return button;
    }
    
    private static JButton createUniformButton(String text, Color bgColor, Color fgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setUI(new BasicButtonUI());
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setForeground(fgColor);
        button.setBackground(bgColor);
        button.setFont(AdiTalkTheme.UI_FONT.deriveFont(Font.BOLD, 13f));
        button.setBorder(new CompoundBorder(
            new AdiTalkUIStyles.RoundedBorder(CORNER_RADIUS, new Color(bgColor.getRed(), bgColor.getGreen(), bgColor.getBlue(), 90)),
            new EmptyBorder(10, 18, 10, 18)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        
        final Color baseColor = bgColor;
        final Color pressedColor = AdiTalkTheme.darkenColor(bgColor, 0.12f);
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                button.setBackground(pressedColor);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (button.contains(e.getPoint())) {
                    button.setBackground(hoverColor);
                } else {
                    button.setBackground(baseColor);
                }
            }
        });
        return button;
    }
}

