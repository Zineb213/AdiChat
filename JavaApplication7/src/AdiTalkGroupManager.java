import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class AdiTalkGroupManager {
    private final Map<String, Set<String>> groupMembers = new HashMap<>();
    private final DefaultListModel<String> discussionModel;
    private final String username;
    private final java.io.PrintWriter out;
    private final javax.swing.JFrame frame;
    
    public AdiTalkGroupManager(DefaultListModel<String> model, String user, java.io.PrintWriter output, javax.swing.JFrame parent) {
        this.discussionModel = model;
        this.username = user;
        this.out = output;
        this.frame = parent;
    }
    
    public void processGroupSync(String payload) {
        String groupName;
        Set<String> members = new HashSet<>();
        boolean membershipProvided = payload.contains(":");
        if (membershipProvided) {
            String[] parts = payload.split(":", 2);
            groupName = parts[0];
            if (parts.length > 1 && !parts[1].isBlank()) {
                for (String token : parts[1].split(",")) {
                    String trimmed = token.trim();
                    if (!trimmed.isEmpty()) members.add(trimmed);
                }
            }
        } else {
            groupName = payload.trim();
            if (groupName.isEmpty()) return;
            Set<String> knownMembers = groupMembers.get(groupName);
            if (knownMembers != null && !knownMembers.isEmpty()) {
                members.addAll(knownMembers);
            } else {
                members.add(username);
            }
        }
        if (!membershipProvided && members.isEmpty()) members.add(username);
        applyGroupMembershipLocally(groupName, members);
    }
    
    public void applyGroupMembershipLocally(String groupName, Set<String> members) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            groupMembers.put(groupName, new HashSet<>(members));
            String key = "Groupe:" + groupName;
            boolean containsUser = members.contains(username);
            boolean alreadyPresent = discussionModel.contains(key);
            if (containsUser && !alreadyPresent) {
                discussionModel.addElement(key);
            } else if (!containsUser && alreadyPresent) {
                removeDiscussion(key);
            }
        });
    }
    
    private void removeDiscussion(String key) {
        int index = discussionModel.indexOf(key);
        if (index >= 0) {
            discussionModel.remove(index);
        }
    }
    
    public void openGroupMenu() {
        String[] options = {"Créer un groupe", "Gérer un groupe", "Annuler"};
        int choice = JOptionPane.showOptionDialog(frame,
                "Que souhaitez-vous faire ?",
                "Groupes",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]);
        if (choice == 0) {
            createGroup();
        } else if (choice == 1) {
            manageExistingGroup();
        }
    }
    
    private void createGroup() {
        List<String> contacts = getContactsForGroupActions();
        if (contacts.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Aucun contact disponible pour créer un groupe.");
            return;
        }

        List<JCheckBox> boxes = contacts.stream().map(name -> {
            JCheckBox box = new JCheckBox(name);
            styleCheckbox(box);
            if (name.equals(username)) {
                box.setSelected(true);
                box.setEnabled(false);
            }
            return box;
        }).collect(Collectors.toList());

        JTextField groupNameField = new JTextField();
        AdiTalkUIStyles.styleTextFieldPopup(groupNameField);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(AdiTalkTheme.COLOR_PANEL);
        panel.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel groupLabel = new JLabel("Nom du groupe :");
        groupLabel.setForeground(AdiTalkTheme.COLOR_TEXT_MUTED);
        panel.add(groupLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(groupNameField);
        panel.add(Box.createVerticalStrut(12));
        JLabel infoLabel = new JLabel("Sélectionnez les membres :");
        infoLabel.setForeground(AdiTalkTheme.COLOR_TEXT_MUTED);
        panel.add(infoLabel);
        panel.add(Box.createVerticalStrut(6));

        JPanel checkboxPanel = new JPanel();
        checkboxPanel.setLayout(new BoxLayout(checkboxPanel, BoxLayout.Y_AXIS));
        checkboxPanel.setBackground(AdiTalkTheme.COLOR_PANEL);
        for (JCheckBox box : boxes) {
            box.setAlignmentX(Component.LEFT_ALIGNMENT);
            checkboxPanel.add(box);
        }
        JScrollPane scroll = new JScrollPane(checkboxPanel);
        scroll.setPreferredSize(new Dimension(320, 200));
        scroll.getViewport().setBackground(AdiTalkTheme.COLOR_PANEL);
        scroll.setBorder(new CompoundBorder(
                new AdiTalkUIStyles.RoundedBorder(18, AdiTalkTheme.COLOR_BORDER),
                new EmptyBorder(8, 8, 8, 8)
        ));
        panel.add(scroll);

        int result = JOptionPane.showConfirmDialog(frame, panel, "Créer un groupe", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String groupName = groupNameField.getText().trim();
            List<String> members = boxes.stream().filter(JCheckBox::isSelected).map(JCheckBox::getText).collect(Collectors.toList());
            if (!members.contains(username)) members.add(username);
            members.removeIf(String::isBlank);
            if (!groupName.isEmpty() && !members.isEmpty()) {
                out.println("GROUP:" + groupName + ":" + String.join(",", members));
                applyGroupMembershipLocally(groupName, new HashSet<>(members));
            } else {
                JOptionPane.showMessageDialog(frame, "Veuillez saisir un nom et sélectionner des membres.");
            }
        }
    }
    
    private void manageExistingGroup() {
        List<String> userGroups = groupMembers.entrySet().stream().filter(e -> e.getValue().contains(username)).map(Map.Entry::getKey).sorted().collect(Collectors.toList());
        if (userGroups.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Vous n'êtes membre d'aucun groupe à modifier.");
            return;
        }
        String selection = (String) JOptionPane.showInputDialog(frame, "Choisissez un groupe à modifier :", "Gérer un groupe", JOptionPane.PLAIN_MESSAGE, null, userGroups.toArray(), userGroups.get(0));
        if (selection == null || selection.isBlank()) return;
        editGroupMembers(selection);
    }
    
    private void editGroupMembers(String groupName) {
        Set<String> currentMembers = new HashSet<>(groupMembers.getOrDefault(groupName, new HashSet<>()));
        currentMembers.add(username);
        List<String> contacts = getContactsForGroupActions();
        if (contacts.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Aucun contact disponible.");
            return;
        }

        List<JCheckBox> checkBoxes = contacts.stream().map(contact -> {
            JCheckBox box = new JCheckBox(contact);
            styleCheckbox(box);
            box.setSelected(currentMembers.contains(contact));
            if (contact.equals(username)) {
                box.setSelected(true);
                box.setEnabled(false);
            }
            return box;
        }).collect(Collectors.toList());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(AdiTalkTheme.COLOR_PANEL);
        panel.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel label = new JLabel("Membres du groupe « " + groupName + " » :");
        label.setForeground(AdiTalkTheme.COLOR_TEXT_MUTED);
        panel.add(label);
        panel.add(Box.createVerticalStrut(8));
        JPanel checkboxPanel = new JPanel();
        checkboxPanel.setLayout(new BoxLayout(checkboxPanel, BoxLayout.Y_AXIS));
        checkboxPanel.setBackground(AdiTalkTheme.COLOR_PANEL);
        for (JCheckBox box : checkBoxes) {
            box.setAlignmentX(Component.LEFT_ALIGNMENT);
            checkboxPanel.add(box);
        }
        JScrollPane scroll = new JScrollPane(checkboxPanel);
        scroll.setPreferredSize(new Dimension(320, 220));
        scroll.getViewport().setBackground(AdiTalkTheme.COLOR_PANEL);
        scroll.setBorder(new CompoundBorder(
                new AdiTalkUIStyles.RoundedBorder(18, AdiTalkTheme.COLOR_BORDER),
                new EmptyBorder(8, 8, 8, 8)
        ));
        panel.add(scroll);

        int result = JOptionPane.showConfirmDialog(frame, panel, "Modifier le groupe", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        Set<String> desiredMembers = checkBoxes.stream().filter(JCheckBox::isSelected).map(JCheckBox::getText).collect(Collectors.toSet());
        desiredMembers.add(username);
        if (desiredMembers.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Un groupe doit contenir au moins un membre.");
            return;
        }

        List<String> toAdd = desiredMembers.stream().filter(m -> !currentMembers.contains(m)).collect(Collectors.toList());
        List<String> toRemove = currentMembers.stream().filter(m -> !desiredMembers.contains(m)).collect(Collectors.toList());

        if (toAdd.isEmpty() && toRemove.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Aucun changement à appliquer.");
            return;
        }

        if (!toAdd.isEmpty()) {
            out.println("GROUP_UPDATE:" + groupName + ":ADD:" + String.join(",", toAdd));
        }
        if (!toRemove.isEmpty()) {
            out.println("GROUP_UPDATE:" + groupName + ":REMOVE:" + String.join(",", toRemove));
        }

        Set<String> updatedMembers = new HashSet<>(currentMembers);
        updatedMembers.addAll(toAdd);
        updatedMembers.removeAll(toRemove);
        applyGroupMembershipLocally(groupName, updatedMembers);
    }
    
    private List<String> getContactsForGroupActions() {
        List<String> contacts = new ArrayList<>();
        for (int i = 0; i < discussionModel.getSize(); i++) {
            String entry = discussionModel.getElementAt(i);
            if (!entry.startsWith("Groupe:") && !entry.equals("Broadcast") && !entry.startsWith("Multicast:")) contacts.add(entry);
        }
        if (!contacts.contains(username)) contacts.add(username);
        return contacts;
    }
    
    private void styleCheckbox(AbstractButton box) {
        box.setBackground(AdiTalkTheme.COLOR_PANEL);
        box.setForeground(AdiTalkTheme.COLOR_TEXT_DARK);
        box.setFocusPainted(false);
        box.setOpaque(false);
    }
}

