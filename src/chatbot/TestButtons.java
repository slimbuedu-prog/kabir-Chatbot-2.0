/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

// TestButtons.java - Test if buttons show text
package chatbot;

import javax.swing.*;
import java.awt.*;

public class TestButtons {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Button Test");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 200);
        
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 10));
        
        JButton btn1 = new JButton("SEND MESSAGE");
        btn1.setBackground(Color.BLUE);
        btn1.setForeground(Color.WHITE);
        btn1.setFont(new Font("Arial", Font.BOLD, 14));
        
        JButton btn2 = new JButton("VIEW HISTORY");
        btn2.setBackground(new Color(156, 39, 176));
        btn2.setForeground(Color.WHITE);
        btn2.setFont(new Font("Arial", Font.BOLD, 14));
        
        JButton btn3 = new JButton("CLEAR CHAT");
        btn3.setBackground(Color.RED);
        btn3.setForeground(Color.WHITE);
        btn3.setFont(new Font("Arial", Font.BOLD, 14));
        
        panel.add(btn1);
        panel.add(btn2);
        panel.add(btn3);
        
        frame.add(panel);
        frame.setVisible(true);
    }
}