import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import net.proteanit.sql.DbUtils;
import Project.ConnectionProvider;
import java.util.Vector;

public class searchBloodDonorLocationPanel extends JPanel {

    private JTable jTable1;
    private JTextField txtSearch;

    public searchBloodDonorLocationPanel() {
        initComponents();
        loadData(""); // Load all data initially
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 251)); 

        // Main Card
        JPanel mainCard = new JPanel(new GridBagLayout());
        mainCard.setBackground(Color.WHITE);
        mainCard.setBorder(new EmptyBorder(30, 30, 30, 30));
        mainCard.putClientProperty(FlatClientProperties.STYLE, "arc: 20");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        // --- HEADER ---
        JLabel title = new JLabel("Search by Location");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(50, 50, 50));
        
        gbc.gridx = 0; gbc.gridy = 0;
        mainCard.add(title, gbc);

        // --- SEARCH BAR ---
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(Color.WHITE);
        
        JLabel lblIcon = new JLabel();
        try { lblIcon.setIcon(new ImageIcon(getClass().getResource("/Location.png"))); } catch(Exception e){}
        
        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(300, 40));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter City or Address...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Key Listener for Instant Search
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent evt) {
                loadData(txtSearch.getText().trim());
            }
        });
        
        searchPanel.add(lblIcon);
        searchPanel.add(txtSearch);
        
        gbc.gridy++;
        mainCard.add(searchPanel, gbc);
        
        // --- TABLE ---
        jTable1 = new JTable();
        jTable1.setRowHeight(30);
        jTable1.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        jTable1.setShowVerticalLines(false);
        
        JScrollPane scrollPane = new JScrollPane(jTable1);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230,230,230)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        gbc.gridy++; gbc.weighty = 1.0; // Take up remaining vertical space
        mainCard.add(scrollPane, gbc);

        // --- PRINT BUTTON ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);
        JButton btnPrint = new JButton("Print List");
        styleButton(btnPrint, new Color(108, 99, 255));
        btnPrint.addActionListener(e -> {
            try { jTable1.print(JTable.PrintMode.FIT_WIDTH); } catch(Exception ex){}
        });
        
        btnPanel.add(btnPrint);
        gbc.gridy++; gbc.weighty = 0;
        mainCard.add(btnPanel, gbc);

        // Add Card to Main Panel
        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.gridx = 0; mainGbc.gridy = 0;
        mainGbc.weightx = 1.0; mainGbc.weighty = 1.0;
        mainGbc.fill = GridBagConstraints.BOTH;
        mainGbc.insets = new Insets(20, 20, 20, 20); // Margin around card
        add(mainCard, mainGbc);
    }

    private void loadData(String location) {
        // Define Columns Manually
        String[] colNames = {"ID", "Name", "Father", "Mother", "DOB", "Phone", "Gender", "Email", "Blood Group", "City", "Address", "Date"};
        DefaultTableModel model = new DefaultTableModel(colNames, 0);
        jTable1.setModel(model);

        String query;
        if (location.isEmpty()) {
            query = "SELECT * FROM donor";
        } else {
            query = "SELECT * FROM donor WHERE city LIKE ? OR address LIKE ?";
        }

        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement pst = con.prepareStatement(query)) {
            
            if (!location.isEmpty()) {
                pst.setString(1, "%" + location + "%");
                pst.setString(2, "%" + location + "%");
            }
            
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Vector<String> row = new Vector<>();
                    row.add(rs.getString("donorId"));
                    row.add(rs.getString("name"));
                    row.add(rs.getString("fatherName"));
                    row.add(rs.getString("motherName"));
                    row.add(rs.getString("DOB"));
                    row.add(rs.getString("Phone")); // Fixes Phone Number display
                    row.add(rs.getString("gender"));
                    row.add(rs.getString("email"));
                    row.add(rs.getString("bloodGroup"));
                    row.add(rs.getString("city"));
                    row.add(rs.getString("address"));
                    row.add(rs.getString("dateOfDonation"));
                    model.addRow(row);
                }
            }

            // --- FIX: SCROLLBARS & STYLE ---
            try { TableStyler.styleTable(jTable1); } catch (Exception e) {}
            
            jTable1.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            JScrollPane parent = (JScrollPane) jTable1.getParent().getParent();
            parent.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

            // Set Widths
            for (int i = 0; i < jTable1.getColumnCount(); i++) {
                jTable1.getColumnModel().getColumn(i).setPreferredWidth(150);
                String colName = jTable1.getColumnName(i);
                if (colName.equals("Address") || colName.equals("Email")) {
                     jTable1.getColumnModel().getColumn(i).setPreferredWidth(250);
                }
            }
            
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    
    private void styleButton(JButton btn, Color bg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(120, 40));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
    }
}