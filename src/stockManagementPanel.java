import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import net.proteanit.sql.DbUtils;
import Project.ConnectionProvider;

public class stockManagementPanel extends JPanel {

    private JTable jTable1;
    private JComboBox<String> comboBlood;
    private JTextField txtUnits;

    public stockManagementPanel() {
        initComponents();
        loadStockData(); // Load table immediately
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 251)); 

        // --- MAIN CARD ---
        JPanel mainCard = new JPanel(new BorderLayout(0, 20));
        mainCard.setBackground(Color.WHITE);
        mainCard.setBorder(new EmptyBorder(30, 40, 30, 40));
        mainCard.putClientProperty(FlatClientProperties.STYLE, "arc: 20");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0; gbc.weighty = 1.0;

        // --- HEADER ---
        JLabel title = new JLabel("Manage Blood Stock");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(50, 50, 50));
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(new JSeparator(), BorderLayout.SOUTH);
        
        mainCard.add(headerPanel, BorderLayout.NORTH);

        // --- CONTENT SPLIT (Top: Actions, Bottom: Table) ---
        JPanel contentPanel = new JPanel(new BorderLayout(0, 30));
        contentPanel.setBackground(Color.WHITE);

        // 1. ACTION PANEL (The Input Form)
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        actionPanel.setBackground(new Color(248, 249, 250)); // Slight grey box
        actionPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));
        actionPanel.putClientProperty(FlatClientProperties.STYLE, "arc: 15");

        // Components for Action
        JLabel lblGroup = createLabel("Blood Group:");
        comboBlood = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"});
        styleComboBox(comboBlood);
        
        JLabel lblUnits = createLabel("Units:");
        txtUnits = new JTextField();
        styleTextField(txtUnits);
        
        JButton btnInc = new JButton("Increase (+)");
        styleButton(btnInc, new Color(0, 166, 90), Color.WHITE); // Green
        btnInc.addActionListener(e -> updateStock("INCREASE"));
        
        JButton btnDec = new JButton("Decrease (-)");
        styleButton(btnDec, new Color(220, 53, 69), Color.WHITE); // Red
        btnDec.addActionListener(e -> updateStock("DECREASE"));

        actionPanel.add(lblGroup);
        actionPanel.add(comboBlood);
        actionPanel.add(lblUnits);
        actionPanel.add(txtUnits);
        actionPanel.add(btnInc);
        actionPanel.add(btnDec);

        contentPanel.add(actionPanel, BorderLayout.NORTH);

        // 2. TABLE PANEL
        jTable1 = new JTable();
        jTable1.setRowHeight(35);
        jTable1.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        jTable1.setShowVerticalLines(false);
        
        JScrollPane scrollPane = new JScrollPane(jTable1);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230,230,230)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        
        mainCard.add(contentPanel, BorderLayout.CENTER);

        // Print Button (Bottom)
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(Color.WHITE);
        JButton btnPrint = new JButton("Print Report");
        styleButton(btnPrint, new Color(108, 99, 255), Color.WHITE);
        btnPrint.addActionListener(e -> { try { jTable1.print(); } catch(Exception ex){} });
        footer.add(btnPrint);
        
        mainCard.add(footer, BorderLayout.SOUTH);

        add(mainCard, gbc);
    }

    // --- LOGIC ---
    
    private void loadStockData() {
        try (Connection con = ConnectionProvider.getCon();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM stock")) {
            
            jTable1.setModel(DbUtils.resultSetToTableModel(rs));
            try { TableStyler.styleTable(jTable1); } catch (Exception e) {}
            // Center align the units column
            DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
            centerRenderer.setHorizontalAlignment(JLabel.CENTER);
            jTable1.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

private void updateStock(String operation) {
        String group = (String) comboBlood.getSelectedItem();
        String unitStr = txtUnits.getText().trim();
        
        // --- Validation ---
        if (!unitStr.matches("^[0-9]+$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive number.");
            return;
        }
        
        int units = Integer.parseInt(unitStr);
        if (units <= 0) {
            JOptionPane.showMessageDialog(this, "Units must be greater than 0.");
            return;
        }

        try (Connection con = ConnectionProvider.getCon()) {
            
            // --- STEP 1: CHECK STOCK (For Decrease) ---
            // We use a separate try-block here to ensure this 'READ' operation 
            // is fully CLOSED before we attempt the 'WRITE' operation below.
            if (operation.equals("DECREASE")) {
                try (Statement st = con.createStatement();
                     ResultSet rs = st.executeQuery("SELECT units FROM stock WHERE bloodGroup = '" + group + "'")) {
                    
                    if (rs.next()) {
                        int current = rs.getInt("units");
                        if (current < units) {
                            JOptionPane.showMessageDialog(this, "Not enough stock! Current: " + current);
                            return; // Stop execution if not enough stock
                        }
                    }
                } // <--- 'st' and 'rs' close HERE, releasing the read lock.
            }

            // --- STEP 2: UPDATE DATABASE ---
            String query = (operation.equals("INCREASE")) 
                ? "UPDATE stock SET units = units + ? WHERE bloodGroup = ?"
                : "UPDATE stock SET units = units - ? WHERE bloodGroup = ?";

            try (PreparedStatement pst = con.prepareStatement(query)) {
                pst.setInt(1, units);
                pst.setString(2, group);
                pst.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Stock Updated Successfully!");
                txtUnits.setText(""); // Clear input
                
                // Refresh the table to show new values
                loadStockData();      
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    // --- STYLES ---
    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(80, 80, 80));
        return lbl;
    }
    private void styleTextField(JTextField txt) {
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txt.setPreferredSize(new Dimension(100, 35));
    }
    private void styleComboBox(JComboBox box) {
        box.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        box.setPreferredSize(new Dimension(80, 35));
        box.setBackground(Color.WHITE);
    }
    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setPreferredSize(new Dimension(130, 35));
        btn.setFocusPainted(false);
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
    }
}