package Project;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class ConnectionProvider {
    
    public static Connection getCon() {
        Connection con = null; 
        try {
            Class.forName("org.sqlite.JDBC");

            String homeDir = System.getProperty("user.home"); 
            String dbFilePath = homeDir + File.separator + "bloodbank.db"; 
            String path = "jdbc:sqlite:" + dbFilePath; 

            con = DriverManager.getConnection(path); 

            // This block creates tables AND inserts default data
            try (Statement st = con.createStatement()) {
                
                // --- 1. Create DONOR Table ---
               String sqlDonor = "CREATE TABLE IF NOT EXISTS donor (" +
             "donorId INTEGER PRIMARY KEY AUTOINCREMENT," +
             "name TEXT," +
             "fatherName TEXT," +
             "motherName TEXT," +
             "DOB TEXT," +
             "Phone TEXT," +
             "gender TEXT," +
             "email TEXT," +
             "bloodGroup TEXT," +
             "city TEXT," +
             "address TEXT," +  // <--- Don't forget the comma here
             "dateOfDonation TEXT)";
                st.executeUpdate(sqlDonor);

                // --- 2. Create STOCK Table ---
                String sqlStock = "CREATE TABLE IF NOT EXISTS stock (" +
                                "bloodGroup TEXT PRIMARY KEY," +
                                "units INTEGER)";
                st.executeUpdate(sqlStock);

                // --- 3. ADD THIS: Insert default stock values ---
                st.executeUpdate("INSERT OR IGNORE INTO stock (bloodGroup, units) VALUES ('A+', 0)");
                st.executeUpdate("INSERT OR IGNORE INTO stock (bloodGroup, units) VALUES ('A-', 0)");
                st.executeUpdate("INSERT OR IGNORE INTO stock (bloodGroup, units) VALUES ('B+', 0)");
                st.executeUpdate("INSERT OR IGNORE INTO stock (bloodGroup, units) VALUES ('B-', 0)");
                st.executeUpdate("INSERT OR IGNORE INTO stock (bloodGroup, units) VALUES ('O+', 0)");
                st.executeUpdate("INSERT OR IGNORE INTO stock (bloodGroup, units) VALUES ('O-', 0)");
                st.executeUpdate("INSERT OR IGNORE INTO stock (bloodGroup, units) VALUES ('AB+', 0)");
                st.executeUpdate("INSERT OR IGNORE INTO stock (bloodGroup, units) VALUES ('AB-', 0)");
                
                // --- 3. Create TRANSACTIONS Table (New) ---
                String sqlHistory = "CREATE TABLE IF NOT EXISTS transactions (" +
                                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                    "patientName TEXT," +
                                    "hospitalName TEXT," +
                                    "bloodGroup TEXT," +
                                    "units INTEGER," +
                                    "date TEXT," +
                                    "status TEXT)"; 
                st.executeUpdate(sqlHistory);
            } // 'st' is automatically closed here

            return con;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Database Connection Error: " + e.getMessage());
            if (con != null) {
                try { con.close(); } catch (Exception ex) {}
            }
            return null;
        }
    }
}