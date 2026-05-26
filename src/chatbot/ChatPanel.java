/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
// ChatPanel.java - With Highly Visible Buttons
// ChatPanel.java - With Perfectly Clear Button Text
// ChatPanel.java - FIXED: Buttons with visible text
package chatbot;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class ChatPanel extends JPanel {
    private JTextPane chatArea;
    private JTextField inputField;
    private JButton sendButton;
    private JButton clearButton;
    private JButton historyButton;
    private JScrollPane scrollPane;
    
    public ChatPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(new Color(245, 245, 245));
        
        // Chat display area
        chatArea = new JTextPane();
        chatArea.setEditable(false);
        chatArea.setBackground(Color.WHITE);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        scrollPane = new JScrollPane(chatArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);
        
        // Input Panel
        JPanel inputContainer = new JPanel(new BorderLayout(10, 10));
        inputContainer.setBackground(Color.WHITE);
        inputContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Input field
        inputField = new JTextField();
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inputField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(33, 150, 243), 1),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        inputField.setBackground(Color.WHITE);
        inputField.setForeground(Color.BLACK);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // Create buttons with proper visibility
        sendButton = createStyledButton("📤 SEND MESSAGE", new Color(33, 150, 243));
        historyButton = createStyledButton("📜 VIEW HISTORY", new Color(156, 39, 176));
        clearButton = createStyledButton("🗑️ CLEAR CHAT", new Color(244, 67, 54));
        
        buttonPanel.add(sendButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(clearButton);
        
        // Wrapper
        JPanel southWrapper = new JPanel(new BorderLayout(10, 10));
        southWrapper.setBackground(Color.WHITE);
        southWrapper.add(inputField, BorderLayout.CENTER);
        southWrapper.add(buttonPanel, BorderLayout.SOUTH);
        
        inputContainer.add(southWrapper, BorderLayout.CENTER);
        add(inputContainer, BorderLayout.SOUTH);
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor.darker(), 2),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    public JTextPane getChatArea() { return chatArea; }
    public JTextField getInputField() { return inputField; }
    public JButton getSendButton() { return sendButton; }
    public JButton getClearButton() { return clearButton; }
    public JButton getHistoryButton() { return historyButton; }
    public JScrollPane getScrollPane() { return scrollPane; }
}