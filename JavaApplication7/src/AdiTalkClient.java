import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class AdiTalkClient {
    private BufferedReader in;
    private PrintWriter out;
    private Socket socket;

    private JFrame frame = new JFrame("AdiTalk");
    private JTextArea chatArea = new JTextArea();
    private JTextField searchField = new JTextField();
    private JTextField messageField = new JTextField();
    private JComboBox<String> communicationTypeCombo = new JComboBox<>(new String[]{"Message privé", "Broadcast", "Multicast", "Groupe"});
    private DefaultListModel<String> discussionModel = new DefaultListModel<>();
    private JList<String> discussionList = new JList<>(discussionModel);
    private AdiTalkMessageHandler messageHandler = new AdiTalkMessageHandler();
    private AdiTalkGroupManager groupManager;
    private String username = "";
    private String currentTarget = "";
    private Set<String> unreadTargets = new HashSet<>();
    private JLabel profileLabel;

    public AdiTalkClient(String serverAddress) throws IOException {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("OptionPane.background", AdiTalkTheme.COLOR_PANEL);
        UIManager.put("Panel.background", AdiTalkTheme.COLOR_PANEL);
        UIManager.put("OptionPane.messageForeground", AdiTalkTheme.COLOR_TEXT_DARK);
        UIManager.put("OptionPane.messageFont", new Font("SansSerif", Font.PLAIN, 13));
        Font uiFont = AdiTalkTheme.UI_FONT;
        UIManager.put("Label.font", uiFont);
        UIManager.put("Button.font", uiFont);
        UIManager.put("TextField.font", uiFont);
        UIManager.put("TextArea.font", uiFont);

        socket = new Socket(serverAddress, 1234);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
        groupManager = new AdiTalkGroupManager(discussionModel, username, out, frame);

        setupUI();
        
        username = new AdiTalkAuthDialog(frame).showLoginDialog();
        if (username == null) {
            try { socket.close(); } catch (IOException ignored) {}
            return;
        }
        groupManager = new AdiTalkGroupManager(discussionModel, username, out, frame);
        out.println(username);
        
        if (profileLabel != null) {
            profileLabel.setText(username);
        }

        frame.setVisible(true);
        startMessageReceiver();
    }

    private void setupUI() {
        chatArea.setEditable(false);
        chatArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        chatArea.setForeground(AdiTalkTheme.COLOR_TEXT_DARK);
        chatArea.setBackground(AdiTalkTheme.COLOR_PANEL);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setMargin(new Insets(12, 14, 12, 14));
        
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchField.setToolTipText("Rechercher vos amis en ligne");
        AdiTalkUIStyles.styleTextField(searchField);
        
        messageField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        messageField.setToolTipText("Entrée → envoyer un message");
        AdiTalkUIStyles.styleTextField(messageField);
        
        communicationTypeCombo.setFont(AdiTalkTheme.UI_FONT);
        communicationTypeCombo.setBackground(AdiTalkTheme.COLOR_PANEL);
        communicationTypeCombo.setForeground(AdiTalkTheme.COLOR_TEXT_DARK);
        communicationTypeCombo.setBorder(new CompoundBorder(
            new AdiTalkUIStyles.RoundedBorder(12, AdiTalkTheme.COLOR_BORDER),
            new EmptyBorder(6, 12, 6, 12)
        ));
        
        discussionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        discussionList.setFixedCellHeight(28);
        discussionList.setBackground(AdiTalkTheme.COLOR_PANEL);
        discussionList.setForeground(AdiTalkTheme.COLOR_TEXT_DARK);
        discussionList.setBorder(new EmptyBorder(0, 0, 0, 0));
        discussionList.setCellRenderer(new AdiTalkListRenderer(unreadTargets));

        discussionList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = discussionList.getSelectedValue();
                if (selected != null && !selected.isEmpty()) {
                    currentTarget = selected;
                    showHistory(currentTarget);
                }
            }
        });

        JButton searchBtn = AdiTalkButtonFactory.createPrimaryButton("Rechercher");
        JButton groupBtn = AdiTalkButtonFactory.createPrimaryButton("Groupes");

        searchBtn.addActionListener(e -> performSearch());
        searchField.addActionListener(e -> performSearch());
        groupBtn.addActionListener(e -> groupManager.openGroupMenu());
        messageField.addActionListener(e -> sendMessage());

        profileLabel = new JLabel("Utilisateur");
        profileLabel.setFont(AdiTalkTheme.UI_FONT.deriveFont(Font.BOLD, 18f));
        profileLabel.setForeground(AdiTalkTheme.COLOR_TEXT_DARK);
        JLabel statusLabel = new JLabel("En ligne");
        statusLabel.setFont(AdiTalkTheme.UI_FONT);
        statusLabel.setForeground(AdiTalkTheme.COLOR_TEXT_MUTED);

        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setBackground(AdiTalkTheme.COLOR_BG);
        topContainer.setBorder(new EmptyBorder(12, 16, 6, 16));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BorderLayout(16, 0));
        headerPanel.setBackground(AdiTalkTheme.COLOR_PANEL_ALT);
        headerPanel.setBorder(new CompoundBorder(
            new AdiTalkUIStyles.RoundedBorder(16, AdiTalkTheme.COLOR_BORDER),
            new EmptyBorder(18, 22, 18, 22)
        ));

        JPanel identityPanel = new JPanel();
        identityPanel.setOpaque(false);
        identityPanel.setLayout(new BoxLayout(identityPanel, BoxLayout.Y_AXIS));
        JLabel avatar = createAvatar("💬");
        avatar.setAlignmentX(Component.LEFT_ALIGNMENT);
        profileLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        identityPanel.add(avatar);
        identityPanel.add(Box.createVerticalStrut(6));
        identityPanel.add(profileLabel);
        identityPanel.add(statusLabel);

        JPanel headerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerButtons.setOpaque(false);
        headerButtons.add(groupBtn);

        JPanel searchWrapper = new JPanel(new BorderLayout(8, 0));
        searchWrapper.setBackground(AdiTalkTheme.COLOR_PANEL);
        searchWrapper.setBorder(new CompoundBorder(
            new AdiTalkUIStyles.RoundedBorder(12, AdiTalkTheme.COLOR_BORDER),
            new EmptyBorder(6, 10, 6, 10)
        ));
        searchWrapper.setPreferredSize(new Dimension(250, 36));
        searchWrapper.setMaximumSize(new Dimension(250, 36));
        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("SansSerif", Font.PLAIN, 16));
        searchIcon.setForeground(AdiTalkTheme.COLOR_ACCENT);
        searchWrapper.add(searchIcon, BorderLayout.WEST);

        searchField.setOpaque(true);
        searchField.setBackground(AdiTalkTheme.COLOR_PANEL);
        searchField.setPreferredSize(new Dimension(0, 36));
        searchField.setBorder(new EmptyBorder(0, 6, 0, 6));

        final String SEARCH_PLACEHOLDER = "Rechercher...";
        searchField.setText(SEARCH_PLACEHOLDER);
        searchField.setForeground(AdiTalkTheme.COLOR_TEXT_MUTED);

        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (searchField.getText().equals(SEARCH_PLACEHOLDER)) {
                    searchField.setText("");
                    searchField.setForeground(AdiTalkTheme.COLOR_TEXT_DARK);
                }
                searchWrapper.setBorder(new CompoundBorder(new AdiTalkUIStyles.RoundedBorder(12, AdiTalkTheme.COLOR_ACCENT), new EmptyBorder(6, 10, 6, 10)));
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (searchField.getText().trim().isEmpty()) {
                    searchField.setText(SEARCH_PLACEHOLDER);
                    searchField.setForeground(AdiTalkTheme.COLOR_TEXT_MUTED);
                }
                searchWrapper.setBorder(new CompoundBorder(new AdiTalkUIStyles.RoundedBorder(12, AdiTalkTheme.COLOR_BORDER), new EmptyBorder(6, 10, 6, 10)));
            }
        });

        searchWrapper.add(searchField, BorderLayout.CENTER);

        headerPanel.add(identityPanel, BorderLayout.WEST);
        headerPanel.add(searchWrapper, BorderLayout.CENTER);
        headerPanel.add(headerButtons, BorderLayout.EAST);

        topContainer.add(headerPanel);
        frame.add(topContainer, BorderLayout.NORTH);

        JScrollPane discussionScroll = new JScrollPane(discussionList);
        discussionScroll.setPreferredSize(new Dimension(260, 0));
        discussionScroll.setBorder(new CompoundBorder(
                new AdiTalkUIStyles.RoundedBorder(24, AdiTalkTheme.COLOR_BORDER),
                new EmptyBorder(8, 4, 8, 4)
        ));
        discussionScroll.setBackground(AdiTalkTheme.COLOR_PANEL);
        discussionScroll.getViewport().setBackground(AdiTalkTheme.COLOR_PANEL);
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBackground(AdiTalkTheme.COLOR_BG);
        listPanel.setBorder(new EmptyBorder(0, 16, 16, 12));
        JPanel listHeader = new JPanel(new BorderLayout());
        listHeader.setOpaque(false);
        listHeader.setBorder(new EmptyBorder(0, 0, 12, 0));
        JLabel listTitle = new JLabel("Conversations");
        listTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        listTitle.setForeground(AdiTalkTheme.COLOR_TEXT_DARK);
        listHeader.add(listTitle, BorderLayout.WEST);
        listPanel.add(listHeader, BorderLayout.NORTH);
        listPanel.add(discussionScroll, BorderLayout.CENTER);
        frame.add(listPanel, BorderLayout.WEST);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(16, 0, 16, 16));
        JScrollPane chatScroll = new JScrollPane(chatArea);
        chatScroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        chatScroll.getViewport().setBackground(AdiTalkTheme.COLOR_PANEL);
        JPanel chatCard = new JPanel(new BorderLayout());
        chatCard.setBackground(AdiTalkTheme.COLOR_PANEL);
        chatCard.setBorder(new CompoundBorder(
            new AdiTalkUIStyles.RoundedBorder(20, AdiTalkTheme.COLOR_BORDER),
            new EmptyBorder(12, 12, 12, 12)
        ));
        chatCard.add(chatScroll, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 0));
        bottomPanel.setOpaque(true);
        bottomPanel.setBackground(AdiTalkTheme.COLOR_PANEL);
        bottomPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        
        JPanel messageInputPanel = new JPanel(new BorderLayout(8, 0));
        messageInputPanel.setOpaque(false);
        messageInputPanel.add(communicationTypeCombo, BorderLayout.WEST);
        messageField.setPreferredSize(new Dimension(0, 44));
        messageField.setBorder(new CompoundBorder(
            new AdiTalkUIStyles.RoundedBorder(22, AdiTalkTheme.COLOR_BORDER),
            new EmptyBorder(8, 12, 8, 12)
        ));
        messageField.setBackground(AdiTalkTheme.COLOR_PANEL);
        messageField.setForeground(AdiTalkTheme.COLOR_TEXT_DARK);
        messageInputPanel.add(messageField, BorderLayout.CENTER);
        
        JButton sendBtn = AdiTalkButtonFactory.createPrimaryButton("Envoi");
        sendBtn.setPreferredSize(new Dimension(100, 44));
        sendBtn.addActionListener(e -> sendMessage());
        messageInputPanel.add(sendBtn, BorderLayout.EAST);
        
        bottomPanel.add(messageInputPanel, BorderLayout.CENTER);
        chatCard.add(bottomPanel, BorderLayout.SOUTH);
        centerPanel.add(chatCard, BorderLayout.CENTER);
        frame.add(centerPanel, BorderLayout.CENTER);

        frame.getContentPane().setBackground(AdiTalkTheme.COLOR_BG);
        frame.setBackground(AdiTalkTheme.COLOR_BG);
        frame.setSize(950, 580);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    if (out != null) out.close();
                    if (in != null) in.close();
                    if (socket != null && !socket.isClosed()) socket.close();
                } catch (IOException ignored) {}
            }
        });
    }

    private JLabel createAvatar(String text) {
        JLabel a = new JLabel(text, SwingConstants.CENTER);
        a.setOpaque(true);
        a.setPreferredSize(new Dimension(48, 48));
        a.setFont(AdiTalkTheme.UI_FONT.deriveFont(Font.PLAIN, 22f));
        a.setForeground(Color.WHITE);
        a.setBackground(AdiTalkTheme.COLOR_ACCENT);
        a.setBorder(new CompoundBorder(new AdiTalkUIStyles.RoundedBorder(48, new Color(0,0,0,30)), new EmptyBorder(6,6,6,6)));
        return a;
    }

    private void startMessageReceiver() {
        new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    if (line.equals("REFUSED")) {
                        JOptionPane.showMessageDialog(frame, "Nom déjà utilisé. Veuillez réessayer.");
                        System.exit(0);
                    } else if (line.startsWith("LIST:")) {
                        updateDiscussions(line.substring(5));
                    } else if (line.startsWith("GROUPSYNC:")) {
                        groupManager.processGroupSync(line.substring(10));
                    } else {
                        String source = messageHandler.detectSource(line);
                        messageHandler.addToHistory(source, line);
                        if (source.equals(currentTarget)) {
                            chatArea.append(messageHandler.formatMessage(line) + "\n");
                        } else {
                            highlightDiscussion(source);
                        }
                    }
                }
            } catch (IOException e) {
                chatArea.append("❌ Connexion perdue.\n");
            }
        }).start();
    }

    private void sendMessage() {
        String msg = messageField.getText().trim();
        if (msg.isEmpty()) return;
        String commType = (String) communicationTypeCombo.getSelectedItem();
        messageField.setText("");
        if (("Message privé".equals(commType) || ("Groupe".equals(commType) && currentTarget != null && currentTarget.startsWith("Groupe:"))) && currentTarget != null && !currentTarget.isEmpty()) {
            sendPrivateMessage(msg);
            showHistory(currentTarget);
        } else if ("Broadcast".equals(commType)) {
            sendBroadcastAsPrivateMessages(msg);
        } else if ("Multicast".equals(commType)) {
            performMulticast(msg);
        }
    }
    
    private void sendPrivateMessage(String msg) {
        if (currentTarget.startsWith("Groupe:")) {
            out.println("GRPMSG:" + currentTarget.substring(7) + ":" + msg);
        } else {
            out.println("@" + currentTarget + ":" + msg);
        }
        messageHandler.addToHistory(currentTarget, "Moi: " + msg);
    }


    private void performMulticast(String message) {
        if (message == null || message.trim().isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Le message ne peut pas être vide.");
            return;
        }
        List<String> online = getOnlineUsers();
        if (online.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Aucun utilisateur en ligne.");
            return;
        }
        JCheckBox[] boxes = online.stream().map(JCheckBox::new).toArray(JCheckBox[]::new);
        JPanel selectionPanel = new JPanel();
        selectionPanel.setLayout(new BoxLayout(selectionPanel, BoxLayout.Y_AXIS));
        selectionPanel.setBackground(AdiTalkTheme.COLOR_PANEL);
        selectionPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        JLabel selectionLabel = new JLabel("Sélectionnez les destinataires:");
        selectionLabel.setForeground(AdiTalkTheme.COLOR_TEXT_MUTED);
        selectionLabel.setFont(AdiTalkTheme.UI_FONT);
        selectionPanel.add(selectionLabel);
        for (JCheckBox cb : boxes) {
            cb.setBackground(AdiTalkTheme.COLOR_PANEL);
            cb.setForeground(AdiTalkTheme.COLOR_TEXT_DARK);
            cb.setFocusPainted(false);
            cb.setAlignmentX(Component.LEFT_ALIGNMENT);
            selectionPanel.add(cb);
        }

        JScrollPane sp = new JScrollPane(selectionPanel);
        sp.setPreferredSize(new Dimension(300, 200));
        sp.getViewport().setBackground(AdiTalkTheme.COLOR_PANEL);
        sp.setBorder(new CompoundBorder(new AdiTalkUIStyles.RoundedBorder(20, AdiTalkTheme.COLOR_BORDER), new EmptyBorder(6, 6, 6, 6)));
        if (JOptionPane.showConfirmDialog(frame, sp, "Multicast - Sélection des destinataires", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        List<String> recipients = Arrays.stream(boxes).filter(JCheckBox::isSelected).map(JCheckBox::getText).collect(Collectors.toList());
        if (recipients.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Veuillez sélectionner au moins un destinataire.");
            return;
        }
        sendMulticastAsPrivateMessages(recipients, message);
    }


    private List<String> getOnlineUsers() {
        List<String> online = new ArrayList<>();
        for (int i = 0; i < discussionModel.getSize(); i++) {
            String it = discussionModel.getElementAt(i);
            if (!it.startsWith("Groupe:") && !it.equals("Broadcast") && 
                !it.startsWith("Multicast:") && !it.equals(username)) {
                online.add(it);
            }
        }
        return online;
    }
    
    private void sendBroadcastAsPrivateMessages(String message) {
        List<String> recipients = getOnlineUsers();
        if (recipients.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Aucun destinataire disponible.");
            return;
        }
        sendToRecipients(recipients, message);
        JOptionPane.showMessageDialog(frame, "Message broadcast envoyé à " + recipients.size() + " utilisateur(s).");
    }

    private void sendMulticastAsPrivateMessages(List<String> recipients, String message) {
        sendToRecipients(recipients, message);
        JOptionPane.showMessageDialog(frame, "Message multicast envoyé à " + recipients.size() + " utilisateur(s).");
    }
    
    private void sendToRecipients(List<String> recipients, String message) {
        recipients.forEach(r -> {
            out.println("@" + r + ":" + message);
            messageHandler.addToHistory(r, "Moi: " + message);
        });
    }

    private void performSearch() {
        String input = searchField.getText().trim();
        if ("Rechercher...".equals(input)) input = "";
        discussionList.clearSelection();
        if (input.isEmpty()) {
            for (int i = 0; i < discussionModel.getSize(); i++) {
                String item = discussionModel.getElementAt(i);
                if (!item.startsWith("Groupe:") && !item.equals("Broadcast") && !item.startsWith("Multicast:")) {
                    discussionList.addSelectionInterval(i, i);
                }
            }
            return;
        }
        String[] tokens = Arrays.stream(input.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toArray(String[]::new);
        boolean found = false;
        for (int i = 0; i < discussionModel.getSize(); i++) {
            String item = discussionModel.getElementAt(i);
            if (item.startsWith("Groupe:") || item.equals("Broadcast") || item.startsWith("Multicast:")) continue;
            String candidate = item.toLowerCase(Locale.ROOT);
            for (String token : tokens) {
                if (candidate.contains(token.toLowerCase(Locale.ROOT))) {
                    discussionList.addSelectionInterval(i, i);
                    found = true;
                    break;
                }
            }
        }
        if (!found) {
            JOptionPane.showMessageDialog(frame, "Aucun résultat pour « " + input + " ».");
        } else {
            searchField.setText("");
            searchField.requestFocus();
        }
    }

    private void updateDiscussions(String list) {
        SwingUtilities.invokeLater(() -> {
            Arrays.stream(list.split(",")).filter(name -> !name.equals(username) && !discussionModel.contains(name)).forEach(discussionModel::addElement);
        });
    }

    private void showHistory(String target) {
        chatArea.setText("");
        messageHandler.getHistory(target).forEach(m -> chatArea.append(messageHandler.formatMessage(m) + "\n"));
        messageHandler.markAsRead(target);
        unreadTargets.remove(target);
        discussionList.repaint();
    }

    private void highlightDiscussion(String target) {
        if (target == null || target.isBlank()) return;
        messageHandler.markAsUnread(target);
        unreadTargets.add(target);
        discussionList.repaint();
    }

    public static void main(String[] args) throws Exception {
        new AdiTalkClient("127.0.0.1");
    }
}


