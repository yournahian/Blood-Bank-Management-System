import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import Project.ConnectionProvider;

public class generateDonorCardPanel extends JPanel {

    private JTextField txtDonorId;
    private JLabel lblCardPreview;
    private BufferedImage currentCardImage; // Stores the image in memory

    public generateDonorCardPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 251)); 

        // --- MAIN CARD ---
        JPanel mainCard = new JPanel(new GridBagLayout());
        mainCard.setBackground(Color.WHITE);
        mainCard.setBorder(new EmptyBorder(30, 50, 30, 50));
        mainCard.putClientProperty(FlatClientProperties.STYLE, "arc: 20");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Header
        JLabel title = new JLabel("Generate Digital ID Card");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(50, 50, 50));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        mainCard.add(title, gbc);
        
        gbc.gridy++;
        mainCard.add(new JSeparator(), gbc);

        // --- INPUT SECTION ---
        gbc.gridy++; gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        
        JLabel lblId = new JLabel("Enter Donor ID:");
        lblId.setFont(new Font("Segoe UI", Font.BOLD, 14));
        mainCard.add(lblId, gbc);
        
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.CENTER;
        txtDonorId = new JTextField();
        txtDonorId.setPreferredSize(new Dimension(200, 35));
        txtDonorId.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDonorId.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        mainCard.add(txtDonorId, gbc);
        
        gbc.gridx = 2; gbc.anchor = GridBagConstraints.WEST;
        JButton btnGen = new JButton("Generate Card");
        styleButton(btnGen, new Color(108, 99, 255));
        btnGen.addActionListener(this::generateAction);
        mainCard.add(btnGen, gbc);

        // --- PREVIEW AREA ---
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0; // Allow expansion
        
        lblCardPreview = new JLabel("Card Preview will appear here", SwingConstants.CENTER);
        lblCardPreview.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblCardPreview.setForeground(Color.GRAY);
        lblCardPreview.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 2));
        lblCardPreview.setPreferredSize(new Dimension(500, 300)); // Default size
        
        mainCard.add(lblCardPreview, gbc);

        // --- FOOTER BUTTONS ---
        gbc.gridy++; gbc.weighty = 0;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setBackground(Color.WHITE);
        
        JButton btnPrint = new JButton("Print / Save");
        styleButton(btnPrint, new Color(0, 166, 90)); // Green
        btnPrint.addActionListener(this::printAction);
        
        btnPanel.add(btnPrint);
        mainCard.add(btnPanel, gbc);

        // Add to Panel
        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.gridx = 0; mainGbc.gridy = 0;
        add(mainCard, mainGbc);
    }

    private void generateAction(ActionEvent evt) {
        String id = txtDonorId.getText().trim();
        if(id.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter ID"); return; }

        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement pst = con.prepareStatement("SELECT * FROM donor WHERE donorId = ?")) {
            
            pst.setString(1, id);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                drawCard(
                    rs.getString("name"),
                    rs.getString("bloodGroup"),
                    rs.getString("donorId"),
                    rs.getString("Phone"),
                    rs.getString("dateOfDonation")
                );
            } else {
                JOptionPane.showMessageDialog(this, "Donor Not Found");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    private void drawCard(String name, String group, String id, String phone, String date) {
        int width = 500;
        int height = 300;
        currentCardImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = currentCardImage.createGraphics();
        
        // High Quality Rendering
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Background
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        
        // Header Strip
        g2d.setColor(new Color(204, 0, 51)); 
        g2d.fillRect(0, 0, width, 70);
        
        // Header Text
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 26));
        g2d.drawString("BLOOD DONOR CARD", 120, 45);

        // Content
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
        int startY = 110;
        int gap = 35;
        
        g2d.drawString("Name:  " + name, 40, startY);
        g2d.drawString("ID No:   " + id, 40, startY + gap);
        g2d.drawString("Phone:  " + phone, 40, startY + gap*2);
        g2d.drawString("Last:     " + (date == null ? "N/A" : date), 40, startY + gap*3);
        
        // Big Blood Group
        g2d.setColor(new Color(204, 0, 51));
        g2d.setFont(new Font("Impact", Font.BOLD, 90));
        g2d.drawString(group, 350, 200);
        
        // Border
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(1, 1, width-2, height-2);

        g2d.dispose();

        // Show in Label
        lblCardPreview.setText("");
        lblCardPreview.setIcon(new ImageIcon(currentCardImage));
        
        // Auto Save to Home Dir
        try {
            String path = System.getProperty("user.home") + File.separator + "DonorCard_" + id + ".png";
            ImageIO.write(currentCardImage, "png", new File(path));
            JOptionPane.showMessageDialog(this, "Card Generated!\nSaved to: " + path);
        } catch(Exception e) {}
    }

    private void printAction(ActionEvent evt) {
        if (currentCardImage == null) return;
        // Simple print logic or open file
        try {
            String path = System.getProperty("user.home") + File.separator + "DonorCard_" + txtDonorId.getText() + ".png";
            Desktop.getDesktop().open(new File(path));
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error opening file: " + e.getMessage());
        }
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(150, 40));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
    }
}