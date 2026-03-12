import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import Project.ConnectionProvider;

public class allDonorHistoryPanel extends JPanel {

    private JTable jTable1;

    public allDonorHistoryPanel() {
        initComponents();
        loadHistoryData();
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
        
        JLabel title = new JLabel("Delivery & Transaction History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(50, 50, 50));
        
        // Legend
        JLabel legend = new JLabel("<html><span style='color:green;'>● Approved (Pending)</span> &nbsp; <span style='color:blue;'>● Delivered</span></html>");
        legend.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(legend, BorderLayout.EAST);
        headerPanel.add(new JSeparator(), BorderLayout.SOUTH);

        mainCard.add(headerPanel, BorderLayout.NORTH);

        // --- TABLE ---
        // Manually define columns to prevent "Scientific Notation" issues
        String[] columns = {"Transaction ID", "Patient Name", "Hospital", "Blood Group", "Units", "Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        jTable1 = new JTable(model);
        jTable1.setRowHeight(35);
        jTable1.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        jTable1.setShowVerticalLines(false);
        jTable1.setAutoResizeMode(JTable.AUTO_RESIZE_OFF); // Allow scrolling
        
        JScrollPane scrollPane = new JScrollPane(jTable1);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        
        mainCard.add(scrollPane, BorderLayout.CENTER);

        // --- BUTTONS ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);

        // 1. Mark Delivered Button
        JButton btnDeliver = new JButton("Mark as Delivered");
        btnDeliver.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnDeliver.setBackground(new Color(0, 166, 90)); // Green
        btnDeliver.setForeground(Color.WHITE);
        btnDeliver.setFocusPainted(false);
        btnDeliver.setPreferredSize(new Dimension(180, 40));
        btnDeliver.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        try { btnDeliver.setIcon(new ImageIcon(getClass().getResource("/save.png"))); } catch(Exception e){}
        btnDeliver.addActionListener(this::markDeliveredAction);

        // 2. Print Button
        JButton btnPrint = new JButton("Print Report");
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPrint.setBackground(new Color(108, 99, 255)); // Purple
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setFocusPainted(false);
        btnPrint.setPreferredSize(new Dimension(140, 40));
        btnPrint.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        try { btnPrint.setIcon(new ImageIcon(getClass().getResource("/print.png"))); } catch(Exception e){}
        btnPrint.addActionListener(e -> { try { jTable1.print(JTable.PrintMode.FIT_WIDTH); } catch(Exception ex){} });
        
        btnPanel.add(btnDeliver);
        btnPanel.add(btnPrint);
        mainCard.add(btnPanel, BorderLayout.SOUTH);

        add(mainCard, gbc);
    }

private void loadHistoryData() {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);

        try (Connection con = ConnectionProvider.getCon();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM transactions")) {

            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(rs.getString("id"));
                row.add(rs.getString("patientName"));
                row.add(rs.getString("hospitalName"));
                row.add(rs.getString("bloodGroup"));
                row.add(rs.getString("units"));
                row.add(rs.getString("date"));
                row.add(rs.getString("status"));
                model.addRow(row);
            }

            // --- FIX 1: Apply Style ---
            try { TableStyler.styleTable(jTable1); } catch (Exception e) {}

            // --- FIX 2: Enable Scrolling & Set Widths ---
            jTable1.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            
            // Set Column Widths (Index 0 is ID, 1 is Patient, etc.)
            jTable1.getColumnModel().getColumn(0).setPreferredWidth(150);  // ID
            jTable1.getColumnModel().getColumn(1).setPreferredWidth(200); // Patient Name (Wider)
            jTable1.getColumnModel().getColumn(2).setPreferredWidth(200); // Hospital Name (Wider)
            jTable1.getColumnModel().getColumn(3).setPreferredWidth(100); // Blood Group
            jTable1.getColumnModel().getColumn(4).setPreferredWidth(100); // Units
            jTable1.getColumnModel().getColumn(5).setPreferredWidth(150); // Date
            jTable1.getColumnModel().getColumn(6).setPreferredWidth(150); // Status

            // --- CUSTOM RENDERER (Color Coder + Centering) ---
            jTable1.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                    super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    
                    // Force Center Alignment
                    setHorizontalAlignment(JLabel.CENTER);
                    
                    String status = (String) table.getModel().getValueAt(row, 6); 
                    
                    if ("APPROVED".equalsIgnoreCase(status) || "DISPATCHED".equalsIgnoreCase(status)) {
                        setForeground(new Color(0, 128, 0)); // Green
                        setFont(new Font("Segoe UI", Font.BOLD, 12));
                    } else if ("DELIVERED".equalsIgnoreCase(status)) {
                        setForeground(new Color(0, 102, 204)); // Blue
                        setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    } else {
                        setForeground(Color.BLACK);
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
    private void markDeliveredAction(ActionEvent evt) {
        int row = jTable1.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a transaction to update.");
            return;
        }

        String id = jTable1.getValueAt(row, 0).toString();
        String currentStatus = jTable1.getValueAt(row, 6).toString();

        if (currentStatus.equalsIgnoreCase("DELIVERED")) {
            JOptionPane.showMessageDialog(this, "This order is already delivered!");
            return;
        }

        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement pst = con.prepareStatement("UPDATE transactions SET status = 'DELIVERED' WHERE id = ?")) {
            
            pst.setString(1, id);
            pst.executeUpdate();
            
            JOptionPane.showMessageDialog(this, "Status updated to DELIVERED.");
            loadHistoryData(); // Refresh table
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }
}