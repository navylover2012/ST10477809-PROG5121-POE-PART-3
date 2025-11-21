/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.chatapp;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

/**
ChatAppGUI (appearance-updated version: MNQUICKCHAT)
Only appearance and displayed text updated.
Functionality remains unchanged.
*/
public class ChatAppGUI {

    static class RoundedButton extends JButton {
        public RoundedButton(String text) {
            super(text);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setForeground(Color.BLACK);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setOpaque(false);
            setMargin(new Insets(8, 14, 8, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.GREEN); // Green button color
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
            super.paintComponent(g);
            g2.dispose();
        }
    }

    private static void fadeIn(final Window window) {
        try { window.setOpacity(0f); } catch (Exception ignored) { return; }
        Timer timer = new Timer(20, null);
        timer.addActionListener(new ActionListener() {
            float opacity = 0f;
            @Override
            public void actionPerformed(ActionEvent e) {
                opacity += 0.05f;
                if (opacity >= 1f) {
                    window.setOpacity(1f);
                    ((Timer) e.getSource()).stop();
                } else window.setOpacity(opacity);
            }
        });
        timer.start();
    }

    public static void main(String[] args) {
        Color bgColor = Color.GREEN; // Background color
        Color borderColor = Color.BLUE; // Blue border
        Color textColor = Color.BLACK;  // Black text
        Font modernFont = new Font("Segoe UI", Font.PLAIN, 16);

        UIManager.put("OptionPane.background", bgColor);
        UIManager.put("Panel.background", bgColor);
        UIManager.put("OptionPane.messageForeground", textColor);
        UIManager.put("OptionPane.border", new LineBorder(borderColor, 4));
        UIManager.put("Button.background", bgColor);
        UIManager.put("Button.foreground", textColor);
        UIManager.put("OptionPane.minimumSize", new Dimension(500, 270));
        UIManager.put("Label.font", modernFont);
        UIManager.put("Button.font", modernFont);

        boolean exitProgram = false;

        while (!exitProgram) {
            login loginHandler = new login();
            showWelcomeScreen();
            showCenteredMessage("🌿 Welcome to MNQUICKCHAT!\nLet's set up your account.");

            String loggedUsername = null;
            while (true) {
                String username = JOptionPane.showInputDialog(null,
                        "🟩 Enter a username (include '_' and max 5 characters):");
                if (username == null) { exitProgram = true; break; }

                String password = JOptionPane.showInputDialog(null,
                        "🔐 Set a password (8+ chars, include uppercase, number & symbol):");
                if (password == null) { exitProgram = true; break; }

                String cellphone = JOptionPane.showInputDialog(null,
                        "📞 Provide your cellphone (+27 format allowed):");
                if (cellphone == null) { exitProgram = true; break; }

                String regMessage = loginHandler.registerUser(username.trim(), password, cellphone.trim());
                showCenteredMessage(regMessage);

                if (regMessage.equals("Registration successful.")) {
                    loggedUsername = username.trim();
                    break;
                }
            }
            if (exitProgram) break;

            showCenteredMessage("🎉 Hello " + loggedUsername + "! MNQUICKCHAT is ready to go.");

            ArrayList<Message> allMessages = (ArrayList<Message>) MessageStorage.loadMessages();

            int messagesToEnter = 0;
            while (messagesToEnter <= 0) {
                String nm = JOptionPane.showInputDialog(null, "📨 How many messages would you like to send today?");
                if (nm == null) { exitProgram = true; break; }
                try {
                    messagesToEnter = Integer.parseInt(nm.trim());
                    if (messagesToEnter <= 0) showCenteredMessage("⚠ Enter a number greater than zero.");
                } catch (NumberFormatException e) {
                    showCenteredMessage("❗ Invalid number entered.");
                }
            }
            if (exitProgram) break;

            boolean quit = false;
            while (!quit) {
                String menu = """
                        📘 Choose an option:

                        1. Send messages
                        2. Review past messages
                        3. Logout
                        """;

                String choice = JOptionPane.showInputDialog(null, menu);
                if (choice == null) { quit = true; break; }

                switch (choice.trim()) {
                    case "1":
                        sendMessages(allMessages, messagesToEnter, bgColor);
                        break;
                    case "2":
                        showMessageToolsMenu(allMessages);
                        break;
                    case "3": quit = true; break;
                    default: showCenteredMessage("⚠ Please select a valid option.");
                }
            }

            int exitChoice = JOptionPane.showOptionDialog(null,
                    "👋 Thanks for using MNQUICKCHAT!\nCome back soon.",
                    "Exit", JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE, null,
                    new String[]{"🔄 Restart", "❌ Exit"}, "❌ Exit");

            if (exitChoice != 0) exitProgram = true;
        }
    }

    private static void showMessageToolsMenu(ArrayList<Message> allMessages) {
        String submenu = """
                📚 Message Tools

                1. Show previous messages
                2. Sender & recipient info
                3. Longest message sent
                4. Search by ID
                5. Messages sent to a recipient
                6. Delete message by hash
                7. Complete message report
                8. Back
                """;

        while (true) {
            String choice = JOptionPane.showInputDialog(null, submenu);
            if (choice == null || choice.equals("8")) return;

            switch (choice.trim()) {
                case "1":
                    viewRecentMessages(allMessages, Color.GREEN);
                    break;
                case "2": {
                    StringBuilder sb1 = new StringBuilder("📨 Sender & Recipient Info:\n\n");
                    for (Message m : allMessages) {
                        if (m.getStatus() == Message.Status.SENT) {
                            String sender = m.getSender() != null ? m.getSender() : "You";
                            sb1.append("Sender: ").append(sender)
                               .append(" → Recipient: ").append(m.getRecipient()).append("\n");
                        }
                    }
                    showCenteredMessage(sb1.toString());
                    break;
                }
                case "3": {
                    Message longest = null;
                    for (Message m : allMessages) {
                        if (m.getStatus() == Message.Status.SENT) {
                            if (longest == null || (m.getContent() != null &&
                                    m.getContent().length() > (longest.getContent() == null ? 0 : longest.getContent().length()))) {
                                longest = m;
                            }
                        }
                    }
                    showCenteredMessage(longest == null ? "No messages have been sent yet." : longest.printMessageDetails());
                    break;
                }
                case "4": {
                    String id = JOptionPane.showInputDialog(null, "Enter message ID:");
                    if (id == null) break;
                    Message found = null;
                    for (Message m : allMessages) {
                        if (id.equals(m.getId())) { found = m; break; }
                    }
                    showCenteredMessage(found == null ? "Message not found." : found.printMessageDetails());
                    break;
                }
                case "5": {
                    String recipient = JOptionPane.showInputDialog(null, "Enter recipient number:");
                    if (recipient == null) break;
                    StringBuilder sb2 = new StringBuilder();
                    for (Message m : allMessages) {
                        if (recipient.equals(m.getRecipient())) {
                            sb2.append(m.printMessageDetails()).append("\n-------------------\n");
                        }
                    }
                    showCenteredMessage(sb2.length() == 0 ? "No messages found for this recipient." : sb2.toString());
                    break;
                }
                case "6": {
                    String hash = JOptionPane.showInputDialog(null, "Enter message hash to remove:");
                    if (hash == null) break;
                    Message target = null;
                    for (Message m : allMessages) {
                        if (hash.equals(m.getHash())) { target = m; break; }
                    }
                    if (target == null) showCenteredMessage("Message not found.");
                    else {
                        boolean deleted = MessageStorage.deleteMessageByHash(target.getHash());
                        if (!deleted) MessageStorage.deleteMessageById(target.getId());
                        allMessages.remove(target);
                        MessageStorage.saveMessages(allMessages);
                        showCenteredMessage("Message removed successfully.");
                    }
                    break;
                }
                case "7": {
                    String report = Message.printMessages(allMessages);
                    showCenteredMessage(report);
                    break;
                }
                default:
                    showCenteredMessage("Invalid selection.");
            }
        }
    }

    private static void sendMessages(ArrayList<Message> allMessages, int messagesToEnter, Color bgColor) {
        int remaining = messagesToEnter - allMessages.size();
        if (remaining <= 0) {
            showCenteredMessage("❗ Daily message limit reached.");
            return;
        }

        for (int i = 0; i < remaining; i++) {
            String recipient = JOptionPane.showInputDialog(null,
                    String.format("📨 Recipient for message %d (+27):", i + 1));
            if (recipient == null) break;

            String messageText = JOptionPane.showInputDialog(null, "💬 Write your message (max 250 chars):");
            if (messageText == null) break;

            if (messageText.length() > 250) { showCenteredMessage("⚠ Keep message under 250 characters."); i--; continue; }

            showCenteredMessage("✔ Message saved successfully!");

            Message m = new Message(allMessages.size(), "You", recipient.trim(), messageText);
            String actionResult = m.sendMessageViaDialog();
            showCenteredMessage(actionResult);

            allMessages.add(m);
            MessageStorage.saveMessages(allMessages);

            showCenteredMessage(m.printMessageDetails());
        }

        int totalSent = Message.returnTotalMessages(allMessages);
        showCenteredMessage("📊 Messages sent today: " + totalSent);
    }

    private static void viewRecentMessages(ArrayList<Message> allMessages, Color bgColor) {
        if (allMessages.isEmpty()) { showCenteredMessage("⌛ No messages available."); return; }

        JDialog dialog = new JDialog((Frame)null, "Message Archive", true);
        dialog.setUndecorated(true);
        dialog.getRootPane().setBorder(new LineBorder(Color.BLUE, 3)); // Blue border

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.GREEN);

        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(Color.GREEN);
        titleBar.setBorder(BorderFactory.createEmptyBorder(6,10,6,10));

        JLabel header = new JLabel("📚 Message Archive");
        header.setForeground(Color.BLACK);
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleBar.add(header, BorderLayout.WEST);

        JButton closeTop = new JButton("✖");
        closeTop.setContentAreaFilled(false);
        closeTop.setBorderPainted(false);
        closeTop.setForeground(Color.BLACK);
        closeTop.setFont(new Font("Segoe UI", Font.BOLD, 14));
        closeTop.addActionListener(e -> dialog.dispose());
        titleBar.add(closeTop, BorderLayout.EAST);

        container.add(titleBar, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.GREEN);

        for (Message msg : allMessages) {
            final Message current = msg;

            JPanel msgPanel = new JPanel(new BorderLayout());
            msgPanel.setBackground(Color.GREEN);
            msgPanel.setBorder(BorderFactory.createLineBorder(Color.BLUE,2));
            msgPanel.setPreferredSize(new Dimension(450,100));

            JTextArea msgDetails = new JTextArea(current.printMessageDetails());
            msgDetails.setEditable(false);
            msgDetails.setBackground(Color.GREEN);
            msgDetails.setForeground(Color.BLACK);
            msgDetails.setFont(new Font("Segoe UI", Font.PLAIN,14));
            msgDetails.setLineWrap(true);
            msgDetails.setWrapStyleWord(true);
            msgPanel.add(msgDetails, BorderLayout.CENTER);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setBackground(Color.GREEN);

            RoundedButton deleteBtn = new RoundedButton("🗑 Remove");
            deleteBtn.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(null, "Remove this message?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    boolean deleted = MessageStorage.deleteMessageById(current.getId());
                    if (!deleted) MessageStorage.deleteMessageByHash(current.getHash());
                    allMessages.remove(current);
                    MessageStorage.saveMessages(allMessages);
                    dialog.dispose();
                    viewRecentMessages(allMessages, bgColor);
                }
            });
            buttonPanel.add(deleteBtn);

            if (current.isStored()) {
                RoundedButton sendBtn = new RoundedButton("📤 Send");
                sendBtn.addActionListener(e -> {
                    current.setStatus(Message.Status.SENT);
                    MessageStorage.saveMessages(allMessages);
                    JOptionPane.showMessageDialog(null, "✔ Delivered successfully!");
                    dialog.dispose();
                    viewRecentMessages(allMessages, bgColor);
                });
                buttonPanel.add(sendBtn);
            }

            msgPanel.add(buttonPanel, BorderLayout.SOUTH);
            mainPanel.add(msgPanel);
            mainPanel.add(Box.createVerticalStrut(10));
        }

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setPreferredSize(new Dimension(520,420));
        scrollPane.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        container.add(scrollPane, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setBackground(Color.GREEN);
        RoundedButton closeBtn = new RoundedButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        bottom.add(closeBtn);
        container.add(bottom, BorderLayout.SOUTH);

        dialog.setContentPane(container);
        dialog.pack();
        dialog.setLocationRelativeTo(null);
        fadeIn(dialog);
        dialog.setVisible(true);
    }

    private static void showWelcomeScreen() {
        Color bgColor = Color.GREEN;
        Color borderColor = Color.BLUE;

        JDialog dialog = new JDialog((Frame)null, "Welcome", true);
        dialog.setUndecorated(true);
        dialog.getRootPane().setBorder(new LineBorder(borderColor,5));

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgColor);
        panel.setPreferredSize(new Dimension(550,300));

        JLabel title = new JLabel("✨ MNQUICKCHAT ✨", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD,36));
        title.setForeground(Color.BLACK);

        JLabel slogan = new JLabel("Quick. Reliable. Yours.", SwingConstants.CENTER);
        slogan.setFont(new Font("Segoe UI", Font.PLAIN,18));
        slogan.setForeground(Color.BLACK);

        panel.add(title, BorderLayout.CENTER);
        panel.add(slogan, BorderLayout.SOUTH);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setBackground(bgColor);
        RoundedButton ok = new RoundedButton("Let's Start!");
        ok.addActionListener(e -> dialog.dispose());
        bottom.add(ok);
        panel.add(bottom, BorderLayout.NORTH);

        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(null);
        fadeIn(dialog);
        dialog.setVisible(true);
    }

    private static void showCenteredMessage(String message) {
        JDialog dialog = new JDialog((Frame)null, "MNQUICKCHAT", true);
        dialog.setUndecorated(true);
        dialog.getRootPane().setBorder(new LineBorder(Color.BLUE,4));

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.GREEN);
        panel.setPreferredSize(new Dimension(520,180));
        panel.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));

        JTextArea label = new JTextArea(message);
        label.setEditable(false);
        label.setLineWrap(true);
        label.setWrapStyleWord(true);
        label.setBackground(Color.GREEN);
        label.setForeground(Color.BLACK);
        label.setFont(new Font("Segoe UI", Font.PLAIN,14));
        label.setOpaque(false);
        panel.add(label, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setBackground(Color.GREEN);
        RoundedButton ok = new RoundedButton("OK");
        ok.addActionListener(e -> dialog.dispose());
        bottom.add(ok);
        panel.add(bottom, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(null);
        fadeIn(dialog);
        dialog.setVisible(true);
    }
}