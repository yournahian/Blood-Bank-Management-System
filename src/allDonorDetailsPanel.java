import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import net.proteanit.sql.DbUtils;
import Project.ConnectionProvider;

public class allDonorDetailsPanel extends JPanel {

    private JTable jTable1;

    public allDonorDetailsPanel() {
        initComponents();
        loadData(); // Load data immediately when panel is created
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 251)); // Dashboard Grey

        // --- MAIN CARD ---
        JPanel mainCard = new JPanel(new BorderLayout(0, 20));
        mainCard.setBackground(Color.WHITE);
        mainCard.setBorder(new EmptyBorder(30, 30, 30, 30));
        mainCard.putClientProperty(FlatClientProperties.STYLE, "arc: 20");

        // Layout constraints for the card itself
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        // --- HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        
        JLabel title = new JLabel("All Donor Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(50, 50, 50));
        
        headerPanel.add(title, BorderLayout.WEST);
        
        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(230, 230, 230));
        
        JPanel headerContainer = new JPanel(new BorderLayout(0, 15));
        headerContainer.setBackground(Color.WHITE);
        headerContainer.add(headerPanel, BorderLayout.NORTH);
        headerContainer.add(sep, BorderLayout.SOUTH);

        mainCard.add(headerContainer, BorderLayout.NORTH);

        // --- TABLE ---
        jTable1 = new JTable();
        JScrollPane scrollPane = new JScrollPane(jTable1);
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); // Clean scrollpane
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        mainCard.add(scrollPane, BorderLayout.CENTER);

        // --- BUTTONS (Bottom Right) ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);

        JButton btnPrint = new JButton("Print List");
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPrint.setBackground(new Color(108, 99, 255)); // Modern Purple
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setFocusPainted(false);
        btnPrint.setPreferredSize(new Dimension(120, 40));
        btnPrint.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        try { btnPrint.setIcon(new ImageIcon(getClass().getResource("/print.png"))); } catch(Exception e){}
        
        btnPrint.addActionListener(this::printAction);
        
        btnPanel.add(btnPrint);
        mainCard.add(btnPanel, BorderLayout.SOUTH);

        // Add Card to Main Panel
        add(mainCard, gbc);
    }

 private void loadData() {
        try (Connection con = ConnectionProvider.getCon();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM donor")) {

            // 1. Load Data
            jTable1.setModel(DbUtils.resultSetToTableModel(rs));
            
            // --- HORIZONTAL SCROLLING FIX ---
            
            // A. Stop the table from squashing columns to fit the window
            jTable1.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            
            // B. Enable the Horizontal Scrollbar on the parent ScrollPane
            // (We find the ScrollPane by getting the parent of the table)
            JScrollPane parent = (JScrollPane) jTable1.getParent().getParent();
            parent.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            
            // C. Set minimum widths for columns so they look good
            // This loops through every column and makes it at least 150px wide
            for (int i = 0; i < jTable1.getColumnCount(); i++) {
                jTable1.getColumnModel().getColumn(i).setPreferredWidth(150);
                // Make "Address" and "Email" wider
                String colName = jTable1.getColumnName(i);
                if(colName.equalsIgnoreCase("address") || colName.equalsIgnoreCase("email")) {
                     jTable1.getColumnModel().getColumn(i).setPreferredWidth(250);
                }
            }
            // --------------------------------

            // 2. Apply Modern Styling (Optional, if you have TableStyler)
            try { TableStyler.styleTable(jTable1); } catch (Exception e) {}

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    private void printAction(ActionEvent evt) {
        try {
            jTable1.print(JTable.PrintMode.FIT_WIDTH);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }
}