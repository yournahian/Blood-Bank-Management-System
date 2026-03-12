import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import Project.ConnectionProvider;

public class bloodRequestPanel extends JPanel {

    private JTextField txtPatient, txtHospital, txtUnits;
    private JComboBox<String> comboBlood;

    public bloodRequestPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 251)); // Dashboard Grey

        // --- MAIN WHITE CARD ---
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(new EmptyBorder(40, 60, 40, 60));
        formCard.putClientProperty(FlatClientProperties.STYLE, "arc: 20"); // Rounded Corners

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 10, 15, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // --- HEADER ---
        // Icon (Optional, handles missing icon gracefully)
        JLabel iconLabel = new JLabel();
        try { 
            ImageIcon icon = new ImageIcon(getClass().getResource("/stock.png")); // Reusing stock icon
            iconLabel.setIcon(icon);
        } catch (Exception e) {}

        JLabel title = new JLabel("Emergency Blood Request");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(220, 53, 69)); // URGENY RED
        
        // Header Container
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.add(iconLabel);
        headerPanel.add(title);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formCard.add(headerPanel, gbc);
        
        // Warning Text
        JLabel subtitle = new JLabel("Request will be processed immediately if stock is available.");
        subtitle.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        subtitle.setForeground(Color.GRAY);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        
        gbc.gridy++;
        formCard.add(subtitle, gbc);

        gbc.gridy++;
        formCard.add(new JSeparator(), gbc);

        // --- FORM FIELDS (2 Columns) ---
        
        // Row 1: Patient Name
        gbc.gridy++; gbc.gridwidth = 1; gbc.gridx = 0;
        formCard.add(createLabel("Patient Name"), gbc);
        
        gbc.gridx = 1; 
        txtPatient = createTextField("Enter Patient Full Name");
        formCard.add(txtPatient, gbc);
        
        // Row 2: Hospital Name
        gbc.gridy++; gbc.gridx = 0;
        formCard.add(createLabel("Hospital / Clinic"), gbc);
        
        gbc.gridx = 1; 
        txtHospital = createTextField("Enter Hospital Name");
        formCard.add(txtHospital, gbc);
        
        // Row 3: Blood Group
        gbc.gridy++; gbc.gridx = 0;
        formCard.add(createLabel("Required Blood Group"), gbc);
        
        gbc.gridx = 1; 
        comboBlood = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"});
        comboBlood.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboBlood.setBackground(Color.WHITE);
        comboBlood.setPreferredSize(new Dimension(200, 40));
        formCard.add(comboBlood, gbc);
        
        // Row 4: Units
        gbc.gridy++; gbc.gridx = 0;
        formCard.add(createLabel("Units Needed"), gbc);
        
        gbc.gridx = 1; 
        txtUnits = createTextField("e.g. 2");
        formCard.add(txtUnits, gbc);

        // --- BUTTONS ---
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10); // Extra spacing before button
        
        JButton btnSubmit = new JButton("REQUEST BLOOD");
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnSubmit.setBackground(new Color(220, 53, 69)); // Urgency Red
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setPreferredSize(new Dimension(180, 30)); // Big Button
        btnSubmit.putClientProperty(FlatClientProperties.STYLE, "arc: 20"); // Very round
        btnSubmit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btnSubmit.addActionListener(this::submitAction);
        
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(btnSubmit);
        
        formCard.add(btnPanel, gbc);

        // Add to Main Panel
        add(formCard);
    }
    
    // --- HELPERS ---
    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text); 
        l.setFont(new Font("Segoe UI", Font.BOLD, 14)); 
        l.setForeground(new Color(80, 80, 80));
        return l;
    }
    
    private JTextField createTextField(String placeholder) {
        JTextField t = new JTextField(); 
        t.setFont(new Font("Segoe UI", Font.PLAIN, 14)); 
        t.setPreferredSize(new Dimension(280, 40)); // Taller field
        // Modern Placeholder Text
        t.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        t.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        return t;
    }

    // --- LOGIC (Unchanged, just secure) ---
    private void submitAction(ActionEvent evt) {
        String patient = txtPatient.getText();
        String hospital = txtHospital.getText();
        String group = (String) comboBlood.getSelectedItem();
        String unitStr = txtUnits.getText();

        if(patient.isEmpty() || hospital.isEmpty() || unitStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields."); return;
        }
        if (!unitStr.matches("^[0-9]+$")) {
            JOptionPane.showMessageDialog(this, "Units must be a number."); return;
        }
        int units = Integer.parseInt(unitStr);
        if(units <= 0) { JOptionPane.showMessageDialog(this, "Units must be > 0"); return; }

        try (Connection con = ConnectionProvider.getCon()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT units FROM stock WHERE bloodGroup = '" + group + "'");
            
            if (rs.next()) {
                int stock = rs.getInt("units");
                if (stock >= units) {
                    // Update Stock
                    PreparedStatement pst = con.prepareStatement("UPDATE stock SET units = units - ? WHERE bloodGroup = ?");
                    pst.setInt(1, units); pst.setString(2, group);
                    pst.executeUpdate();
                    
                    // Add Transaction
                    PreparedStatement pst2 = con.prepareStatement("INSERT INTO transactions (patientName, hospitalName, bloodGroup, units, date, status) VALUES (?, ?, ?, ?, ?, ?)");
                    pst2.setString(1, patient); pst2.setString(2, hospital); pst2.setString(3, group);
                    pst2.setInt(4, units); 
                    pst2.setString(5, LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                    pst2.setString(6, "APPROVED");
                    pst2.executeUpdate();
                    
                    JOptionPane.showMessageDialog(this, "Request Approved! Blood Dispatched.");
                    
                    // Clear Form
                    txtPatient.setText(""); txtHospital.setText(""); txtUnits.setText("");
                    
                    // If opened in a separate window (Kiosk mode), close it.
                    Window w = SwingUtilities.getWindowAncestor(this);
                    if (w != null && !(w instanceof JFrame && ((JFrame)w).getTitle().contains("Management System"))) {
                        // This detects if we are in the popup window (not the main dashboard)
                        w.dispose(); 
                        new login().setVisible(true); // Go back to login
                    }

                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient Stock. Available: " + stock);
                }
            }
        } catch (Exception e) { JOptionPane.showMessageDialog(this, e); }
    }
}