import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import com.toedter.calendar.JDateChooser;
import Project.ConnectionProvider;
import Project.EmailProvider;

public class addNewDonorPanel extends JPanel {

    // Components
    private JLabel lblIdDisplay;
    private JTextField txtName, txtFather, txtMother, txtPhone, txtEmail, txtCity;
    private JTextArea txtAddress;
    private JComboBox<String> comboGender, comboBlood;
    private JDateChooser dateChooser;

    public addNewDonorPanel() {
        initComponents();
        loadNextDonorId();
    }

    private void initComponents() {
        // 1. Main Panel Setup
        setLayout(new GridBagLayout()); 
        setBackground(new Color(245, 247, 251)); // Dashboard Grey

        // 2. Create the White Form Card
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(new EmptyBorder(40, 50, 40, 50)); 
        formCard.putClientProperty(FlatClientProperties.STYLE, "arc: 20");
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15); // Generous spacing
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0; // Allow columns to grow

        // --- HEADER ---
        JLabel title = new JLabel("Add New Donor");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(50, 50, 50));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4; // Span across all 4 columns
        gbc.anchor = GridBagConstraints.CENTER;
        formCard.add(title, gbc);
        
        JSeparator sep = new JSeparator();
        gbc.gridy++;
        formCard.add(sep, gbc);

        // --- ROW 1: Donor ID (Center) ---
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.EAST;
        formCard.add(createLabel("New Donor ID:"), gbc);
        
        lblIdDisplay = new JLabel("1");
        lblIdDisplay.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblIdDisplay.setForeground(new Color(204, 0, 51)); 
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        formCard.add(lblIdDisplay, gbc);

        // --- STARTING THE 2-COLUMN GRID ---
        // Format: Label (Col 0) -> Field (Col 1) -> Label (Col 2) -> Field (Col 3)

        // --- ROW 2: Name & Father Name ---
        gbc.gridy++; 
        
        gbc.gridx = 0; // Col 0
        formCard.add(createLabel("Full Name"), gbc);
        
        gbc.gridx = 1; // Col 1
        txtName = createTextField();
        formCard.add(txtName, gbc);
        
        gbc.gridx = 2; // Col 2
        formCard.add(createLabel("Father Name"), gbc);
        
        gbc.gridx = 3; // Col 3
        txtFather = createTextField();
        formCard.add(txtFather, gbc);
        
        // --- ROW 3: Mother Name & DOB ---
        gbc.gridy++; 
        
        gbc.gridx = 0;
        formCard.add(createLabel("Mother Name"), gbc);
        
        gbc.gridx = 1;
        txtMother = createTextField();
        formCard.add(txtMother, gbc);
        
        gbc.gridx = 2;
        formCard.add(createLabel("Date of Birth"), gbc);
        
        gbc.gridx = 3;
        dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("dd-MM-yyyy");
        dateChooser.setPreferredSize(new Dimension(200, 35));
        dateChooser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formCard.add(dateChooser, gbc);

        // --- ROW 4: Phone & Gender ---
        gbc.gridy++; 
        
        gbc.gridx = 0;
        formCard.add(createLabel("Phone No"), gbc);
        
        gbc.gridx = 1;
        txtPhone = createTextField();
        formCard.add(txtPhone, gbc);
        
        gbc.gridx = 2;
        formCard.add(createLabel("Gender"), gbc);
        
        gbc.gridx = 3;
        comboGender = new JComboBox<>(new String[]{"Male", "Female", "Others"});
        styleComboBox(comboGender);
        formCard.add(comboGender, gbc);

        // --- ROW 5: Email & Blood Group ---
        gbc.gridy++; 
        
        gbc.gridx = 0;
        formCard.add(createLabel("Email"), gbc);
        
        gbc.gridx = 1;
        txtEmail = createTextField();
        formCard.add(txtEmail, gbc);
        
        gbc.gridx = 2;
        formCard.add(createLabel("Blood Group"), gbc);
        
        gbc.gridx = 3;
        comboBlood = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"});
        styleComboBox(comboBlood);
        formCard.add(comboBlood, gbc);

        // --- ROW 6: City & Address ---
        gbc.gridy++; 
        
        gbc.gridx = 0;
        formCard.add(createLabel("City"), gbc);
        
        gbc.gridx = 1;
        txtCity = createTextField();
        formCard.add(txtCity, gbc);
        
        // Address takes up the rest of the space
        gbc.gridx = 2;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formCard.add(createLabel("Address"), gbc);
        
        gbc.gridx = 3;
        gbc.fill = GridBagConstraints.BOTH;
        txtAddress = new JTextArea(3, 20);
        txtAddress.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtAddress.setLineWrap(true);
        txtAddress.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        JScrollPane scrollAddress = new JScrollPane(txtAddress);
        formCard.add(scrollAddress, gbc);

        // --- BUTTONS (Bottom Right) ---
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);
        
        JButton btnSave = new JButton("Save");
        styleButton(btnSave, new Color(108, 99, 255), Color.WHITE);
        btnSave.addActionListener(this::saveAction);
        
        JButton btnReset = new JButton("Reset");
        styleButton(btnReset, new Color(220, 220, 220), Color.BLACK);
        btnReset.addActionListener(this::resetAction);
        
        btnPanel.add(btnSave);
        btnPanel.add(btnReset);
        
        formCard.add(btnPanel, gbc);

        // 3. Add Card to Main Panel
        // Reset GridBag for main container
        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.gridx = 0; mainGbc.gridy = 0;
        // Allow the card to grow but keep margins
        mainGbc.weightx = 1.0; mainGbc.weighty = 1.0; 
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
    
    private void styleComboBox(JComboBox box) {
        box.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        box.setPreferredSize(new Dimension(200, 35));
        box.setBackground(Color.WHITE);
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setPreferredSize(new Dimension(100, 35));
        btn.setFocusPainted(false);
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
    }

    // --- LOGIC ---
    private void loadNextDonorId() {
        try (Connection con = ConnectionProvider.getCon();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("select ifnull(max(donorId),0) from donor")) {
            if (rs.next()) {
                lblIdDisplay.setText(String.valueOf(rs.getInt(1) + 1));
            } else {
                lblIdDisplay.setText("1");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
        }
    }

    private void saveAction(ActionEvent evt) {
        String name = txtName.getText().trim();
        String father = txtFather.getText().trim();
        String mother = txtMother.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String city = txtCity.getText().trim();
        String address = txtAddress.getText().trim();
        String gender = (String) comboGender.getSelectedItem();
        String blood = (String) comboBlood.getSelectedItem();
        
        SimpleDateFormat dFormat = new SimpleDateFormat("dd-MM-yyyy");
        String dob = "";
        if (dateChooser.getDate() != null) {
            dob = dFormat.format(dateChooser.getDate());
        } else {
            JOptionPane.showMessageDialog(null, "Please select a Date of Birth.");
            return;
        }

        if (name.isEmpty() || father.isEmpty() || mother.isEmpty() || phone.isEmpty() || email.isEmpty() || city.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(null, "All fields are mandatory.");
            return;
        }
        
        if (!phone.matches("^[0-9]+$") || phone.length() < 10 || phone.length() > 15) {
            JOptionPane.showMessageDialog(null, "Invalid Phone Number.");
            return;
        }

        String query = "INSERT INTO donor (donorId, name, fatherName, motherName, DOB, Phone, gender, email, bloodGroup, city, address, dateOfDonation) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConnectionProvider.getCon();
             PreparedStatement pst = con.prepareStatement(query)) {
            
            pst.setInt(1, Integer.parseInt(lblIdDisplay.getText()));
            pst.setString(2, name);
            pst.setString(3, father);
            pst.setString(4, mother);
            pst.setString(5, dob);
            pst.setString(6, phone);
            pst.setString(7, gender);
            pst.setString(8, email);
            pst.setString(9, blood);
            pst.setString(10, city);
            pst.setString(11, address);
            
            LocalDate today = LocalDate.now();
            pst.setString(12, today.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));

            pst.executeUpdate();
            
            new Thread(() -> Project.EmailProvider.sendEmail(email, name, lblIdDisplay.getText())).start();

            JOptionPane.showMessageDialog(null, "Successfully Saved!");
            resetAction(null);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e);
        }
    }

    private void resetAction(ActionEvent evt) {
        txtName.setText("");
        txtFather.setText("");
        txtMother.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtCity.setText("");
        txtAddress.setText("");
        comboGender.setSelectedIndex(0);
        comboBlood.setSelectedIndex(0);
        dateChooser.setDate(null);
        loadNextDonorId();
    }
}