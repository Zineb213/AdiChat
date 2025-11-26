import javax.swing.*;
import java.awt.*;

public class AdiTalkListRenderer extends DefaultListCellRenderer {
    private final java.util.Set<String> unreadTargets;
    
    public AdiTalkListRenderer(java.util.Set<String> unreadTargets) {
        this.unreadTargets = unreadTargets;
    }
    
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        label.setOpaque(true);
        label.setBorder(new javax.swing.border.EmptyBorder(8, 14, 8, 14));
        String text = value != null ? value.toString() : "";
        boolean isUnread = unreadTargets.contains(text);

        String displayText;
        if (text.startsWith("Groupe:")) {
            String name = text.substring(7);
            displayText = "<html><div style='font-weight:bold;'>" + name + "</div><div style='color:#B9BBBE;font-size:11px;'>Groupe</div></html>";
        } else if ("Broadcast".equals(text)) {
            displayText = "<html><div style='font-weight:bold;'>Broadcast</div></html>";
        } else {
            displayText = "<html><div style='font-weight:bold;'>" + text + "</div></html>";
        }
        label.setText(displayText);
        label.setIcon(isUnread ? new DotIcon(AdiTalkTheme.COLOR_ACCENT, 10) : null);
        label.setIconTextGap(10);

        if (isSelected) {
            label.setBackground(AdiTalkTheme.COLOR_ACCENT.darker());
            label.setForeground(Color.WHITE);
        } else if (isUnread) {
            label.setBackground(new Color(0x2E3940));
            label.setForeground(AdiTalkTheme.COLOR_ACCENT);
        } else {
            label.setBackground(AdiTalkTheme.COLOR_PANEL);
            label.setForeground(AdiTalkTheme.COLOR_TEXT_DARK);
        }
        label.setFont(AdiTalkTheme.UI_FONT);
        return label;
    }
    
    private static class DotIcon implements Icon {
        private final Color color;
        private final int size;

        DotIcon(Color color, int size) {
            this.color = color;
            this.size = size;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y, size, size);
            g2.dispose();
        }
    }
}

