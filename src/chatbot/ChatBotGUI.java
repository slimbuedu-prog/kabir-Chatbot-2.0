package chatbot;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class ChatBotGUI extends JFrame {
    private ChatPanel chatPanel;
    private JTextField apiKeyField;
    private JCheckBox saveHistoryCheckbox;
    private List<ChatMessage> chatHistory;
    private boolean isLoading = false;
    private StyledDocument doc;
    private JLabel statusLabel;
    private JPanel historyPanel;
    private JTextArea historyTextArea;
    private boolean historyVisible = false;
    
    public ChatBotGUI() {
        chatHistory = new ArrayList<>();
        initializeUI();
        setupListeners();
        addWelcomeMessage();
    }
    
    private void initializeUI() {
        setTitle("Kabir Chatbot - AI Assistant");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(new Color(245, 247, 250));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(33, 150, 243));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("Kabir Chatbot");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("AI-Powered Assistant");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitleLabel.setForeground(new Color(230, 240, 255));
        
        JPanel headerTitlePanel = new JPanel(new GridLayout(2, 1));
        headerTitlePanel.setOpaque(false);
        headerTitlePanel.add(titleLabel);
        headerTitlePanel.add(subtitleLabel);
        
        headerPanel.add(headerTitlePanel, BorderLayout.WEST);
        
        statusLabel = new JLabel("● READY");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        statusLabel.setForeground(new Color(100, 255, 100));
        headerPanel.add(statusLabel, BorderLayout.EAST);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // API Key Panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        
        JLabel apiLabel = new JLabel("API Key:");
        apiLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        apiKeyField = new JTextField(35);
        apiKeyField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        apiKeyField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(33, 150, 243), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        
        saveHistoryCheckbox = new JCheckBox("Save Chat History");
        saveHistoryCheckbox.setSelected(true);
        saveHistoryCheckbox.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        controlPanel.add(apiLabel);
        controlPanel.add(apiKeyField);
        controlPanel.add(saveHistoryCheckbox);
        
        mainPanel.add(controlPanel, BorderLayout.NORTH);
        
        // Split Pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(750);
        splitPane.setResizeWeight(0.75);
        
        chatPanel = new ChatPanel();
        splitPane.setLeftComponent(chatPanel);
        
        // Create history panel
        historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBackground(new Color(250, 250, 250));
        historyPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(33, 150, 243)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JPanel historyTitlePanel = new JPanel(new BorderLayout());
        historyTitlePanel.setBackground(new Color(250, 250, 250));
        historyTitlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel historyTitle = new JLabel("Chat History");
        historyTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        historyTitle.setForeground(new Color(33, 150, 243));
        historyTitlePanel.add(historyTitle, BorderLayout.WEST);
        
        JButton closeBtn = new JButton("✖");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        closeBtn.setBackground(new Color(150, 150, 150));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setPreferredSize(new Dimension(35, 30));
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> toggleHistoryPanel());
        historyTitlePanel.add(closeBtn, BorderLayout.EAST);
        
        historyPanel.add(historyTitlePanel, BorderLayout.NORTH);
        
        historyTextArea = new JTextArea();
        historyTextArea.setEditable(false);
        historyTextArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        historyTextArea.setBackground(new Color(250, 250, 250));
        historyTextArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        historyTextArea.setLineWrap(true);
        historyTextArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(historyTextArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        historyPanel.add(scrollPane, BorderLayout.CENTER);
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        refreshBtn.setBackground(new Color(33, 150, 243));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> {
            updateHistoryDisplay();
            JOptionPane.showMessageDialog(this, "History refreshed! Total messages: " + chatHistory.size(), "Refresh", JOptionPane.INFORMATION_MESSAGE);
        });
        
        JPanel buttonPanel = new JPanel(new GridLayout(1, 1, 0, 0));
        buttonPanel.setBackground(new Color(250, 250, 250));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        buttonPanel.add(refreshBtn);
        
        historyPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        splitPane.setRightComponent(historyPanel);
        historyPanel.setVisible(false);
        
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        doc = chatPanel.getChatArea().getStyledDocument();
        
        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(new Color(245, 245, 245));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        
        JLabel footerLabel = new JLabel("Press Enter to send | Your messages on the right → | Kabir's messages on the left ←");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footerLabel.setForeground(new Color(120, 120, 120));
        footerPanel.add(footerLabel);
        
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void toggleHistoryPanel() {
        historyVisible = !historyVisible;
        historyPanel.setVisible(historyVisible);
        
        if (historyVisible) {
            updateHistoryDisplay();
            chatPanel.getHistoryButton().setBackground(new Color(123, 31, 162));
            System.out.println("History panel opened. Messages in history: " + chatHistory.size());
        } else {
            chatPanel.getHistoryButton().setBackground(new Color(156, 39, 176));
        }
        
        revalidate();
        repaint();
    }
    
    private void updateHistoryDisplay() {
        if (historyTextArea == null) {
            System.err.println("historyTextArea is null!");
            return;
        }
        
        StringBuilder historyText = new StringBuilder();
        
        if (chatHistory.isEmpty()) {
            historyText.append("════════════════════════════════════════\n");
            historyText.append("       NO CHAT HISTORY YET             \n");
            historyText.append("════════════════════════════════════════\n\n");
            historyText.append("Start a conversation to see your messages here.\n\n");
            historyText.append("Tips:\n");
            historyText.append("• Type your message and press Enter\n");
            historyText.append("• Make sure your API key is entered\n");
            historyText.append("• Enable 'Save Chat History' to save conversations\n\n");
            historyText.append("Send a message to get started!");
        } else {
            historyText.append("════════════════════════════════════════════════════════════\n");
            historyText.append("                    CHAT HISTORY                           \n");
            historyText.append("════════════════════════════════════════════════════════════\n\n");
            
            for (int i = 0; i < chatHistory.size(); i++) {
                ChatMessage msg = chatHistory.get(i);
                
                String sender = msg.isUser() ? "→ YOU" : "KABIR ←";
                historyText.append("[" + msg.getTimestamp() + "] " + sender + "\n");
                historyText.append(msg.getContent());
                historyText.append("\n\n");
                historyText.append("─".repeat(60) + "\n\n");
            }
            
            historyText.append("════════════════════════════════════════════════════════════\n");
            historyText.append("Total Messages: " + chatHistory.size() + "\n");
        }
        
        historyTextArea.setText(historyText.toString());
        historyTextArea.setCaretPosition(0);
    }
    
    private void addWelcomeMessage() {
        SwingUtilities.invokeLater(() -> {
            String welcomeMessage = "Hello! I'm Kabir, your AI assistant.\n\n" +
                                   "I can help you with questions, information, and conversations on various topics.\n\n" +
                                   "Feel free to ask me anything!\n\n" +
                                   "💡 Tip: Your messages will appear on the RIGHT side, and my responses on the LEFT side - just like a real conversation!";
            addMessage(welcomeMessage, false);
        });
    }
    
    private void setupListeners() {
        chatPanel.getSendButton().addActionListener(e -> sendMessage());
        chatPanel.getClearButton().addActionListener(e -> clearHistory());
        chatPanel.getHistoryButton().addActionListener(e -> toggleHistoryPanel());
        chatPanel.getInputField().addActionListener(e -> sendMessage());
        
        chatPanel.getInputField().addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (chatPanel.getInputField().getText().equals("Type your message here...")) {
                    chatPanel.getInputField().setText("");
                    chatPanel.getInputField().setForeground(Color.BLACK);
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (chatPanel.getInputField().getText().isEmpty()) {
                    chatPanel.getInputField().setText("Type your message here...");
                    chatPanel.getInputField().setForeground(Color.GRAY);
                }
            }
        });
        chatPanel.getInputField().setText("Type your message here...");
        chatPanel.getInputField().setForeground(Color.GRAY);
    }
    
    private void sendMessage() {
        String message = chatPanel.getInputField().getText().trim();
        String apiKey = apiKeyField.getText().trim();
        
        if (message.isEmpty() || message.equals("Type your message here...")) {
            JOptionPane.showMessageDialog(this, "Please enter a message", "Empty Message", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (apiKey.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your OpenRouter API Key", "API Key Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (isLoading) {
            JOptionPane.showMessageDialog(this, "Please wait for the current response", "Processing", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        chatPanel.getInputField().setText("");
        chatPanel.getInputField().setForeground(Color.BLACK);
        
        addMessage(message, true);
        setLoading(true);
        
        ApiCallWorker worker = new ApiCallWorker(message, apiKey, this);
        worker.execute();
    }
    
    public void addMessage(String content, boolean isUser) {
        SwingUtilities.invokeLater(() -> {
            ChatMessage message = new ChatMessage(content, isUser);
            
            if (saveHistoryCheckbox.isSelected()) {
                chatHistory.add(message);
                System.out.println("Message added to history. Total: " + chatHistory.size());
                
                if (historyVisible && historyTextArea != null) {
                    updateHistoryDisplay();
                }
            }
            
            try {
                // Add timestamp centered
                SimpleAttributeSet timeAttr = new SimpleAttributeSet();
                StyleConstants.setFontSize(timeAttr, 10);
                StyleConstants.setForeground(timeAttr, new Color(150, 150, 150));
                StyleConstants.setAlignment(timeAttr, StyleConstants.ALIGN_CENTER);
                doc.insertString(doc.getLength(), "  " + message.getTimestamp() + "  \n", timeAttr);
                
                if (isUser) {
                    // YOUR MESSAGE - RIGHT SIDE with BLUE BUBBLE
                    addUserMessageRight(content);
                } else {
                    // KABIR'S MESSAGE - LEFT SIDE with WHITE BUBBLE
                    addBotMessageLeft(content);
                }
                
                // Add spacing between messages
                doc.insertString(doc.getLength(), "\n", new SimpleAttributeSet());
                
                chatPanel.getChatArea().setCaretPosition(doc.getLength());
                
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }
    
    private void addUserMessageRight(String content) throws BadLocationException {
        // Create right-aligned bubble for user messages
        SimpleAttributeSet rightAlign = new SimpleAttributeSet();
        StyleConstants.setAlignment(rightAlign, StyleConstants.ALIGN_RIGHT);
        
        // Format the message with bubble
        String[] lines = content.split("\n");
        int maxLength = 0;
        for (String line : lines) {
            maxLength = Math.max(maxLength, Math.min(line.length(), 45));
        }
        int bubbleWidth = Math.min(maxLength + 4, 50);
        
        StringBuilder bubble = new StringBuilder();
        
        // Top border
        bubble.append("╭").append("─".repeat(bubbleWidth)).append("╮\n");
        
        // Content lines with word wrap
        for (String line : lines) {
            String wrappedLine = wrapText(line, bubbleWidth - 2);
            String[] wrappedLines = wrappedLine.split("\n");
            for (String wrapped : wrappedLines) {
                bubble.append("│ ").append(wrapped);
                int padding = bubbleWidth - wrapped.length() - 1;
                if (padding > 0) {
                    bubble.append(" ".repeat(padding));
                }
                bubble.append("│\n");
            }
        }
        
        // Bottom border
        bubble.append("╰").append("─".repeat(bubbleWidth)).append("╯");
        
        // Apply BLUE background for user messages
        SimpleAttributeSet blueStyle = new SimpleAttributeSet();
        StyleConstants.setBackground(blueStyle, new Color(0, 122, 255));
        StyleConstants.setForeground(blueStyle, Color.WHITE);
        StyleConstants.setFontSize(blueStyle, 13);
        StyleConstants.setFontFamily(blueStyle, "Segoe UI");
        
        // Insert with right alignment
        doc.insertString(doc.getLength(), bubble.toString() + "\n", rightAlign);
        
        // Apply styling to the bubble
        int startPos = doc.getLength() - bubble.toString().length() - 1;
        doc.setCharacterAttributes(startPos, bubble.toString().length(), blueStyle, false);
    }
    
    private void addBotMessageLeft(String content) throws BadLocationException {
        // Create left-aligned bubble for bot messages
        SimpleAttributeSet leftAlign = new SimpleAttributeSet();
        StyleConstants.setAlignment(leftAlign, StyleConstants.ALIGN_LEFT);
        
        // Format the message with bubble
        String[] lines = content.split("\n");
        int maxLength = 0;
        for (String line : lines) {
            maxLength = Math.max(maxLength, Math.min(line.length(), 45));
        }
        int bubbleWidth = Math.min(maxLength + 4, 50);
        
        StringBuilder bubble = new StringBuilder();
        
        // Add Kabir indicator with emoji
        bubble.append("🤖 ");
        
        // Top border
        bubble.append("╭").append("─".repeat(bubbleWidth)).append("╮\n");
        
        // Content lines with word wrap
        for (String line : lines) {
            String wrappedLine = wrapText(line, bubbleWidth - 2);
            String[] wrappedLines = wrappedLine.split("\n");
            for (String wrapped : wrappedLines) {
                bubble.append("  │ ").append(wrapped);
                int padding = bubbleWidth - wrapped.length() - 1;
                if (padding > 0) {
                    bubble.append(" ".repeat(padding));
                }
                bubble.append("│\n");
            }
        }
        
        // Bottom border
        bubble.append("  ╰").append("─".repeat(bubbleWidth)).append("╯");
        
        // Apply WHITE background for bot messages
        SimpleAttributeSet whiteStyle = new SimpleAttributeSet();
        StyleConstants.setBackground(whiteStyle, Color.WHITE);
        StyleConstants.setForeground(whiteStyle, Color.BLACK);
        StyleConstants.setFontSize(whiteStyle, 13);
        StyleConstants.setFontFamily(whiteStyle, "Segoe UI");
        
        // Insert with left alignment
        doc.insertString(doc.getLength(), bubble.toString() + "\n", leftAlign);
        
        // Apply styling to the bubble
        int startPos = doc.getLength() - bubble.toString().length() - 1;
        doc.setCharacterAttributes(startPos, bubble.toString().length(), whiteStyle, false);
    }
    
    private String wrapText(String text, int width) {
        if (text.length() <= width) {
            return text;
        }
        
        StringBuilder wrapped = new StringBuilder();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + width, text.length());
            // Try to break at a space
            if (end < text.length() && text.charAt(end) != ' ') {
                int lastSpace = text.lastIndexOf(' ', end);
                if (lastSpace > start) {
                    end = lastSpace;
                }
            }
            wrapped.append(text.substring(start, end));
            if (end < text.length()) {
                wrapped.append("\n");
            }
            start = end;
            // Skip space at beginning of next line
            if (start < text.length() && text.charAt(start) == ' ') {
                start++;
            }
        }
        return wrapped.toString();
    }
    
    public void setLoading(boolean loading) {
        SwingUtilities.invokeLater(() -> {
            isLoading = loading;
            chatPanel.getSendButton().setEnabled(!loading);
            chatPanel.getInputField().setEnabled(!loading);
            statusLabel.setText(loading ? "● Thinking..." : "● Ready");
            statusLabel.setForeground(loading ? new Color(255, 200, 100) : new Color(100, 255, 100));
            
            if (loading) {
                try {
                    SimpleAttributeSet loadingAttr = new SimpleAttributeSet();
                    StyleConstants.setItalic(loadingAttr, true);
                    StyleConstants.setForeground(loadingAttr, Color.GRAY);
                    StyleConstants.setAlignment(loadingAttr, StyleConstants.ALIGN_CENTER);
                    doc.insertString(doc.getLength(), "  Kabir is thinking...  \n\n", loadingAttr);
                    chatPanel.getChatArea().setCaretPosition(doc.getLength());
                } catch (BadLocationException e) {
                    e.printStackTrace();
                }
            } else {
                try {
                    String text = doc.getText(0, doc.getLength());
                    if (text.contains("Kabir is thinking...")) {
                        int index = text.lastIndexOf("Kabir is thinking...");
                        int start = index;
                        int end = index + 24;
                        doc.remove(start, end - start);
                    }
                } catch (BadLocationException e) {
                    // Ignore
                }
            }
        });
    }
    
    private void clearHistory() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to clear all chat history?", 
            "Clear History", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            SwingUtilities.invokeLater(() -> {
                chatHistory.clear();
                try {
                    doc.remove(0, doc.getLength());
                } catch (BadLocationException e) {
                    e.printStackTrace();
                }
                addWelcomeMessage();
                if (historyVisible && historyTextArea != null) {
                    updateHistoryDisplay();
                }
                System.out.println("History cleared");
            });
        }
    }
    
    public List<ChatMessage> getChatHistory() {
        return chatHistory;
    }
}