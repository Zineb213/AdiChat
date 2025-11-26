import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;

public class AdiTalkAuthDialog {
    private final JFrame parentFrame;
    
    public AdiTalkAuthDialog(JFrame parent) {
        this.parentFrame = parent;
    }
    
    public String showLoginDialog() {
        while (true) {
            JPanel p = new JPanel(new BorderLayout(10, 10));
            p.setBackground(AdiTalkTheme.COLOR_BG);
            p.setBorder(new EmptyBorder(20, 20, 20, 20));
            
            JPanel fields = new JPanel(new GridLayout(2, 2, 12, 12));
            fields.setBackground(AdiTalkTheme.COLOR_PANEL);
            fields.setBorder(new CompoundBorder(
                new AdiTalkUIStyles.RoundedBorder(16, AdiTalkTheme.COLOR_BORDER),
                new EmptyBorder(16, 16, 16, 16)
            ));
            
            JTextField u = new JTextField();
            JPasswordField pwd = new JPasswordField();
            AdiTalkUIStyles.styleTextFieldPopup(u);
            AdiTalkUIStyles.stylePasswordFieldPopup(pwd);
            
            JLabel userL = createLabel("Nom d'utilisateur:"), passL = createLabel("Mot de passe:");
            
            fields.add(userL);
            fields.add(u);
            fields.add(passL);
            fields.add(pwd);
            p.add(fields, BorderLayout.CENTER);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
            btns.setBackground(AdiTalkTheme.COLOR_BG);
            JButton loginBtn = AdiTalkButtonFactory.createPrimaryButton("Se connecter");
            JButton regBtn = AdiTalkButtonFactory.createSecondaryButton("S'inscrire");
            btns.add(loginBtn);
            btns.add(regBtn);
            p.add(btns, BorderLayout.SOUTH);

            JDialog dialog = new JDialog(parentFrame, "AdiTalk - Connexion", true);
            dialog.getContentPane().setBackground(AdiTalkTheme.COLOR_BG);
            dialog.getContentPane().add(p);
            dialog.pack();
            dialog.setResizable(false);
            dialog.setLocationRelativeTo(parentFrame);

            final boolean[] result = {false};
            loginBtn.addActionListener(e -> {
                String user = u.getText().trim();
                char[] pass = pwd.getPassword();
                if (user.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Nom d'utilisateur requis.", "Erreur", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (AdiTalkAuthManager.verifyLocalCredentials(user, pass)) {
                    result[0] = true;
                    dialog.dispose();
                } else {
                    int r = JOptionPane.showConfirmDialog(dialog, "Utilisateur introuvable ou mot de passe incorrect. Voulez-vous vous inscrire ?", "Échec", JOptionPane.YES_NO_OPTION);
                    if (r == JOptionPane.YES_OPTION) {
                        boolean ok = showRegistrationDialog();
                        if (ok) JOptionPane.showMessageDialog(dialog, "Inscription réussie. Réessayez de vous connecter.");
                    }
                }
            });

            regBtn.addActionListener(e -> {
                boolean ok = showRegistrationDialog();
                if (ok) JOptionPane.showMessageDialog(dialog, "Inscription réussie. Vous pouvez maintenant vous connecter.");
            });

            dialog.setVisible(true);
            if (result[0]) return u.getText().trim();
            int cancel = JOptionPane.showConfirmDialog(parentFrame, "Voulez-vous annuler ?", "Quitter", JOptionPane.YES_NO_OPTION);
            if (cancel == JOptionPane.YES_OPTION) return null;
        }
    }

    private boolean showRegistrationDialog() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(AdiTalkTheme.COLOR_BG);
        p.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel fields = new JPanel(new GridLayout(3, 2, 10, 10));
        fields.setBackground(AdiTalkTheme.COLOR_PANEL);
        fields.setBorder(new CompoundBorder(
            new AdiTalkUIStyles.RoundedBorder(16, AdiTalkTheme.COLOR_BORDER),
            new EmptyBorder(16, 16, 16, 16)
        ));
        
        JTextField u = new JTextField();
        JPasswordField p1 = new JPasswordField();
        JPasswordField p2 = new JPasswordField();
        AdiTalkUIStyles.styleTextFieldPopup(u);
        AdiTalkUIStyles.stylePasswordFieldPopup(p1);
        AdiTalkUIStyles.stylePasswordFieldPopup(p2);
        
        JLabel l1 = createLabel("Nom d'utilisateur:"), l2 = createLabel("Mot de passe:"), l3 = createLabel("Confirmer mot de passe:");
        
        fields.add(l1);
        fields.add(u);
        fields.add(l2);
        fields.add(p1);
        fields.add(l3);
        fields.add(p2);
        p.add(fields, BorderLayout.CENTER);
        
        int res = JOptionPane.showConfirmDialog(parentFrame, p, "AdiTalk - Inscription", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return false;
        String user = u.getText().trim();
        char[] pass1 = p1.getPassword();
        char[] pass2 = p2.getPassword();
        if (user.isEmpty() || pass1.length == 0) {
            JOptionPane.showMessageDialog(parentFrame, "Nom et mot de passe requis.");
            return false;
        }
        if (!Arrays.equals(pass1, pass2)) {
            JOptionPane.showMessageDialog(parentFrame, "Les mots de passe ne correspondent pas.");
            return false;
        }
        synchronized (AdiTalkAuthManager.class) {
            if (AdiTalkAuthManager.localUserExists(user)) {
                JOptionPane.showMessageDialog(parentFrame, "Nom déjà utilisé localement.");
                return false;
            }
            try {
                AdiTalkAuthManager.saveLocalUser(user, pass1);
                return true;
            } catch (java.io.IOException ex) {
                JOptionPane.showMessageDialog(parentFrame, "Erreur lors de l'enregistrement local: " + ex.getMessage());
                return false;
            }
        }
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(AdiTalkTheme.COLOR_TEXT_MUTED);
        label.setFont(AdiTalkTheme.UI_FONT);
        return label;
    }
}

