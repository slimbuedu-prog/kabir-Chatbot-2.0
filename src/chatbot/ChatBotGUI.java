package chatbot;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ChatBotGUI extends JFrame {
    private ChatPanel chatPanel;
    private JPasswordField apiKeyField;
    private boolean isLoading = false;
    private JLabel statusLabel;
    private JPanel historyListPanel;
    private JLabel headerChatTitle;
    private JPanel sidebar;
    private JPanel rightArea;
    private JButton openSidebarHeaderBtn;

    private List<ConversationStore.Conversation> conversations = new ArrayList<>();
    private ConversationStore.Conversation currentConversation;
    private final StringBuilder chatHtml = new StringBuilder();

    private boolean darkMode = false;
    private String customInstructions = "";
    private String memory = "";

    private static final String SETTINGS_FILE = "kabir_settings.dat";

    public ChatBotGUI() {
        loadSettings();
        initializeUI();
        setupListeners();

        conversations = ConversationStore.loadAll();
        if (conversations.isEmpty()) {
            startNewConversation();
        } else {
            currentConversation = conversations.get(conversations.size() - 1);
            renderConversation(currentConversation);
        }
        updateSidebarRecent();
    }

    private void loadSettings() {
        File f = new File(SETTINGS_FILE);
        if (!f.exists()) {
            apiKeyField = new JPasswordField("", 20);
            return;
        }
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("KEY|")) apiKeyField = new JPasswordField(line.substring(4));
                else if (line.startsWith("INSTR|")) customInstructions = line.substring(6);
                else if (line.startsWith("MEM|")) memory = line.substring(4);
                else if (line.startsWith("DARK|")) darkMode = "1".equals(line.substring(5));
            }
        } catch (Exception ignored) {}
        if (apiKeyField == null) apiKeyField = new JPasswordField("", 20);
    }

    private void saveSettings() {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(SETTINGS_FILE), StandardCharsets.UTF_8))) {
            bw.write("KEY|" + new String(apiKeyField.getPassword()));
            bw.newLine();
            bw.write("INSTR|" + customInstructions);
            bw.newLine();
            bw.write("MEM|" + memory);
            bw.newLine();
            bw.write("DARK|" + (darkMode ? "1" : "0"));
        } catch (Exception ignored) {}
    }

    private void initializeUI() {
        setTitle("Kabir AI - Assistant");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 760);
        setLocationRelativeTo(null);
        setBackground(Color.WHITE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // ================= SIDEBAR =================
        sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(280, 0));
        sidebar.setBackground(new Color(250, 250, 250));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(229, 231, 235)));

        JPanel brandBar = new JPanel(new BorderLayout(8, 0));
        brandBar.setBackground(new Color(250, 250, 250));
        brandBar.setBorder(BorderFactory.createEmptyBorder(16, 14, 10, 10));

        JPanel brandLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        brandLeft.setBackground(new Color(250, 250, 250));
        ChatBotLogo logoIcon = new ChatBotLogo(34);
        JLabel brandTitle = new JLabel("Kabir AI");
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brandTitle.setForeground(new Color(15, 86, 145));
        brandLeft.add(logoIcon);
        brandLeft.add(brandTitle);

        JPanel brandRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        brandRight.setBackground(new Color(250, 250, 250));

        JButton searchBtn = iconButton(Icons.search(20, new Color(107, 114, 128)), "Search chats");
        searchBtn.addActionListener(e -> searchChats());

        JButton collapseBtn = iconButton(Icons.sidebar(20, new Color(107, 114, 128)), "Hide sidebar");
        collapseBtn.addActionListener(e -> toggleSidebar());

        brandRight.add(searchBtn);
        brandRight.add(collapseBtn);

        brandBar.add(brandLeft, BorderLayout.WEST);
        brandBar.add(brandRight, BorderLayout.EAST);

        JPanel newChatWrapper = new JPanel(new BorderLayout());
        newChatWrapper.setBackground(new Color(250, 250, 250));
        newChatWrapper.setBorder(BorderFactory.createEmptyBorder(6, 12, 14, 12));

        JButton newChatBtn = new JButton("  New chat", Icons.newChat(18, new Color(17, 24, 39)));
        newChatBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        newChatBtn.setForeground(new Color(17, 24, 39));
        newChatBtn.setBackground(Color.WHITE);
        newChatBtn.setOpaque(true);
        newChatBtn.setFocusPainted(false);
        newChatBtn.setIconTextGap(8);
        newChatBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        newChatBtn.setPreferredSize(new Dimension(0, 42));
        newChatBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        newChatBtn.addActionListener(e -> startNewConversation());
        newChatWrapper.add(newChatBtn, BorderLayout.CENTER);

        JPanel sidebarTop = new JPanel(new BorderLayout());
        sidebarTop.setBackground(new Color(250, 250, 250));
        sidebarTop.add(brandBar, BorderLayout.NORTH);
        sidebarTop.add(newChatWrapper, BorderLayout.SOUTH);

        historyListPanel = new JPanel();
        historyListPanel.setLayout(new BoxLayout(historyListPanel, BoxLayout.Y_AXIS));
        historyListPanel.setBackground(new Color(250, 250, 250));
        historyListPanel.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));

        JScrollPane recentScroll = new JScrollPane(historyListPanel);
        recentScroll.setBorder(BorderFactory.createEmptyBorder());
        recentScroll.getViewport().setBackground(new Color(250, 250, 250));
        recentScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JLabel savedNote = new JLabel("Conversations are saved automatically");
        savedNote.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        savedNote.setForeground(new Color(156, 163, 175));
        savedNote.setBorder(BorderFactory.createEmptyBorder(8, 14, 12, 14));

        sidebar.add(sidebarTop, BorderLayout.NORTH);
        sidebar.add(recentScroll, BorderLayout.CENTER);
        sidebar.add(savedNote, BorderLayout.SOUTH);
        mainPanel.add(sidebar, BorderLayout.WEST);

        // ================= RIGHT MAIN AREA =================
        rightArea = new JPanel(new BorderLayout());
        rightArea.setBackground(new Color(249, 250, 251));

        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(Color.WHITE);
        topHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 231, 235)),
                BorderFactory.createEmptyBorder(8, 14, 8, 20)));

        JPanel headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        headerLeft.setBackground(Color.WHITE);

        openSidebarHeaderBtn = iconButton(Icons.sidebar(20, new Color(55, 65, 81)), "Open sidebar");
        openSidebarHeaderBtn.setVisible(false); // only visible when sidebar is closed
        openSidebarHeaderBtn.addActionListener(e -> toggleSidebar());

        headerChatTitle = new JLabel("New chat");
        headerChatTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        headerChatTitle.setForeground(new Color(17, 24, 39));

        headerLeft.add(openSidebarHeaderBtn);
        headerLeft.add(headerChatTitle);
        topHeader.add(headerLeft, BorderLayout.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        headerRight.setBackground(Color.WHITE);

        JButton exportBtn = makeHeaderButton("Export", "Export chat");
        exportBtn.addActionListener(e -> exportChat());

        JButton deleteBtn = makeHeaderButton("Delete Chat", "Delete current conversation");
        deleteBtn.setForeground(new Color(220, 38, 38));
        deleteBtn.addActionListener(e -> {
            if (currentConversation == null) {
                JOptionPane.showMessageDialog(this, "No chat selected to delete.");
                return;
            }
            deleteConversation(currentConversation);
        });

        JButton themeBtn = makeHeaderButton(darkMode ? "Light" : "Dark", "Toggle theme");
        themeBtn.addActionListener(e -> {
            toggleTheme();
            themeBtn.setText(darkMode ? "Light" : "Dark");
        });

        JButton settingsBtn = makeHeaderButton("Settings", "API Key, Instructions, Memory");
        settingsBtn.addActionListener(e -> openSettings());

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(new Color(16, 185, 129));

        headerRight.add(exportBtn);
        headerRight.add(deleteBtn);
        headerRight.add(themeBtn);
        headerRight.add(settingsBtn);
        headerRight.add(statusLabel);
        topHeader.add(headerRight, BorderLayout.EAST);

        rightArea.add(topHeader, BorderLayout.NORTH);

        chatPanel = new ChatPanel();
        rightArea.add(chatPanel, BorderLayout.CENTER);

        mainPanel.add(rightArea, BorderLayout.CENTER);
        add(mainPanel);

        chatPanel.getChatArea().setContentType("text/html");
        chatPanel.getChatArea().setEditable(false);
        resetChatHtml();
    }

    private JButton iconButton(Icon icon, String tooltip) {
        JButton b = new JButton(icon);
        b.setBackground(Color.WHITE);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setToolTipText(tooltip);
        b.setPreferredSize(new Dimension(30, 30));
        return b;
    }

    private JButton makeHeaderButton(String text, String tooltip) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        b.setForeground(new Color(107, 114, 128));
        b.setBackground(Color.WHITE);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setToolTipText(tooltip);
        return b;
    }

    private void toggleSidebar() {
        boolean visible = !sidebar.isVisible();
        sidebar.setVisible(visible);
        openSidebarHeaderBtn.setVisible(!visible);
        revalidate();
        repaint();
    }

    private void searchChats() {
        String query = JOptionPane.showInputDialog(this, "Search conversations by title or text:");
        if (query == null || query.trim().isEmpty()) {
            updateSidebarRecent();
            return;
        }
        String q = query.toLowerCase();
        historyListPanel.removeAll();

        List<ConversationStore.Conversation> matches = new ArrayList<>();
        for (int i = conversations.size() - 1; i >= 0; i--) {
            ConversationStore.Conversation c = conversations.get(i);
            if (c.messages.isEmpty()) continue;
            boolean hit = (c.title != null && c.title.toLowerCase().contains(q));
            if (!hit) {
                for (ChatMessage m : c.messages) {
                    if (m.getContent().toLowerCase().contains(q)) { hit = true; break; }
                }
            }
            if (hit) matches.add(c);
        }

        if (matches.isEmpty()) {
            JLabel none = new JLabel("No matching chats");
            none.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            none.setForeground(new Color(156, 163, 175));
            none.setBorder(BorderFactory.createEmptyBorder(20, 8, 0, 0));
            historyListPanel.add(none);
        } else {
            for (ConversationStore.Conversation c : matches) {
                historyListPanel.add(buildHistoryRow(c));
                historyListPanel.add(Box.createVerticalStrut(4));
            }
        }
        historyListPanel.revalidate();
        historyListPanel.repaint();
    }

    private void resetChatHtml() {
        chatHtml.setLength(0);
        chatHtml.append("<html><body style='font-family:Segoe UI,Arial,sans-serif;font-size:12pt;")
                .append("margin:6px;background:")
                .append(darkMode ? "#0f172a;color:#e5e7eb;" : "#f9fafb;color:#111827;")
                .append("'>");
    }

    private void toggleTheme() {
        darkMode = !darkMode;
        saveSettings();
        resetChatHtml();
        if (currentConversation != null) renderConversation(currentConversation);
    }

    private void openSettings() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 8));
        panel.add(new JLabel("OpenRouter API Key:"));
        JPasswordField keyField = new JPasswordField(new String(apiKeyField.getPassword()), 30);
        panel.add(keyField);

        panel.add(new JLabel("Custom Instructions (how AI should behave):"));
        JTextField instrField = new JTextField(customInstructions, 30);
        panel.add(instrField);

        panel.add(new JLabel("Memory (remembered preferences):"));
        JTextField memField = new JTextField(memory, 30);
        panel.add(memField);

        int res = JOptionPane.showConfirmDialog(this, panel, "Kabir AI Settings",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            apiKeyField.setText(new String(keyField.getPassword()));
            customInstructions = instrField.getText().trim();
            memory = memField.getText().trim();
            saveSettings();
        }
    }

    private void startNewConversation() {
        currentConversation = new ConversationStore.Conversation(
                String.valueOf(System.currentTimeMillis()), "New chat");
        conversations.add(currentConversation);
        headerChatTitle.setText("New chat");
        resetChatHtml();
        chatPanel.getChatArea().setText(chatHtml.toString() + "</body></html>");
        addWelcomeMessage();
        updateSidebarRecent();
        ConversationStore.saveAll(conversations);
    }

    private void deleteConversation(ConversationStore.Conversation c) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this conversation?\n\"" + (c.title == null ? "Chat" : c.title) + "\"",
                "Delete Chat",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        conversations.remove(c);

        if (currentConversation == c) {
            if (!conversations.isEmpty()) {
                currentConversation = conversations.get(conversations.size() - 1);
                renderConversation(currentConversation);
            } else {
                currentConversation = null;
                startNewConversation();
            }
        }

        ConversationStore.saveAll(conversations);
        updateSidebarRecent();
    }

    private void renameConversation(ConversationStore.Conversation c) {
        String name = JOptionPane.showInputDialog(this, "Rename conversation:", c.title);
        if (name != null && !name.trim().isEmpty()) {
            c.title = name.trim();
            ConversationStore.saveAll(conversations);
            updateSidebarRecent();
            if (currentConversation == c) headerChatTitle.setText(c.title);
        }
    }

    private void renderConversation(ConversationStore.Conversation conv) {
        resetChatHtml();
        for (ChatMessage msg : conv.messages) {
            appendBubble(msg.getTimestamp(), msg.getContent(), msg.isUser());
        }
        chatPanel.getChatArea().setText(chatHtml.toString() + "</body></html>");
        chatPanel.getChatArea().setCaretPosition(chatPanel.getChatArea().getDocument().getLength());
        headerChatTitle.setText(conv.title == null ? "New chat" : conv.title);
    }

    private String dateGroupLabel(long createdAt) {
        LocalDate d = Instant.ofEpochMilli(createdAt).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate today = LocalDate.now();
        if (d.equals(today)) return "Today";
        if (d.equals(today.minusDays(1))) return "Yesterday";
        return "Earlier";
    }

    private JPanel buildHistoryRow(ConversationStore.Conversation c) {
        boolean selected = (currentConversation == c);
        String title = c.title == null || c.title.isBlank() ? "Chat" : c.title;
        if (title.length() > 24) title = title.substring(0, 24) + "...";

        Color rowBg = selected ? new Color(219, 234, 254) : new Color(250, 250, 250);
        Color textColor = selected ? new Color(37, 99, 235) : new Color(55, 65, 81);

        JPanel row = new JPanel(new BorderLayout(4, 0));
        row.setBackground(rowBg);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 4));

        JButton item = new JButton(title);
        item.setHorizontalAlignment(SwingConstants.LEFT);
        item.setFont(new Font("Segoe UI", selected ? Font.BOLD : Font.PLAIN, 13));
        item.setForeground(textColor);
        item.setContentAreaFilled(false);
        item.setBorderPainted(false);
        item.setFocusPainted(false);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        item.addActionListener(e -> {
            currentConversation = c;
            renderConversation(c);
            updateSidebarRecent();
        });

        JButton menuBtn = iconButton(Icons.dots(18, textColor), "More options");
        menuBtn.setPreferredSize(new Dimension(26, 24));
        menuBtn.addActionListener(e -> showRowMenu(menuBtn, c));

        row.add(item, BorderLayout.CENTER);
        row.add(menuBtn, BorderLayout.EAST);
        return row;
    }

    private void showRowMenu(Component anchor, ConversationStore.Conversation c) {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem openItem = new JMenuItem("Open");
        openItem.addActionListener(e -> {
            currentConversation = c;
            renderConversation(c);
            updateSidebarRecent();
        });

        JMenuItem renameItem = new JMenuItem("Rename");
        renameItem.addActionListener(e -> renameConversation(c));

        JMenuItem deleteItem = new JMenuItem("Delete");
        deleteItem.setForeground(new Color(220, 38, 38));
        deleteItem.addActionListener(e -> deleteConversation(c));

        menu.add(openItem);
        menu.add(renameItem);
        menu.addSeparator();
        menu.add(deleteItem);

        menu.show(anchor, -80, anchor.getHeight());
    }

    private void updateSidebarRecent() {
        historyListPanel.removeAll();

        List<ConversationStore.Conversation> nonEmpty = new ArrayList<>();
        for (int i = conversations.size() - 1; i >= 0; i--) {
            ConversationStore.Conversation c = conversations.get(i);
            if (!c.messages.isEmpty()) nonEmpty.add(c);
        }

        if (nonEmpty.isEmpty()) {
            JLabel empty = new JLabel("<html><div style='text-align:center;color:#9ca3af;'>"
                    + "No conversations yet.<br>Start a new one!</div></html>", SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            empty.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
            historyListPanel.add(empty);
        } else {
            String lastGroup = "";
            for (ConversationStore.Conversation c : nonEmpty) {
                String group = dateGroupLabel(c.createdAt);
                if (!group.equals(lastGroup)) {
                    lastGroup = group;
                    JLabel groupLabel = new JLabel(group);
                    groupLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    groupLabel.setForeground(new Color(107, 114, 128));
                    groupLabel.setBorder(BorderFactory.createEmptyBorder(10, 6, 4, 6));
                    groupLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                    historyListPanel.add(groupLabel);
                }
                historyListPanel.add(buildHistoryRow(c));
                historyListPanel.add(Box.createVerticalStrut(2));
            }
        }
        historyListPanel.revalidate();
        historyListPanel.repaint();
    }

    private void addWelcomeMessage() {
        ChatMessage welcomeMsg = new ChatMessage(
                "Hello! I'm Kabir AI, your personal assistant.\n\nAsk me anything to get started.", false);
        appendBubble(welcomeMsg.getTimestamp(), welcomeMsg.getContent(), false);
        chatPanel.getChatArea().setText(chatHtml.toString() + "</body></html>");
    }

    private void setupListeners() {
        chatPanel.getSendButton().addActionListener(e -> sendMessage());
        chatPanel.getInputField().addActionListener(e -> sendMessage());

        chatPanel.getInputField().addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (chatPanel.getInputField().getText().equals("Type your message...")) {
                    chatPanel.getInputField().setText("");
                    chatPanel.getInputField().setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (chatPanel.getInputField().getText().isEmpty()) {
                    chatPanel.getInputField().setText("Type your message...");
                    chatPanel.getInputField().setForeground(new Color(107, 114, 128));
                }
            }
        });
        chatPanel.getInputField().setText("Type your message...");
        chatPanel.getInputField().setForeground(new Color(107, 114, 128));
    }

    private void sendMessage() {
        String message = chatPanel.getInputField().getText().trim();
        String apiKey = new String(apiKeyField.getPassword()).trim();

        if (apiKey.isEmpty()) {
            openSettings();
            apiKey = new String(apiKeyField.getPassword()).trim();
            if (apiKey.isEmpty()) return;
        }
        if (message.isEmpty() || message.equals("Type your message...")) return;
        if (isLoading) return;

        if (currentConversation == null) {
            startNewConversation();
        }

        chatPanel.getInputField().setText("");
        chatPanel.getInputField().setForeground(Color.BLACK);

        addMessage(message, true);
        setLoading(true);

        List<Map<String, String>> history = new ArrayList<>();
        for (ChatMessage m : currentConversation.messages) {
            Map<String, String> map = new LinkedHashMap<>();
            map.put("role", m.isUser() ? "user" : "assistant");
            map.put("content", m.getContent());
            history.add(map);
        }

        new ApiCallWorker(message, apiKey, this, history, customInstructions, memory).execute();
    }

    public void addMessage(String content, boolean isUser) {
        SwingUtilities.invokeLater(() -> {
            if (currentConversation == null) {
                currentConversation = new ConversationStore.Conversation(
                        String.valueOf(System.currentTimeMillis()), "New chat");
                conversations.add(currentConversation);
            }
            ChatMessage message = new ChatMessage(content, isUser);
            currentConversation.messages.add(message);

            if (currentConversation.title.equals("New chat") && isUser) {
                String t = content.replace("\n", " ").trim();
                if (t.length() > 24) t = t.substring(0, 24) + "...";
                currentConversation.title = t;
                headerChatTitle.setText(t);
            }

            appendBubble(message.getTimestamp(), content, isUser);
            chatPanel.getChatArea().setText(chatHtml.toString() + "</body></html>");
            chatPanel.getChatArea().setCaretPosition(chatPanel.getChatArea().getDocument().getLength());

            updateSidebarRecent();
            ConversationStore.saveAll(conversations);
        });
    }

    private void appendBubble(String timestamp, String content, boolean isUser) {
        String bg = isUser ? (darkMode ? "#2563eb" : "#111827") : (darkMode ? "#1e293b" : "#ffffff");
        String fg = isUser ? "#ffffff" : (darkMode ? "#e5e7eb" : "#111827");
        String border = isUser ? "none" : (darkMode ? "1px solid #334155" : "1px solid #e5e7eb");
        String align = isUser ? "text-align:right;" : "text-align:left;";
        String radius = isUser
                ? "border-radius:16px 16px 2px 16px;"
                : "border-radius:16px 16px 16px 2px;";

        String html = "<div style='margin:10px 0;" + align + "'>"
                + "<div style='display:inline-block;max-width:78%;background:" + bg + ";color:" + fg
                + ";border:" + border + ";padding:10px 14px;" + radius + "text-align:left;'>"
                + markdownToHtml(content)
                + "</div>"
                + "<div style='font-size:8pt;color:#9ca3af;margin-top:3px;'>" + timestamp + "</div>"
                + "</div>";
        chatHtml.append(html);
    }

    private static String markdownToHtml(String s) {
        String esc = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        esc = esc.replaceAll("(?s)```(\\w*)\\n?(.*?)```",
                "<pre style='background:#1e293b;color:#e2e8f0;padding:10px;border-radius:8px;"
                + "overflow:auto;font-family:Consolas,monospace;font-size:10pt;'>$2</pre>");
        esc = esc.replaceAll("`([^`]+)`",
                "<code style='background:#e5e7eb;color:#111827;padding:2px 5px;"
                + "border-radius:4px;font-family:Consolas,monospace;'>$1</code>");
        esc = esc.replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
        esc = esc.replace("\r\n", "\n").replace("\n", "<br>");
        return esc;
    }

    public void setLoading(boolean loading) {
        SwingUtilities.invokeLater(() -> {
            isLoading = loading;
            chatPanel.getSendButton().setEnabled(!loading);
            chatPanel.getInputField().setEnabled(!loading);
            statusLabel.setText(loading ? "Kabir is thinking..." : "Ready");
            statusLabel.setForeground(loading ? new Color(245, 158, 11) : new Color(16, 185, 129));

            if (loading) {
                String html = "<div style='text-align:left;margin:10px 0;'>"
                        + "<div style='display:inline-block;background:"
                        + (darkMode ? "#1e293b" : "#ffffff")
                        + ";color:#6b7280;border:1px solid #e5e7eb;padding:10px 14px;"
                        + "border-radius:16px;font-style:italic;'>"
                        + "Kabir is thinking..."
                        + "</div></div>";
                chatPanel.getChatArea().setText(chatHtml.toString() + html + "</body></html>");
                chatPanel.getChatArea().setCaretPosition(
                        chatPanel.getChatArea().getDocument().getLength());
            } else {
                chatPanel.getChatArea().setText(chatHtml.toString() + "</body></html>");
            }
        });
    }

    private void exportChat() {
        if (currentConversation == null || currentConversation.messages.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No chat to export");
            return;
        }
        String[] options = {"TXT", "HTML (Printable PDF)"};
        int choice = JOptionPane.showOptionDialog(this, "Export format:", "Export",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice == -1) return;

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(choice == 0 ? "kabir_ai_export.txt" : "kabir_ai_export.html"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            if (choice == 0) exportAsTxt(fc.getSelectedFile(), currentConversation.messages);
            else exportAsHtml(fc.getSelectedFile(), currentConversation.messages);
            JOptionPane.showMessageDialog(this, "Exported to:\n" + fc.getSelectedFile().getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export error: " + ex.getMessage());
        }
    }

    private void exportAsTxt(File target, List<ChatMessage> messages) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(target), StandardCharsets.UTF_8))) {
            bw.write("Kabir AI Chat Export\n");
            bw.write("====================\n\n");
            for (ChatMessage m : messages) {
                bw.write("[" + m.getTimestamp() + "] " + (m.isUser() ? "YOU" : "KABIR AI") + ":\n");
                bw.write(m.getContent() + "\n\n");
            }
        }
    }

    private void exportAsHtml(File target, List<ChatMessage> messages) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><meta charset='UTF-8'><title>Kabir AI Export</title>")
          .append("<style>body{font-family:Segoe UI,Arial,sans-serif;padding:20px;}")
          .append(".msg{margin:10px 0;padding:10px 14px;border-radius:12px;max-width:75%;}")
          .append(".user{background:#111827;color:#fff;margin-left:auto;text-align:left;}")
          .append(".bot{background:#fff;border:1px solid #e5e7eb;color:#111;}")
          .append(".time{font-size:10px;color:#888;margin-top:3px;}</style></head><body>");
        sb.append("<h2>Kabir AI Chat Export</h2>");
        for (ChatMessage m : messages) {
            sb.append("<div class='msg ").append(m.isUser() ? "user" : "bot").append("'>")
              .append(m.getContent().replace("&", "&amp;").replace("<", "&lt;")
                      .replace(">", "&gt;").replace("\n", "<br>"))
              .append("<div class='time'>").append(m.getTimestamp()).append("</div></div>");
        }
        sb.append("</body></html>");
        java.nio.file.Files.write(target.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    public List<ChatMessage> getChatHistory() {
        return currentConversation == null ? new ArrayList<>() : currentConversation.messages;
    }
}