import java.sql.*;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;

public class DatabaseHandler {
    // --- CONFIGURATION ---
    private final String URL = "jdbc:mysql://localhost:3306/impound_db";
    private final String USER = "root";
    private final String PASS = ""; 

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // 1. ADD VEHICLE
    public String addVehicle(String plate, String owner, String type, double baseFine, double dailyFee) {
        try (Connection conn = connect()) {
            PreparedStatement checkHist = conn.prepareStatement("SELECT * FROM history_log WHERE plate_number = ?");
            checkHist.setString(1, plate);
            boolean isRepeat = checkHist.executeQuery().next();

            PreparedStatement checkActive = conn.prepareStatement("SELECT * FROM active_lot WHERE plate_number = ?");
            checkActive.setString(1, plate);
            if (checkActive.executeQuery().next()) return "Error: Vehicle is already in the lot!";

            String sql = "INSERT INTO active_lot (plate_number, owner_name, vehicle_type, base_fine, daily_fee) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, plate);
            stmt.setString(2, owner);
            stmt.setString(3, type);
            stmt.setDouble(4, baseFine);
            stmt.setDouble(5, dailyFee);
            stmt.executeUpdate();

            return isRepeat ? "WARNING: Vehicle added, but looks like a Repeat Offender!" : "Success";
        } catch (SQLException e) { return "Error: " + e.getMessage(); }
    }

    // 2. RELEASE VEHICLE
    public String releaseVehicle(int id) {
        try (Connection conn = connect()) {
            String query = "SELECT *, GREATEST(DATEDIFF(NOW(), date_impounded), 1) as days_calculated FROM active_lot WHERE id = ?";
            PreparedStatement get = conn.prepareStatement(query);
            get.setInt(1, id);
            ResultSet rs = get.executeQuery();
            
            if (rs.next()) {
                String plate = rs.getString("plate_number");
                String owner = rs.getString("owner_name");
                String type = rs.getString("vehicle_type");
                double base = rs.getDouble("base_fine");
                double daily = rs.getDouble("daily_fee");
                int days = rs.getInt("days_calculated");
                double total = base + (days * daily);
                
                String copy = "INSERT INTO history_log (plate_number, owner_name, vehicle_type, days_held, total_paid) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement hist = conn.prepareStatement(copy);
                hist.setString(1, plate);
                hist.setString(2, owner);
                hist.setString(3, type);
                hist.setInt(4, days);
                hist.setDouble(5, total);
                hist.executeUpdate();

                conn.createStatement().execute("DELETE FROM active_lot WHERE id = " + id);
                
                return String.format("--- OFFICIAL RECEIPT ---\nPlate: %s\nOwner: %s\nDays: %d\nTotal Paid: ₱%.2f", plate, owner, days, total);
            }
        } catch (SQLException e) { return "Error: " + e.getMessage(); }
        return "Error: ID not found.";
    }

    // 3. LOAD ALL DATA
    public void loadTable(DefaultTableModel model, String tableName) {
        model.setRowCount(0);
        try (Connection conn = connect()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM " + tableName);
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                for (int i = 1; i <= colCount; i++) row.add(rs.getObject(i));
                model.addRow(row);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // 4. SEARCH METHODS (For Active & History)
    public void searchTable(DefaultTableModel model, String tableName, String keyword) {
        model.setRowCount(0);
        try (Connection conn = connect()) {
            String sql = "SELECT * FROM " + tableName + " WHERE plate_number LIKE ? OR owner_name LIKE ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + keyword + "%");
            stmt.setString(2, "%" + keyword + "%");
            ResultSet rs = stmt.executeQuery();
            
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                for (int i = 1; i <= colCount; i++) row.add(rs.getObject(i));
                model.addRow(row);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}