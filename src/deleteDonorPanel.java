import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import Project.ConnectionProvider;

public class deleteDonorPanel extends JPanel {

    // Components
    private JTextField txtSearchId;
    private JTextField txtName, txtFather, txtMother, txtPhone, txtEmail, txtCity, txtAddress, txtGender, txtBloodGroup, txtDOB;
    private JButton btnSearch, btnDelete, btnReset;
    
    // Flag to ensure a valid donor is loaded before deleting
    private boolean isDataLoaded = false;

    public deleteDonorPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new GridBagLayout()); 
        setBackground(new Color(245, 247, 251)); 

        // Main Card
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(new EmptyBorder(40, 50, 40, 50)); 
        formCard.putClientProperty(FlatClientProperties.STYLE, "arc: 20");
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15); 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // --- HEADER ---
        JLabel title = new JLabel("Delete Donor");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(220, 53, 69)); // Red title for caution
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        formCard.add(title, gbc);
        
        JSeparator sep = new JSeparator();
        gbc.gridy++;
        formCard.add(sep, gbc);

        // --- SEARCH BAR ---
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        searchPanel.setBackground(Color.WHITE);
        
        JLabel lblSearch = createLabel("Enter Donor ID:");
        txtSearchId = createTextField();
        txtSearchId.setPreferredSize(new Dimension(150, 35));
        
        btnSearch = new JButton("Search");
        styleButton(btnSearch, new Color(70, 130, 180), Color.WHITE);
        btnSearch.addActionListener(this::searchAction);
        
        searchPanel.add(lblSearch);
        searchPanel.add(txtSearchId);
        searchPanel.add(btnSearch);
        
        gbc.gridy++; gbc.gridwidth = 4;
        formCard.add(searchPanel, gbc);
        
        JSeparator sep2 = new JSeparator();
        gbc.gridy++;
        formCard.add(sep2, gbc);

        // --- READ-ONLY FORM GRID (2 Columns) ---
        // We make fields uneditable so users confirm identity before deleting
        
        // Row 1
        gbc.gridy++; gbc.gridwidth = 1;
        
        gbc.gridx = 0; formCard.add(createLabel("Full Name"), gbc);
        gbc.gridx = 1; txtName = createReadOnlyField(); formCard.add(txtName, gbc);
        
        gbc.gridx = 2; formCard.add(createLabel("Father Name"), gbc);
        gbc.gridx = 3; txtFather = createReadOnlyField(); formCard.add(txtFather, gbc);
        
        // Row 2
        gbc.gridy++; 
        gbc.gridx = 0; formCard.add(createLabel("Mother Name"), gbc);
        gbc.gridx = 1; txtMother = createReadOnlyField(); formCard.add(txtMother, gbc);
        
        gbc.gridx = 2; formCard.add(createLabel("Date of Birth"), gbc);
        gbc.gridx = 3; txtDOB = createReadOnlyField(); formCard.add(txtDOB, gbc);

        // Row 3
        gbc.gridy++; 
        gbc.gridx = 0; formCard.add(createLabel("Phone No"), gbc);
        gbc.gridx = 1; txtPhone = createReadOnlyField(); formCard.add(txtPhone, gbc);
        
        gbc.gridx = 2; formCard.add(createLabel("Gender"), gbc);
        gbc.gridx = 3; txtGender = createReadOnlyField(); formCard.add(txtGender, gbc);

        // Row 4
        gbc.gridy++; 
        gbc.gridx = 0; formCard.add(createLabel("Email"), gbc);
        gbc.gridx = 1; txtEmail = createReadOnlyField(); formCard.add(txtEmail, gbc);
        
        gbc.gridx = 2; formCard.add(createLabel("Blood Group"), gbc);
        gbc.gridx = 3; txtBloodGroup = createReadOnlyField(); formCard.add(txtBloodGroup, gbc);

        // Row 5
        gbc.gridy++; 
        gbc.gridx = 0; formCard.add(createLabel("City"), gbc);
        gbc.gridx = 1; txtCity = createReadOnlyField(); formCard.add(txtCity, gbc);
        
        gbc.gridx = 2; formCard.add(createLabel("Address"), gbc);
        gbc.gridx = 3; txtAddress = createReadOnlyField(); formCard.add(txtAddress, gbc);
        
        // Restore constraints
        gbc.fill = GridBagConstraints.HORIZONTAL; 
        gbc.anchor = GridBagConstraints.CENTER;

        // --- BUTTONS ---
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 4;
        gbc.insets = new Insets(30, 10, 10, 10);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        btnPanel.setBackground(Color.WHITE);
        
        btnDelete = new JButton("Delete Record");
        styleButton(btnDelete, new Color(220, 53, 69), Color.WHITE); // Bright Red
        btnDelete.setEnabled(false); // Disabled until search finds someone
        btnDelete.addActionListener(this::deleteAction);
        
        btnReset = new JButton("Reset");
        styleButton(btnReset, new Color(220, 220, 220), Color.BLACK);
        btnReset.addActionListener(this::resetAction);
        
        btnPanel.add(btnDelete);
        btnPanel.add(btnReset);
        
        formCard.add(btnPanel, gbc);

        // Add Card to Main Panel
        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.gridx = 0; mainGbc.gridy = 0;
        add(formCard, mainGbc);
    }

    // --- HELPERS ---
    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(80, 80, 80));
        return lbl;
    }
    private JTextField createTextField() {
        JTextField txt = new JTextField();
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txt.setPreferredSize(new Dimension(200, 35));
        return txt;
    }
    private JTextField createReadOnlyField() {
        JTextField txt = createTextField();
        txt.setEditable(false); // User cannot edit these
        txt.setBackground(new Color(245, 245, 245)); // Light grey background
        return txt;
    }
    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setPreferredSize(new Dimension(150, 40));
        btn.setFocusPainted(false);
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
    }

    // --- LOGIC ---

    private void searchAction(ActionEvent evt) {
        String id = txtSearchId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Donor ID.");
            return;
        }

        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement pst = con.prepareStatement("SELECT * FROM donor WHERE donorId = ?")) {
            
            pst.setString(1, id);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                txtName.setText(rs.getString("name"));
                txtFather.setText(rs.getString("fatherName"));
                txtMother.setText(rs.getString("motherName"));
                txtDOB.setText(rs.getString("DOB"));
                txtPhone.setText(rs.getString("Phone"));
                txtEmail.setText(rs.getString("email"));
                txtCity.setText(rs.getString("city"));
                txtAddress.setText(rs.getString("address"));
                txtGender.setText(rs.getString("gender"));
                txtBloodGroup.setText(rs.getString("bloodGroup"));
                
                txtSearchId.setEditable(false); // Lock ID search
                btnDelete.setEnabled(true); // Unlock delete button
                isDataLoaded = true;
            } else {
                JOptionPane.showMessageDialog(this, "Donor ID not found.");
                resetFields();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    private void deleteAction(ActionEvent evt) {
        if (!isDataLoaded) return;
        
        // WARNING CONFIRMATION
        int a = JOptionPane.showConfirmDialog(this, "Are you sure you want to DELETE this donor?", "Select", JOptionPane.YES_NO_OPTION);
        
        if (a == 0) {
            String id = txtSearchId.getText();
            try (Connection con = ConnectionProvider.getCon();
                 PreparedStatement pst = con.prepareStatement("DELETE FROM donor WHERE donorId = ?")) {
                
                pst.setString(1, id);
                pst.executeUpdate();
                
                JOptionPane.showMessageDialog(this, "Successfully Deleted!");
                resetAction(null);
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e);
            }
        }
    }

    private void resetAction(ActionEvent evt) {
        txtSearchId.setText("");
        txtSearchId.setEditable(true);
        resetFields();
        btnDelete.setEnabled(false);
        isDataLoaded = false;
    }
    
    private void resetFields() {
        txtName.setText(""); txtFather.setText(""); txtMother.setText("");
        txtDOB.setText(""); txtPhone.setText(""); txtEmail.setText(""); 
        txtCity.setText(""); txtAddress.setText(""); txtGender.setText(""); txtBloodGroup.setText("");
    }
}