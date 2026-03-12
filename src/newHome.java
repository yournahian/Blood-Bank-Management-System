import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import Project.ConnectionProvider;

public class newHome extends JFrame {

    private JPanel centerPanel; 
    private CardLayout cardLayout; 
    
    // Dashboard Stats Labels
    private JLabel lblTotalDonors, lblTotalStock, lblPendingRequests, lblApprovedToday;

    // --- LIVE CHART DATASETS (Global so we can update them) ---
    private DefaultCategoryDataset stockDataset;
    private DefaultPieDataset genderDataset;
    private DefaultCategoryDataset areaDataset;

    public newHome() {
        setTitle("Blood Bank Management System");
        setSize(1366, 768); 
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Initialize Datasets
        stockDataset = new DefaultCategoryDataset();
        genderDataset = new DefaultPieDataset();
        areaDataset = new DefaultCategoryDataset();

        // Sidebar
        JScrollPane sidebarScroll = new JScrollPane(createSidebar());
        sidebarScroll.setBorder(null);
        sidebarScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sidebarScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(sidebarScroll, BorderLayout.WEST);

        // Center Panel
        cardLayout = new CardLayout();
        centerPanel = new JPanel(cardLayout);
        centerPanel.setBackground(new Color(245, 247, 251));
        
        // Dashboard
        JPanel dashboardWrapper = new JPanel(new BorderLayout());
        dashboardWrapper.add(createHeader("Dashboard Overview"), BorderLayout.NORTH);
        dashboardWrapper.add(createDashboardContent(), BorderLayout.CENTER);
        
        centerPanel.add(dashboardWrapper, "Dashboard");

        add(centerPanel, BorderLayout.CENTER);

        // Load Initial Data
        updateDashboardStats();
        refreshCharts(); 
    }

    // --- NAVIGATION LOGIC ---
    private void handleMenuClick(String menuName) {
        
        if(menuName.equals("Logout")) {
            int a = JOptionPane.showConfirmDialog(null, "Do you really want to logout?", "Select", JOptionPane.YES_NO_OPTION);
            if (a == 0) { setVisible(false); new login().setVisible(true); }
            return;
        }
        else if(menuName.equals("Exit Application")) {
            int a = JOptionPane.showConfirmDialog(null, "Do you really want to exit?", "Select", JOptionPane.YES_NO_OPTION);
            if (a == 0) { setVisible(false); System.exit(0); }                    
            return;
        }

        if(menuName.equals("Dashboard")) {
            // --- REFRESH EVERYTHING ---
            updateDashboardStats(); // Update Numbers
            refreshCharts();        // Update Graphs
            // --------------------------
            cardLayout.show(centerPanel, "Dashboard");
            return;
        }

        try {
            JPanel panelToShow = null;

            if(menuName.equals("Add New Donor")) panelToShow = new addNewDonorPanel(); 
            else if(menuName.equals("Update / Search")) panelToShow = new updateDetailsDonorPanel();
            else if(menuName.equals("All Donor Details")) panelToShow = new allDonorDetailsPanel(); 
            else if(menuName.equals("Check Expiry")) panelToShow = new checkStockExpiryPanel(); // Ensure JPanel
            else if(menuName.equals("Delete Donor")) panelToShow = new deleteDonorPanel();
            else if(menuName.equals("AI Supply Prediction")) panelToShow = new predictiveStockPanel(); // Ensure JPanel
            else if(menuName.equals("Request Blood")) panelToShow = new bloodRequestPanel(); // Ensure JPanel
            else if(menuName.equals("Delivery History")) panelToShow = new allDonorHistoryPanel(); // Ensure JPanel
            else if(menuName.equals("Generate ID Card")) panelToShow = new generateDonorCardPanel(); // Ensure JPanel
            else if(menuName.equals("Search by Location")) panelToShow = new searchBloodDonorLocationPanel(); 
            else if(menuName.equals("Search by Blood Group")) panelToShow = new searchBloodDonorBloodGroupPanel();
            else if(menuName.equals("Intelligent Matcher")) panelToShow = new smartDonorMatcherPanel();
            else if(menuName.equals("Manage Stock")) panelToShow = new stockManagementPanel();
            else if(menuName.equals("Help Desk / Chat")) panelToShow = new helpDeskPanel();
            
            if(panelToShow != null) {
                for(Component comp : centerPanel.getComponents()) {
                    if (comp.getName() != null && comp.getName().equals(menuName)) {
                        centerPanel.remove(comp);
                    }
                }
                panelToShow.setName(menuName); 
                centerPanel.add(panelToShow, menuName);
                cardLayout.show(centerPanel, menuName);
                centerPanel.revalidate();
                centerPanel.repaint();
            } 
            else {
                JOptionPane.showMessageDialog(this, "Screen '" + menuName + "' is not linked yet.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading screen: " + e.toString());
        }
    }

    // --- NEW METHOD: REFRESH CHARTS FROM DB ---
    private void refreshCharts() {
        // 1. Update Stock Bar Chart
        stockDataset.clear();
        try (Connection con = ConnectionProvider.getCon(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM stock")) {
            while (rs.next()) {
                stockDataset.addValue(rs.getInt("units"), "Units", rs.getString("bloodGroup"));
            }
        } catch (Exception e) {}

        // 2. Update Gender Pie Chart
        genderDataset.clear();
        try (Connection con = ConnectionProvider.getCon(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT gender, COUNT(*) FROM donor GROUP BY gender")) {
            while (rs.next()) {
                genderDataset.setValue(rs.getString("gender"), rs.getInt(2));
            }
        } catch (Exception e) {}

        // 3. Update Area Bar Chart
        areaDataset.clear();
        try (Connection con = ConnectionProvider.getCon(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT city, COUNT(*) FROM donor GROUP BY city")) {
            while (rs.next()) {
                areaDataset.addValue(rs.getInt(2), "Donors", rs.getString("city"));
            }
        } catch (Exception e) {}
    }

    // --- SIDEBAR DESIGN ---
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(230, 230, 230)));

        JLabel lblBrand = new JLabel(" Blood Bank");
        try { 
            ImageIcon icon = new ImageIcon(getClass().getResource("/Blood group.png"));
            Image img = icon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
            lblBrand.setIcon(new ImageIcon(img)); 
        } catch (Exception e) {}
        
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 20)); 
        lblBrand.setForeground(new Color(50, 50, 50));
        lblBrand.setBorder(new EmptyBorder(30, 15, 30, 0)); 
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblBrand);

        sidebar.add(createMenuButton("Dashboard", true)); 
        sidebar.add(Box.createVerticalStrut(10));

        sidebar.add(createCategoryLabel("DONORS"));
        sidebar.add(createMenuButton("Add New Donor", false)); 
        sidebar.add(createMenuButton("Update / Search", false));
        sidebar.add(createMenuButton("All Donor Details", false));
        sidebar.add(createMenuButton("Delete Donor", false));
        
        sidebar.add(createCategoryLabel("SEARCH & AI"));
        sidebar.add(createMenuButton("Search by Location", false));
        sidebar.add(createMenuButton("Search by Blood Group", false));
        sidebar.add(createMenuButton("Intelligent Matcher", false)); 
        
        sidebar.add(createCategoryLabel("STOCK"));       
        sidebar.add(createMenuButton("Manage Stock", false));
        sidebar.add(createMenuButton("Check Expiry", false)); 
        
        sidebar.add(createCategoryLabel("ANALYTICS"));        
        sidebar.add(createMenuButton("AI Supply Prediction", false)); 
        
        sidebar.add(createCategoryLabel("OPERATIONS"));
        sidebar.add(createMenuButton("Request Blood", false));
        sidebar.add(createMenuButton("Delivery History", false));
        sidebar.add(createMenuButton("Generate ID Card", false)); 
        // Chatbot button moved to header

        sidebar.add(createCategoryLabel("SYSTEM"));
        JButton btnLogout = createMenuButton("Logout", false);
        btnLogout.setForeground(new Color(220, 53, 69)); 
        sidebar.add(btnLogout);
        sidebar.add(createMenuButton("Exit Application", false));
        
        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

   
   // --- HEADER DESIGN ---
    private JPanel createHeader(String titleText) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(245, 247, 251)); 
        header.setBorder(new EmptyBorder(10, 20, 0, 20)); 
        
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(50, 50, 50));
        
        // --- CHAT BUTTON ---
        JButton btnChat = new JButton("Chat Assistant");
        btnChat.setBackground(new Color(108, 99, 255)); 
        btnChat.setForeground(Color.WHITE);
        btnChat.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnChat.putClientProperty(FlatClientProperties.STYLE, "arc: 15");
        
        // Add Robot Icon
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/robot.png"));
            // Resize it to look nice inside the button (24x24)
            Image img = icon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
            btnChat.setIcon(new ImageIcon(img));
            btnChat.setIconTextGap(10); // Space between robot and text
        } catch (Exception e) {
            // If image is missing, it will just show text. No crash.
        }
        
        // LINK TO DASHBOARD PANEL (Instead of Popup)
        btnChat.addActionListener(e -> {
            handleMenuClick("Help Desk / Chat"); 
        });

        header.add(title, BorderLayout.WEST);
        header.add(btnChat, BorderLayout.EAST);
        return header;
    }

    private JPanel createDashboardContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20)); 
        content.setBackground(new Color(245, 247, 251));
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        // 1. Stat Cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        cardsPanel.setBackground(new Color(245, 247, 251));
        cardsPanel.setPreferredSize(new Dimension(0, 120)); 

        lblTotalDonors = new JLabel("0");
        lblTotalStock = new JLabel("0");
        lblPendingRequests = new JLabel("0");
        lblApprovedToday = new JLabel("0");

        cardsPanel.add(createCard("Total Donors", lblTotalDonors, new Color(229, 231, 255), "/Add new.png"));
        cardsPanel.add(createCard("Stock Units", lblTotalStock, new Color(229, 255, 241), "/stock.png"));
        cardsPanel.add(createCard("Transactions", lblPendingRequests, new Color(255, 246, 229), "/Details.png"));
        cardsPanel.add(createCard("Locations", lblApprovedToday, new Color(255, 229, 236), "/Location.png"));

        // 2. All Charts
        JPanel allChartsPanel = new JPanel(new GridLayout(2, 1, 0, 20)); 
        allChartsPanel.setBackground(new Color(245, 247, 251));

        JPanel chartsRow1 = new JPanel(new GridLayout(1, 2, 20, 0));
        chartsRow1.setBackground(new Color(245, 247, 251));
        
        // Pass the GLOBAL dataset variables here
        ChartPanel stockPanel = new ChartPanel(createStockBarChart());
        styleChartPanel(stockPanel);
        chartsRow1.add(stockPanel);
        
        ChartPanel genderPanel = new ChartPanel(createGenderPieChart());
        styleChartPanel(genderPanel);
        chartsRow1.add(genderPanel);

        ChartPanel areaPanel = new ChartPanel(createAreaBarChart());
        styleChartPanel(areaPanel);

        allChartsPanel.add(chartsRow1);
        allChartsPanel.add(areaPanel);

        content.add(cardsPanel, BorderLayout.NORTH);
        content.add(allChartsPanel, BorderLayout.CENTER);

        return content;
    }

    // --- CHART CREATION (Uses Global Datasets) ---

    private JFreeChart createStockBarChart() {
        JFreeChart chart = ChartFactory.createBarChart("Stock Levels", "Group", "Units", stockDataset, PlotOrientation.VERTICAL, false, true, false);
        styleBarChart(chart, new Color(108, 99, 255));
        return chart;
    }
    private JFreeChart createGenderPieChart() {
        JFreeChart chart = ChartFactory.createPieChart("Donors by Gender", genderDataset, true, true, false);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setLabelBackgroundPaint(Color.WHITE);
        plot.setSectionPaint("Male", new Color(66, 133, 244));
        plot.setSectionPaint("Female", new Color(255, 105, 180));
        plot.setSectionPaint("Others", new Color(255, 193, 7));
        return chart;
    }
    private JFreeChart createAreaBarChart() {
        JFreeChart chart = ChartFactory.createBarChart("Donors by Area", "City", "Count", areaDataset, PlotOrientation.VERTICAL, false, true, false);
        styleBarChart(chart, new Color(0, 166, 90));
        return chart;
    }

    private void styleBarChart(JFreeChart chart, Color barColor) {
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(220, 220, 220));
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, barColor);
        renderer.setDrawBarOutline(false);
        renderer.setItemMargin(0.1);
        chart.setBackgroundPaint(Color.WHITE);
    }
    private void styleChartPanel(ChartPanel panel) {
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.putClientProperty(FlatClientProperties.STYLE, "arc: 20");
    }
    private JPanel createCard(String title, JLabel valueLabel, Color iconBgColor, String iconPath) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(15, 20, 15, 20));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 20");
        JLabel icon = new JLabel();
        try { icon.setIcon(new ImageIcon(getClass().getResource(iconPath))); } catch(Exception e) {}
        JPanel iconPanel = new JPanel(); iconPanel.setBackground(iconBgColor); iconPanel.add(icon);
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(Color.WHITE);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(new Color(50, 50, 50));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLbl.setForeground(Color.GRAY);
        textPanel.add(valueLabel); textPanel.add(titleLbl);
        card.add(textPanel, BorderLayout.CENTER); card.add(iconPanel, BorderLayout.EAST);
        return card;
    }
    private JLabel createCategoryLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(150, 150, 150)); 
        lbl.setBorder(new EmptyBorder(15, 30, 5, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }
    private JButton createMenuButton(String text, boolean isSelected) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(isSelected ? new Color(108, 99, 255) : new Color(80, 80, 80)); 
        btn.setBackground(Color.WHITE);
        btn.setBorder(new EmptyBorder(8, 30, 8, 0)); 
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(300, 35)); 
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setForeground(new Color(108, 99, 255)); }
            public void mouseExited(java.awt.event.MouseEvent evt) { 
                if(!isSelected && !text.equals("Logout")) btn.setForeground(new Color(80, 80, 80));
                else if (text.equals("Logout")) btn.setForeground(new Color(220, 53, 69));
            }
        });
        btn.addActionListener(e -> handleMenuClick(text));
        return btn;
    }
    private void updateDashboardStats() {
        try (Connection con = ConnectionProvider.getCon(); Statement st = con.createStatement()) {
            ResultSet rs1 = st.executeQuery("SELECT COUNT(*) FROM donor");
            if(rs1.next()) lblTotalDonors.setText(String.valueOf(rs1.getInt(1)));
            ResultSet rs2 = st.executeQuery("SELECT SUM(units) FROM stock");
            if(rs2.next()) lblTotalStock.setText(String.valueOf(rs2.getInt(1)));
            ResultSet rs3 = st.executeQuery("SELECT COUNT(*) FROM transactions");
            if(rs3.next()) lblPendingRequests.setText(String.valueOf(rs3.getInt(1)));
            ResultSet rs4 = st.executeQuery("SELECT COUNT(DISTINCT city) FROM donor");
            if(rs4.next()) lblApprovedToday.setText(String.valueOf(rs4.getInt(1)));
        } catch (Exception e) {}
    }

    public static void main(String args[]) {
        FlatLightLaf.setup();
        System.setProperty("sun.java2d.uiScale", "1.0");
        UIManager.put("Button.arc", 15);
        UIManager.put("Component.arc", 15);
        java.awt.EventQueue.invokeLater(() -> new newHome().setVisible(true));
    }
}