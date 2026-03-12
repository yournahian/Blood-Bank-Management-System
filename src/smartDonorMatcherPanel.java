import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import Project.ConnectionProvider;

public class smartDonorMatcherPanel extends JPanel {

    private JComboBox<String> comboGroup;
    private JTextField txtCity;
    private JTable jTable1;

    public smartDonorMatcherPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 251)); 

        // --- MAIN CARD ---
        JPanel mainCard = new JPanel(new GridBagLayout());
        mainCard.setBackground(Color.WHITE);
        mainCard.setBorder(new EmptyBorder(30, 30, 30, 30));
        mainCard.putClientProperty(FlatClientProperties.STYLE, "arc: 20");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        // --- HEADER ---
        JLabel title = new JLabel("Intelligent Donor Matcher (AI)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(50, 50, 50));
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        mainCard.add(title, gbc);
        
        JSeparator sep = new JSeparator();
        gbc.gridy++;
        mainCard.add(sep, gbc);

        // --- INPUTS (Row 2) ---
        gbc.gridy++; gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 1. Patient Group
        mainCard.add(createLabel("Patient Blood Group:"), gbc);
        
        gbc.gridx = 1;
        comboGroup = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"});
        styleComponent(comboGroup);
        mainCard.add(comboGroup, gbc);

        // 2. Patient City
        gbc.gridx = 2;
        mainCard.add(createLabel("Patient City:"), gbc);
        
        gbc.gridx = 3;
        txtCity = new JTextField();
        styleComponent(txtCity);
        txtCity.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "e.g. Dhaka");
        mainCard.add(txtCity, gbc);

        // --- SEARCH BUTTON (Row 3) ---
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        
        JButton btnFind = new JButton("Find Best Match");
        btnFind.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnFind.setBackground(new Color(108, 99, 255)); // Modern Purple
        btnFind.setForeground(Color.WHITE);
        btnFind.setFocusPainted(false);
        btnFind.setPreferredSize(new Dimension(170, 40));
        btnFind.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        try { btnFind.setIcon(new ImageIcon(getClass().getResource("/search1.png"))); } catch(Exception e){}
        
        btnFind.addActionListener(this::findMatchAction);
        mainCard.add(btnFind, gbc);

        // --- TABLE (Row 4) ---
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 4;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0; // Let table expand

        jTable1 = new JTable();
        jTable1.setRowHeight(35);
        jTable1.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        jTable1.setShowVerticalLines(false);
        
        JScrollPane scrollPane = new JScrollPane(jTable1);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230,230,230)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        mainCard.add(scrollPane, gbc);

        // Add Card to Main
        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.gridx = 0; mainGbc.gridy = 0;
        mainGbc.weightx = 1.0; mainGbc.weighty = 1.0;
        mainGbc.fill = GridBagConstraints.BOTH;
        mainGbc.insets = new Insets(20, 20, 20, 20);
        add(mainCard, mainGbc);
    }

    // --- LOGIC ---
    private void findMatchAction(ActionEvent evt) {
        String pGroup = (String) comboGroup.getSelectedItem();
        String pCity = txtCity.getText().trim();
        
        DefaultTableModel model = new DefaultTableModel(new String[]{"Match Score", "Donor Name", "Group", "Location", "Last Donated", "AI Recommendation"}, 0);
        jTable1.setModel(model);
        
        // 1. List to hold rankable donors
        List<Object[]> donorList = new ArrayList<>();
        String sql = getCompatibilityQuery(pGroup);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        LocalDate today = LocalDate.now();

        try (Connection con = ConnectionProvider.getCon();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int score = 0;
                String recommendation = "";
                
                // Factor 1: Eligibility (50 pts)
                String lastDateStr = rs.getString("dateOfDonation");
                long daysSince = 999;
                if (lastDateStr != null && !lastDateStr.isEmpty()) {
                    try {
                        LocalDate lastDate = LocalDate.parse(lastDateStr, formatter);
                        daysSince = ChronoUnit.DAYS.between(lastDate, today);
                        if (daysSince > 90) { score += 50; recommendation += "Eligible. "; }
                        else { recommendation += "WAIT (" + (90 - daysSince) + " days). "; }
                        try { TableStyler.styleTable(jTable1); } catch (Exception e) {}
                    } catch (Exception e) {}
                } else {
                    score += 50; recommendation += "Fresh Donor. ";
                }

                // Factor 2: Location (30 pts)
                String dCity = rs.getString("city");
                if (pCity.equalsIgnoreCase(dCity)) {
                    score += 30; recommendation += "Nearby. ";
                }

                // Factor 3: Exact Blood Match (20 pts)
                String dGroup = rs.getString("bloodGroup");
                if (pGroup.equalsIgnoreCase(dGroup)) {
                    score += 20;
                }

                donorList.add(new Object[]{
                    score, rs.getString("name"), dGroup, dCity, 
                    (daysSince == 999) ? "Never" : daysSince + " Days", recommendation
                });
            }

            // 2. Sort by Score (Highest First)
            Collections.sort(donorList, (o1, o2) -> ((Integer)o2[0]).compareTo((Integer)o1[0]));

            // 3. Add to Table
            for (Object[] row : donorList) {
                row[0] = row[0] + "%"; // Add percent symbol
                model.addRow(row);
            }
            
            // Style the Score Column to look cool
            jTable1.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                    super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    setFont(new Font("Segoe UI", Font.BOLD, 14));
                    setForeground(new Color(0, 128, 0)); // Green text for score
                    setHorizontalAlignment(CENTER);
                    return this;
                }
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    private String getCompatibilityQuery(String group) {
        if(group.equals("A+")) return "select * from donor where bloodGroup in ('A+', 'A-', 'O+', 'O-')";
        if(group.equals("A-")) return "select * from donor where bloodGroup in ('A-', 'O-')";
        if(group.equals("B+")) return "select * from donor where bloodGroup in ('B+', 'B-', 'O+', 'O-')";
        if(group.equals("B-")) return "select * from donor where bloodGroup in ('B-', 'O-')";
        if(group.equals("O+")) return "select * from donor where bloodGroup in ('O+', 'O-')";
        if(group.equals("O-")) return "select * from donor where bloodGroup = 'O-'";
        if(group.equals("AB+")) return "select * from donor"; 
        if(group.equals("AB-")) return "select * from donor where bloodGroup in ('AB-', 'A-', 'B-', 'O-')";
        return "";
    }

    // --- HELPERS ---
    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(80, 80, 80));
        return lbl;
    }
    private void styleComponent(JComponent comp) {
        comp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comp.setPreferredSize(new Dimension(200, 40));
        comp.setBackground(Color.WHITE);
    }
}