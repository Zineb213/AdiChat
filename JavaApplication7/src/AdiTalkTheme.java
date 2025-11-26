import java.awt.Color;
import java.awt.Font;

public class AdiTalkTheme {
    // Palette marron/beige confortable
    public static final Color COLOR_ACCENT = new Color(0x8B6F47); // Marron chaud
    public static final Color COLOR_ACCENT_HOVER = new Color(0xA0826D); // Marron clair
    public static final Color COLOR_BG = new Color(0xF5E6D3); // Beige très clair
    public static final Color COLOR_PANEL = new Color(0xE8D5C4); // Beige clair
    public static final Color COLOR_PANEL_ALT = new Color(0xD4C4B0); // Beige moyen
    public static final Color COLOR_TEXT_DARK = new Color(0x3E2723); // Marron foncé pour texte
    public static final Color COLOR_TEXT_MUTED = new Color(0x6D4C41); // Marron moyen
    public static final Color COLOR_BORDER = new Color(0x8B6F47); // Marron chaud
    public static final Color COLOR_GRADIENT_START = new Color(0x8B6F47);
    public static final Color COLOR_GRADIENT_END = new Color(0xA0826D);
    public static final Font UI_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    
    public static Color lightenColor(Color color, float fraction) {
        fraction = Math.min(1f, Math.max(0f, fraction));
        int red = color.getRed() + Math.round((255 - color.getRed()) * fraction);
        int green = color.getGreen() + Math.round((255 - color.getGreen()) * fraction);
        int blue = color.getBlue() + Math.round((255 - color.getBlue()) * fraction);
        return new Color(red, green, blue, color.getAlpha());
    }
    
    public static Color darkenColor(Color color, float fraction) {
        fraction = Math.min(1f, Math.max(0f, fraction));
        int red = Math.round(color.getRed() * (1 - fraction));
        int green = Math.round(color.getGreen() * (1 - fraction));
        int blue = Math.round(color.getBlue() * (1 - fraction));
        return new Color(red, green, blue, color.getAlpha());
    }
}

