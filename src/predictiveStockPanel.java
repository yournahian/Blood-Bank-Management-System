import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import Project.ConnectionProvider;

public class predictiveStockPanel extends JPanel {

    private JTable jTable1;

    public predictiveStockPanel() {
        initComponents();
        loadPredictionData();
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 251)); 

        // --- MAIN CARD ---
        JPanel mainCard = new JPanel(new BorderLayout(0, 20));
        mainCard.setBackground(Color.WHITE);
        mainCard.setBorder(new EmptyBorder(30, 30, 30, 30));
        mainCard.putClientProperty(FlatClientProperties.STYLE, "arc: 20");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 1.0;

        // --- HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        
        JLabel title = new JLabel("AI Supply Prediction (Forecasting)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(50, 50, 50));
        
        // Legend
        JLabel legend = new JLabel("<html><span style='color:red;'>● Critical (Order Now)</span> &nbsp; <span style='color:orange;'>● Low Supply</span> &nbsp; <span style='color:green;'>● Healthy</span></html>");
        legend.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(legend, BorderLayout.EAST);
        headerPanel.add(new JSeparator(), BorderLayout.SOUTH);

        mainCard.add(headerPanel, BorderLayout.NORTH);

        // --- TABLE ---
        jTable1 = new JTable();
        jTable1.setRowHeight(35);
        jTable1.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        jTable1.setShowVerticalLines(false);
        
        JScrollPane scrollPane = new JScrollPane(jTable1);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        mainCard.add(scrollPane, BorderLayout.CENTER);

        // --- PRINT BUTTON ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);

        JButton btnPrint = new JButton("Print Report");
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPrint.setBackground(new Color(108, 99, 255)); 
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setFocusPainted(false);
        btnPrint.setPreferredSize(new Dimension(140, 40));
        btnPrint.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        btnPrint.addActionListener(e -> { try { jTable1.print(JTable.PrintMode.FIT_WIDTH); } catch(Exception ex){} });
        
        btnPanel.add(btnPrint);
        mainCard.add(btnPanel, BorderLayout.SOUTH);

        add(mainCard, gbc);
    }

  private void loadPredictionData() {
        // Define Table Structure
        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Blood Group", "Current Stock", "Est. Daily Usage", "Supply Lasts For", "AI Recommendation"}, 0
        );
        jTable1.setModel(model);

        try (Connection con = ConnectionProvider.getCon();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM stock")) {

            while (rs.next()) {
                String group = rs.getString("bloodGroup");
                int units = rs.getInt("units");
                
                // --- THE AI LOGIC ---
                int dailyDemand = getSimulatedDemand(group);
                int daysLeft = 0;
                if(dailyDemand > 0) daysLeft = units / dailyDemand;
                
                String status;
                if (units == 0) {
                    status = "CRITICAL: Out of Stock!";
                } else if (daysLeft < 3) {
                    status = "URGENT: Order immediately";
                } else if (daysLeft < 7) {
                    status = "WARNING: Low Supply";
                } else {
                    status = "Healthy Supply";
                }

                String daysLeftStr = (daysLeft > 365) ? "> 1 Year" : daysLeft + " Days";
                if (units == 0) daysLeftStr = "0 Days";

                model.addRow(new Object[]{
                    group,
                    units + " Units",
                    "~" + dailyDemand + " / day",
                    daysLeftStr,
                    status
                });
            }
            
            // Apply general style (Header, Row Height)
            try { TableStyler.styleTable(jTable1); } catch (Exception e) {}

            // --- CUSTOM RENDERER (Color Coding + Centering) ---
            jTable1.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                    super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    
                    // 1. FORCE CENTER ALIGNMENT (The Fix)
                    setHorizontalAlignment(JLabel.CENTER);
                    
                    // 2. Color Logic
                    String status = (String) table.getValueAt(row, 4); // Status Column
                    
                    if (status.startsWith("CRITICAL") || status.startsWith("URGENT")) {
                        setForeground(new Color(220, 53, 69)); // Red
                        setFont(new Font("Segoe UI", Font.BOLD, 12));
                    } else if (status.startsWith("WARNING")) {
                        setForeground(new Color(255, 140, 0)); // Orange
                    } else {
                        setForeground(new Color(0, 128, 0));   // Green
                    }
                    
                    if (isSelected) setBackground(new Color(232, 242, 252));
                    else setBackground(Color.WHITE);
                    
                    return this;
                }
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }
    
    // Helper: Simulates real-world demand (O+ is used more than AB-)
    private int getSimulatedDemand(String group) {
        switch (group) {
            case "O+": return 5; // Highest Demand
            case "A+": return 4;
            case "B+": return 3;
            case "O-": return 2; // Universal Donor
            default: return 1;   // Low Demand
        }
    }
}