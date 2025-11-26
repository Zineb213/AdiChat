import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AdiTalkUIStyles {
    
    public static class RoundedBorder implements Border {
        private final int radius;
        private final Color lineColor;

        public RoundedBorder(int radius, Color lineColor) {
            this.radius = radius;
            this.lineColor = lineColor;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 10, 6, 10);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            if (lineColor == null) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(lineColor);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
    }
    
    public static class GradientPanel extends javax.swing.JPanel {
        public GradientPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint paint = new GradientPaint(
                    0, 0, AdiTalkTheme.COLOR_GRADIENT_START,
                    getWidth(), getHeight(), AdiTalkTheme.COLOR_GRADIENT_END
            );
            g2.setPaint(paint);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 32, 32);
            g2.dispose();
        }

        @Override
        public boolean isOpaque() {
            return false;
        }
    }
    
    public static void styleTextField(javax.swing.JTextField field) {
        field.setForeground(AdiTalkTheme.COLOR_TEXT_DARK);
        field.setCaretColor(AdiTalkTheme.COLOR_ACCENT);
        field.setBackground(AdiTalkTheme.COLOR_PANEL);
        field.setBorder(new CompoundBorder(
                new RoundedBorder(22, AdiTalkTheme.COLOR_BORDER),
                new EmptyBorder(8, 12, 8, 12)
        ));
    }
    
    public static void styleTextFieldPopup(javax.swing.JTextField field) {
        styleFieldCommon(field);
        field.setBorder(new CompoundBorder(new BlackBorder(2), new EmptyBorder(8, 12, 8, 12)));
    }
    
    public static void stylePasswordFieldPopup(javax.swing.JPasswordField field) {
        styleFieldCommon(field);
        field.setBorder(new CompoundBorder(new BlackBorder(2), new EmptyBorder(8, 12, 8, 12)));
    }
    
    private static void styleFieldCommon(javax.swing.JComponent field) {
        field.setForeground(AdiTalkTheme.COLOR_TEXT_DARK);
        if (field instanceof javax.swing.text.JTextComponent) {
            ((javax.swing.text.JTextComponent) field).setCaretColor(AdiTalkTheme.COLOR_ACCENT);
        }
        field.setBackground(AdiTalkTheme.COLOR_PANEL);
    }
    
    public static class BlackBorder implements Border {
        private final int thickness;

        public BlackBorder(int thickness) {
            this.thickness = thickness;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, thickness, thickness, thickness);
        }

        @Override
        public boolean isBorderOpaque() {
            return true;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(Color.BLACK);
            g2.setStroke(new java.awt.BasicStroke(thickness));
            g2.drawRect(x + thickness/2, y + thickness/2, width - thickness, height - thickness);
            g2.dispose();
        }
    }
}

