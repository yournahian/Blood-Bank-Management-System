import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import Project.ConnectionProvider;

public class checkStockExpiryPanel extends JPanel {

    private JTable jTable1;

    public checkStockExpiryPanel() {
        initComponents();
        loadExpiryData();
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
        
        JLabel title = new JLabel("Expired Blood Monitor (>42 Days)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(50, 50, 50));
        
        // Legend (Explanation)
        JLabel legend = new JLabel("<html><span style='color:red;'>● Expired</span> &nbsp; <span style='color:orange;'>● Near Expiry (35+ days)</span></html>");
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
        btnPrint.addActionListener(e -> { try { jTable1.print(); } catch(Exception ex){} });
        
        btnPanel.add(btnPrint);
        mainCard.add(btnPanel, BorderLayout.SOUTH);

        add(mainCard, gbc);
    }

    private void loadExpiryData() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Donor ID", "Blood Group", "Donation Date", "Age (Days)", "Status"}, 0);
        jTable1.setModel(model);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        LocalDate today = LocalDate.now();

        try (Connection con = ConnectionProvider.getCon();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM donor")) {

            while (rs.next()) {
                String donationDateStr = rs.getString("dateOfDonation");
                
                if (donationDateStr != null && !donationDateStr.isEmpty()) {
                    try {
                        LocalDate donationDate = LocalDate.parse(donationDateStr, formatter);
                        long daysBetween = ChronoUnit.DAYS.between(donationDate, today);
                        try { TableStyler.styleTable(jTable1); } catch (Exception e) {}
                        // Logic: Only show Old or Expired blood
                        if (daysBetween > 35) {
                            String status = (daysBetween > 42) ? "EXPIRED" : "WARNING";
                            model.addRow(new Object[]{
                                rs.getString("donorId"),
                                rs.getString("bloodGroup"),
                                donationDateStr,
                                daysBetween + " Days",
                                status
                            });
                        }
                    } catch (Exception e) {}
                }
            }
            
            // --- CUSTOM RENDERER (Color the rows) ---
            jTable1.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                    super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    
                    String status = (String) table.getValueAt(row, 4); // Status Column
                    
                    if ("EXPIRED".equals(status)) {
                        setForeground(new Color(220, 53, 69)); // Red Text
                        setFont(new Font("Segoe UI", Font.BOLD, 12));
                    } else if ("WARNING".equals(status)) {
                        setForeground(new Color(255, 140, 0)); // Orange Text
                    } else {
                        setForeground(Color.BLACK);
                    }
                    
                    if (isSelected) {
                        setBackground(new Color(232, 242, 252));
                    } else {
                        setBackground(Color.WHITE);
                    }
                    return this;
                }
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }
}