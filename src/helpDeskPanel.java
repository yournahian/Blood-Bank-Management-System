import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class helpDeskPanel extends JPanel {

    private JTextArea txtHistory;
    private JTextField txtInput;

    public helpDeskPanel() {
        initComponents();
        appendToChat("Bot: Hello! I am your Blood Bank Assistant.", false);
        appendToChat("Bot: Ask me 'How to delete donor', 'How to search by location', or 'How to find A+ blood'.\n", false);
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 251)); 

        // --- MAIN CARD ---
        JPanel mainCard = new JPanel(new BorderLayout(0, 0));
        mainCard.setBackground(Color.WHITE);
        mainCard.setBorder(new EmptyBorder(5, 5, 5, 5)); 
        mainCard.putClientProperty(FlatClientProperties.STYLE, "arc: 20");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 30, 20, 30);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 1.0;

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        JLabel title = new JLabel("AI Help Desk & Support");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(50, 50, 50));
        
        JLabel subtitle = new JLabel("Type your question below (e.g., 'Search Dhaka')");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);
        
        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        mainCard.add(headerPanel, BorderLayout.NORTH);

        // History
        txtHistory = new JTextArea();
        txtHistory.setEditable(false);
        txtHistory.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtHistory.setLineWrap(true);
        txtHistory.setWrapStyleWord(true);
        txtHistory.setBackground(new Color(250, 250, 250)); 
        txtHistory.setForeground(new Color(60, 60, 60));
        txtHistory.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(txtHistory);
        scrollPane.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(230, 230, 230)));
        mainCard.add(scrollPane, BorderLayout.CENTER);

        // Input
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        GridBagConstraints igbc = new GridBagConstraints();
        igbc.fill = GridBagConstraints.HORIZONTAL;
        igbc.insets = new Insets(0, 0, 0, 10);
        
        igbc.gridx = 0; igbc.weightx = 1.0;
        txtInput = new JTextField();
        txtInput.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtInput.setPreferredSize(new Dimension(300, 50)); 
        txtInput.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Type here... (Try 'Delete Donor')");
        txtInput.putClientProperty(FlatClientProperties.STYLE, "arc: 20; margin: 0,15,0,0");
        
        txtInput.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent evt) {
                if (evt.getKeyCode() == KeyEvent.VK_ENTER) processChat();
            }
        });
        inputPanel.add(txtInput, igbc);

        igbc.gridx = 1; igbc.weightx = 0.0; igbc.insets = new Insets(0, 0, 0, 0);
        JButton btnSend = new JButton("Send");
        btnSend.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnSend.setBackground(new Color(108, 99, 255)); 
        btnSend.setForeground(Color.WHITE);
        btnSend.setPreferredSize(new Dimension(120, 50));
        btnSend.putClientProperty(FlatClientProperties.STYLE, "arc: 20");
        btnSend.addActionListener(e -> processChat());
        
        inputPanel.add(btnSend, igbc);
        mainCard.add(inputPanel, BorderLayout.SOUTH);

        add(mainCard, gbc);
    }

    // --- CHAT LOGIC ---
    private void processChat() {
        String userText = txtInput.getText().trim();
        if (userText.isEmpty()) return;

        appendToChat("You: " + userText, true);
        txtInput.setText("");

        String response = getDetailedResponse(userText.toLowerCase());
        appendToChat(response, false);
    }
    
    private void appendToChat(String text, boolean isUser) {
        txtHistory.append(text + "\n\n");
        txtHistory.setCaretPosition(txtHistory.getDocument().getLength());
    }

    // --- THE UPDATED KNOWLEDGE BASE ---
    private String getDetailedResponse(String text) {
        
        // GREETINGS
        if (text.contains("hi") || text.contains("hello")) {
            return "Bot: Hello Admin! I can explain any feature of this app.\nTry asking: 'How to add donor', 'How to check expiry', or 'How does AI match work?'";
        }
        
        // 1. ADD DONOR
        if (text.contains("add") && (text.contains("donor") || text.contains("new"))) {
            return "Bot: [How to Add a New Donor]\n" +
                   "1. Go to 'DONORS' -> 'Add New Donor' in the sidebar.\n" +
                   "2. Fill in the details (Name, Phone, Blood Group, etc.).\n" +
                   "3. Click 'Save'.\n" +
                   "   - The system automatically sends a Welcome Email.\n" +
                   "   - It also records today's date to track blood expiry.";
        }

        // 2. SEARCH (Smart Logic)
        if (text.contains("search") || text.contains("find") || text.contains("look")) {
            if (text.contains("location") || text.contains("city") || text.contains("address")) {
                 return "Bot: [Search by Location]\n" +
                        "1. Go to 'SEARCH & AI' -> 'Search by Location'.\n" +
                        "2. Type a City or Address (e.g., 'Dhaka').\n" +
                        "3. The table updates instantly as you type.";
            }
            else if (text.contains("blood") || text.contains("group")) {
                 return "Bot: [Search by Blood Group]\n" +
                        "1. Go to 'SEARCH & AI' -> 'Search by Blood Group'.\n" +
                        "2. Type a Blood Group (e.g., 'A+').\n" +
                        "   - Tip: Typing 'A' shows A+ and A-, but excludes AB.";
            }
            else {
                 return "Bot: [Search Options]\n" +
                        "We have 3 ways to search:\n" +
                        "1. By ID: Go to 'DONORS' -> 'Update / Search'.\n" +
                        "2. By Location: Go to 'SEARCH & AI' -> 'Search by Location'.\n" +
                        "3. By Blood Group: Go to 'SEARCH & AI' -> 'Search by Blood Group'.";
            }
        }
        
        // 3. UPDATE
        if (text.contains("update") || text.contains("edit")) {
            return "Bot: [How to Search & Update]\n" +
                   "1. Go to 'DONORS' -> 'Update / Search'.\n" +
                   "2. Enter the 'Donor ID' and click Search.\n" +
                   "3. Edit any field and Click 'Update'.";
        }

        // 4. DELETE DONOR (UPDATED)
        if (text.contains("delete") || text.contains("remove")) {
            return "Bot: [How to Delete a Donor]\n" +
                   "1. Go to 'DONORS' -> 'Delete Donor' in the sidebar.\n" +
                   "2. Enter the 'Donor ID' and click Search.\n" +
                   "3. Review the details (Read-Only Mode) to be safe.\n" +
                   "4. Click 'Delete Record'. This cannot be undone.";
        }

        // 5. MANAGE STOCK
        if (text.contains("stock") || text.contains("increase") || text.contains("decrease")) {
            return "Bot: [How to Manage Stock]\n" +
                   "1. Go to 'STOCK' -> 'Manage Stock' (or Stock Details).\n" +
                   "2. Select the Blood Group (e.g., A+).\n" +
                   "3. Enter the Units.\n" +
                   "4. Click 'Increase' (+) or 'Decrease' (-).\n" +
                   "   - The table updates instantly.";
        }

        // 6. CHECK EXPIRY
        if (text.contains("expiry") || text.contains("expire") || text.contains("old")) {
            return "Bot: [Expired Blood Handler]\n" +
                   "1. Go to 'STOCK' -> 'Check Expiry'.\n" +
                   "2. The system calculates (Today - Donation Date).\n" +
                   "3. If > 42 Days, it shows 'EXPIRED' in Red.";
        }

        // 7. AI PREDICTION
        if (text.contains("predict") || text.contains("future") || text.contains("ai")) {
            return "Bot: [AI Supply Prediction]\n" +
                   "1. Go to 'ANALYTICS' -> 'AI Supply Prediction'.\n" +
                   "2. The algorithm analyzes current stock vs. simulated daily demand.\n" +
                   "3. It predicts 'Days until Empty'.\n" +
                   "   - Example: 'CRITICAL: Order Now' if < 3 days left.";
        }

        // 8. INTELLIGENT MATCHING
        if (text.contains("match") || text.contains("intelligent") || text.contains("panic")) {
            return "Bot: [Intelligent Donor Matcher]\n" +
                   "1. Go to 'SEARCH & AI' -> 'Intelligent Matcher'.\n" +
                   "2. Enter Patient Group & City.\n" +
                   "3. The AI scores donors based on Compatibility, Location, and Eligibility.";
        }

        // 9. OPERATIONS (Cards/Map)
        if (text.contains("card") || text.contains("id")) {
            return "Bot: Go to 'OPERATIONS' -> 'Generate ID Card'. Enter ID and click Generate.";
        }
        if (text.contains("map") || text.contains("location")) {
            return "Bot: In 'Update / Search', click 'Show on Map' to open Google Maps.";
        }
        if (text.contains("thanks") || text.contains("thank you")|| text.contains("bye")|| text.contains("ok")) {
            return "Bot: I feel happy to assist you. Have a nice day";
        }
        
        // UNKNOWN
        return "Bot: I'm sorry, I didn't understand.\nTry keywords like: 'Delete', 'Search', 'Location', 'Stock', 'Expiry', or 'AI'.";
    }
}