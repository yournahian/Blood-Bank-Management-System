import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.text.SimpleDateFormat;
import com.toedter.calendar.JDateChooser;
import Project.ConnectionProvider;

public class updateDetailsDonorPanel extends JPanel {

    // Components
    private JTextField txtSearchId;
    private JTextField txtName, txtFather, txtMother, txtPhone, txtEmail, txtCity;
    private JTextArea txtAddress;
    private JTextField txtGender, txtBloodGroup; 
    private JDateChooser dateChooser;
    private JButton btnSearch, btnUpdate, btnReset, btnMap;

    // --- SNAPSHOT VARIABLES (To track changes) ---
    private String origName = "", origFather = "", origMother = "", origPhone = "", 
                   origEmail = "", origCity = "", origAddress = "", origGender = "", 
                   origBlood = "", origDob = "";
    private boolean isDataLoaded = false; // To know if we are currently editing someone

    public updateDetailsDonorPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new GridBagLayout()); 
        setBackground(new Color(245, 247, 251)); 

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(new EmptyBorder(30, 50, 30, 50)); 
        formCard.putClientProperty(FlatClientProperties.STYLE, "arc: 20");
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // HEADER
        JLabel title = new JLabel("Update Donor Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(50, 50, 50));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        formCard.add(title, gbc);
        
        JSeparator sep = new JSeparator();
        gbc.gridy++;
        formCard.add(sep, gbc);

        // SEARCH SECTION
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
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
        
        gbc.gridy++;
        formCard.add(searchPanel, gbc);
        
        JSeparator sep2 = new JSeparator();
        gbc.gridy++;
        formCard.add(sep2, gbc);

        // FORM FIELDS
        gbc.gridy++; gbc.gridwidth = 1;
        
        gbc.gridx = 0; formCard.add(createLabel("Full Name"), gbc);
        gbc.gridx = 1; txtName = createTextField(); formCard.add(txtName, gbc);
        
        gbc.gridx = 2; formCard.add(createLabel("Father Name"), gbc);
        gbc.gridx = 3; txtFather = createTextField(); formCard.add(txtFather, gbc);
        
        gbc.gridy++; 
        gbc.gridx = 0; formCard.add(createLabel("Mother Name"), gbc);
        gbc.gridx = 1; txtMother = createTextField(); formCard.add(txtMother, gbc);
        
        gbc.gridx = 2; formCard.add(createLabel("Date of Birth"), gbc);
        gbc.gridx = 3; 
        dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("dd-MM-yyyy");
        dateChooser.setPreferredSize(new Dimension(200, 35));
        dateChooser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formCard.add(dateChooser, gbc);

        gbc.gridy++; 
        gbc.gridx = 0; formCard.add(createLabel("Phone No"), gbc);
        gbc.gridx = 1; txtPhone = createTextField(); formCard.add(txtPhone, gbc);
        
        gbc.gridx = 2; formCard.add(createLabel("Gender"), gbc);
        gbc.gridx = 3; txtGender = createTextField(); formCard.add(txtGender, gbc);

        gbc.gridy++; 
        gbc.gridx = 0; formCard.add(createLabel("Email"), gbc);
        gbc.gridx = 1; txtEmail = createTextField(); formCard.add(txtEmail, gbc);
        
        gbc.gridx = 2; formCard.add(createLabel("Blood Group"), gbc);
        gbc.gridx = 3; txtBloodGroup = createTextField(); formCard.add(txtBloodGroup, gbc);

        gbc.gridy++; 
        gbc.gridx = 0; formCard.add(createLabel("City"), gbc);
        gbc.gridx = 1; txtCity = createTextField(); formCard.add(txtCity, gbc);
        
        gbc.gridx = 2; gbc.anchor = GridBagConstraints.NORTHWEST;
        formCard.add(createLabel("Address"), gbc);
        
        gbc.gridx = 3; gbc.fill = GridBagConstraints.BOTH;
        txtAddress = new JTextArea(3, 20);
        txtAddress.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtAddress.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        txtAddress.setLineWrap(true);
        formCard.add(new JScrollPane(txtAddress), gbc);
        
        gbc.fill = GridBagConstraints.HORIZONTAL; 
        gbc.anchor = GridBagConstraints.CENTER;

        // BUTTONS
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 4;
        gbc.insets = new Insets(30, 10, 10, 10);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        btnPanel.setBackground(Color.WHITE);
        
        btnMap = new JButton("Show on Map");
        styleButton(btnMap, new Color(255, 193, 7), Color.BLACK);
       // try { btnMap.setIcon(new ImageIcon(getClass().getResource("/Location.png"))); } catch(Exception e){}
        btnMap.addActionListener(this::mapAction);
        
        btnUpdate = new JButton("Update");
        styleButton(btnUpdate, new Color(108, 99, 255), Color.WHITE);
        btnUpdate.addActionListener(this::updateAction);
        
        btnReset = new JButton("Reset");
        styleButton(btnReset, new Color(220, 220, 220), Color.BLACK);
        btnReset.addActionListener(this::resetAction);
        
        btnPanel.add(btnMap);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnReset);
        
        formCard.add(btnPanel, gbc);
        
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
    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setPreferredSize(new Dimension(140, 40));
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

        // --- CHECK FOR UNSAVED CHANGES ---
        if (isDataLoaded && hasUnsavedChanges()) {
            int choice = JOptionPane.showConfirmDialog(this, 
                "You have unsaved changes for the current donor.\nDo you want to discard them and search for a new ID?",
                "Unsaved Changes", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
            if (choice == JOptionPane.NO_OPTION) {
                return; // Cancel search, let user save
            }
        }

        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement pst = con.prepareStatement("SELECT * FROM donor WHERE donorId = ?")) {
            
            pst.setString(1, id);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                // Load Data
                txtName.setText(rs.getString("name"));
                txtFather.setText(rs.getString("fatherName"));
                txtMother.setText(rs.getString("motherName"));
                txtPhone.setText(rs.getString("Phone"));
                txtEmail.setText(rs.getString("email"));
                txtCity.setText(rs.getString("city"));
                txtAddress.setText(rs.getString("address"));
                txtGender.setText(rs.getString("gender"));
                txtBloodGroup.setText(rs.getString("bloodGroup"));
                
                String dobStr = rs.getString("DOB");
                try {
                    java.util.Date date = new SimpleDateFormat("dd-MM-yyyy").parse(dobStr);
                    dateChooser.setDate(date);
                } catch (Exception e) {}

                // --- TAKE SNAPSHOT (Save original values) ---
                saveSnapshot(dobStr);
                isDataLoaded = true; 
                
                // FIX: DO NOT LOCK THE ID FIELD
                // txtSearchId.setEditable(false); <--- REMOVED THIS LINE
                
            } else {
                JOptionPane.showMessageDialog(this, "Donor ID not found.");
                isDataLoaded = false;
                resetFields();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    private void updateAction(ActionEvent evt) {
        String id = txtSearchId.getText();
        if (!isDataLoaded || id.isEmpty()) return;

        String name = txtName.getText();
        // ... (Gather all data) ...
        String father = txtFather.getText();
        String mother = txtMother.getText();
        String phone = txtPhone.getText();
        String email = txtEmail.getText();
        String city = txtCity.getText();
        String address = txtAddress.getText();
        String gender = txtGender.getText();
        String blood = txtBloodGroup.getText();
        
        SimpleDateFormat dFormat = new SimpleDateFormat("dd-MM-yyyy");
        String dob = "";
        if (dateChooser.getDate() != null) dob = dFormat.format(dateChooser.getDate());
        else { JOptionPane.showMessageDialog(this, "Date required"); return; }

        String query = "UPDATE donor SET name=?, fatherName=?, motherName=?, DOB=?, Phone=?, gender=?, email=?, bloodGroup=?, city=?, address=? WHERE donorId=?";
        
        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement pst = con.prepareStatement(query)) {
            
            pst.setString(1, name);
            pst.setString(2, father);
            pst.setString(3, mother);
            pst.setString(4, dob);
            pst.setString(5, phone);
            pst.setString(6, gender);
            pst.setString(7, email);
            pst.setString(8, blood);
            pst.setString(9, city);
            pst.setString(10, address);
            pst.setInt(11, Integer.parseInt(id));
            
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Successfully Updated!");
            
            // Update the snapshot to the NEW values (so warning doesn't show)
            saveSnapshot(dob);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }
    
    // --- HELPER: Save Original Values ---
    private void saveSnapshot(String dob) {
        origName = txtName.getText();
        origFather = txtFather.getText();
        origMother = txtMother.getText();
        origPhone = txtPhone.getText();
        origEmail = txtEmail.getText();
        origCity = txtCity.getText();
        origAddress = txtAddress.getText();
        origGender = txtGender.getText();
        origBlood = txtBloodGroup.getText();
        origDob = dob;
    }

    // --- HELPER: Check for Changes ---
    private boolean hasUnsavedChanges() {
        String currentDob = "";
        if (dateChooser.getDate() != null) {
            currentDob = new SimpleDateFormat("dd-MM-yyyy").format(dateChooser.getDate());
        }
        
        return !txtName.getText().equals(origName) ||
               !txtFather.getText().equals(origFather) ||
               !txtMother.getText().equals(origMother) ||
               !txtPhone.getText().equals(origPhone) ||
               !txtEmail.getText().equals(origEmail) ||
               !txtCity.getText().equals(origCity) ||
               !txtAddress.getText().equals(origAddress) ||
               !txtGender.getText().equals(origGender) ||
               !txtBloodGroup.getText().equals(origBlood) ||
               !currentDob.equals(origDob);
    }

    private void mapAction(ActionEvent evt) {
        String addr = txtAddress.getText();
        String city = txtCity.getText();
        if(addr.isEmpty() || city.isEmpty()) return;
        try {
            String full = (addr + ", " + city).replace(" ", "+");
            java.awt.Desktop.getDesktop().browse(java.net.URI.create("https://www.google.com/maps/search/?api=1&query=" + full));
        } catch(Exception e) { JOptionPane.showMessageDialog(this, e); }
    }

    private void resetAction(ActionEvent evt) {
        // If they click reset, clear everything including the ID search
        txtSearchId.setText("");
        resetFields();
        isDataLoaded = false;
    }
    
    private void resetFields() {
        txtName.setText(""); txtFather.setText(""); txtMother.setText("");
        txtPhone.setText(""); txtEmail.setText(""); txtCity.setText("");
        txtAddress.setText(""); txtGender.setText(""); txtBloodGroup.setText("");
        dateChooser.setDate(null);
    }
}