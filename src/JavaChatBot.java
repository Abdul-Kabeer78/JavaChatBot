import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;

import org.json.*;

public class JavaChatBot extends JFrame {
    private JTextArea chat = new JTextArea();
    private JTextField input = new JTextField();
    private JButton send = new JButton("Send");
    private JButton clear = new JButton("Clear");
    private ArrayList<String> conversationHistory = new ArrayList<>();
    private String apiKey = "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";

    public JavaChatBot() {
        super("AI Chat Assistant");
        setSize(800, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Set modern look
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}

        // Main layout - now only chat area, no split pane
        setLayout(new BorderLayout());

        // Chat area with very large font
        chat.setEditable(false);
        chat.setFont(new Font("Arial", Font.PLAIN, 20)); // Increased font size
        chat.setLineWrap(true);
        chat.setWrapStyleWord(true);
        chat.setBackground(new Color(250, 250, 250));
        chat.setForeground(Color.BLACK);
        chat.setMargin(new Insets(20, 20, 20, 20));

        // Make text area more readable
        chat.setCaretColor(new Color(70, 130, 180));

        JScrollPane scroll = new JScrollPane(chat);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        // Main input panel - single row with both buttons and search bar
        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Clear button panel (left side)
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setBackground(Color.WHITE);

        clear.setFont(new Font("Arial", Font.PLAIN, 14));
        clear.setBackground(new Color(76, 175, 80)); // Green color
        clear.setForeground(Color.WHITE);
        clear.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        clear.setFocusPainted(false);
        clear.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clear.setToolTipText("Clear Conversation");

        leftPanel.add(clear);

        // Center panel for search bar with embedded send button
        JPanel centerPanel = new JPanel(new BorderLayout(0, 0));
        centerPanel.setBackground(Color.WHITE);

        // Make input field with extra right padding for send button
        input.setFont(new Font("Arial", Font.PLAIN, 18));
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(15, 20, 15, 90) // Extra right padding for Send button
        ));
        input.setBackground(new Color(255, 255, 255));
        input.setPreferredSize(new Dimension(0, 60));

        // Send button embedded in search bar corner
        send.setFont(new Font("Arial", Font.BOLD, 16)); // Slightly smaller font for "Send"
        send.setBackground(new Color(46, 125, 50)); // Dark green color
        send.setForeground(Color.WHITE);
        send.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25)); // Adjusted padding for text
        send.setFocusPainted(false);
        send.setCursor(new Cursor(Cursor.HAND_CURSOR));
        send.setToolTipText("Send Message");

        // Create a panel to hold the input field with send button overlay
        JPanel inputWithButtonPanel = new JPanel(new BorderLayout(0, 0));
        inputWithButtonPanel.setBackground(Color.WHITE);

        // Create a layered panel to overlay the send button on top of input field
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(400, 60));
        layeredPane.setBackground(Color.WHITE);

        // Add input field to layered pane
        input.setBounds(0, 0, 400, 60);
        layeredPane.add(input, JLayeredPane.DEFAULT_LAYER);

        // Add send button to layered pane (positioned on right side)
        send.setBounds(400 - 100, 5, 90, 50); // Positioned on right side
        layeredPane.add(send, JLayeredPane.PALETTE_LAYER);

        inputWithButtonPanel.add(layeredPane, BorderLayout.CENTER);

        // Alternative simpler approach using BorderLayout
        JPanel simpleInputPanel = new JPanel(new BorderLayout(0, 0));
        simpleInputPanel.setBackground(Color.WHITE);
        simpleInputPanel.add(input, BorderLayout.CENTER);

        JPanel buttonContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonContainer.setBackground(new Color(255, 255, 255, 0)); // Transparent
        buttonContainer.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        buttonContainer.add(send);

        simpleInputPanel.add(buttonContainer, BorderLayout.EAST);

        centerPanel.add(simpleInputPanel, BorderLayout.CENTER);

        // Hover effects for send button
        send.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                send.setBackground(new Color(56, 142, 60)); // Brighter green on hover
                send.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                send.setBackground(new Color(46, 125, 50)); // Original green
                send.setForeground(Color.WHITE);
            }
        });

        // Hover effects for clear button
        clear.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                clear.setBackground(new Color(67, 160, 71)); // Brighter green on hover
                clear.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                clear.setBackground(new Color(76, 175, 80)); // Original green
                clear.setForeground(Color.WHITE);
            }
        });

        // Add components to input panel in a single row
        inputPanel.add(leftPanel, BorderLayout.WEST);     // Clear button on left
        inputPanel.add(centerPanel, BorderLayout.CENTER); // Search bar with embedded Send button
        inputPanel.add(new JPanel(), BorderLayout.EAST);  // Empty panel for balance

        // Add components to main frame
        add(scroll, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);

        // Action listeners
        Action sendAction = new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        };
        send.addActionListener(sendAction);
        input.addActionListener(sendAction);

        // Add Enter key support for input field
        input.getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "sendMessage");
        input.getActionMap().put("sendMessage", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        });

        clear.addActionListener(e -> {
            int response = JOptionPane.showConfirmDialog(
                    JavaChatBot.this,
                    "Are you sure you want to clear the conversation?",
                    "Clear Chat",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (response == JOptionPane.YES_OPTION) {
                chat.setText("");
                conversationHistory.clear();
                chat.append("AI: Hello! I'm your AI assistant. How can I help you today?\n\n");
                chat.setCaretPosition(chat.getDocument().getLength());
            }
        });

        // Initial message
        chat.append("AI: Hello! I'm your AI assistant. How can I help you today?\n\n");
        conversationHistory.add(chat.getText());

        // Auto-scroll to bottom
        chat.setCaretPosition(chat.getDocument().getLength());
    }

    private void sendMessage() {
        String msg = input.getText().trim();
        if (msg.isEmpty()) {
            input.requestFocus();
            return;
        }

        // Disable send button while processing
        send.setEnabled(false);
        send.setText("Sending...");

        // Save current state before adding new message
        String currentChat = chat.getText();
        conversationHistory.add(currentChat);

        // Add user message with styling
        chat.append("You: " + msg + "\n\n");
        input.setText("");

        // Auto-scroll to bottom
        chat.setCaretPosition(chat.getDocument().getLength());

        // Process response in background thread
        new Thread(() -> getResponse(msg)).start();
    }

    private void getResponse(String msg) {
        try {
            JSONObject req = new JSONObject();
            req.put("model", "openai/gpt-3.5-turbo");

            // Add conversation context
            JSONArray messages = new JSONArray();
            messages.put(new JSONObject()
                    .put("role", "system")
                    .put("content", "You are a helpful AI assistant. Keep responses concise and friendly."));

            // Get last few messages for context
            String chatText = chat.getText();
            String[] lines = chatText.split("\n");

            // Create a list to store recent message JSON objects
            List<JSONObject> recentMessages = new ArrayList<>();

            for (int i = Math.max(0, lines.length - 10); i < lines.length; i++) {
                if (lines[i].startsWith("You: ")) {
                    recentMessages.add(new JSONObject()
                            .put("role", "user")
                            .put("content", lines[i].substring(5)));
                } else if (lines[i].startsWith("AI: ") && lines[i].length() > 4) {
                    recentMessages.add(new JSONObject()
                            .put("role", "assistant")
                            .put("content", lines[i].substring(4)));
                }
            }

            // Add recent messages to context
            for (JSONObject msgObj : recentMessages) {
                messages.put(msgObj);
            }

            // Add current message
            messages.put(new JSONObject()
                    .put("role", "user")
                    .put("content", msg));

            req.put("messages", messages);
            req.put("temperature", 0.7);
            req.put("max_tokens", 800); // Increased for longer responses

            HttpURLConnection conn = (HttpURLConnection)
                    new URL("https://openrouter.ai/api/v1/chat/completions").openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setConnectTimeout(15000); // Increased timeout
            conn.setReadTimeout(15000);
            conn.setDoOutput(true);

            conn.getOutputStream().write(req.toString().getBytes(StandardCharsets.UTF_8));

            // Check response code
            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                throw new IOException("API Error: " + responseCode);
            }

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder resp = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) resp.append(line);

            String aiMsg = new JSONObject(resp.toString())
                    .getJSONArray("choices").getJSONObject(0)
                    .getJSONObject("message").getString("content");

            SwingUtilities.invokeLater(() -> {
                chat.append("AI: " + aiMsg + "\n\n");
                send.setEnabled(true);
                send.setText("Send");
                input.requestFocus();

                // Auto-scroll to bottom
                chat.setCaretPosition(chat.getDocument().getLength());
            });
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> {
                chat.append("AI: Sorry, I encountered an error. Please try again.\n");
                chat.append("Error: " + e.getMessage() + "\n\n");
                send.setEnabled(true);
                send.setText("Send");
                input.requestFocus();
                chat.setCaretPosition(chat.getDocument().getLength());
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JavaChatBot chatbot = new JavaChatBot();
            chatbot.setVisible(true);

            // Set window icon
            try {
                chatbot.setIconImage(Toolkit.getDefaultToolkit().getImage("icon.png"));
            } catch (Exception e) {
                // Icon not found, continue without it
            }
        });
    }
}