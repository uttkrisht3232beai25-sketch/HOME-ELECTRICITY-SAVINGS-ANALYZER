package electricityanalyzer;

import java.sql.*;
import java.util.ArrayList;

public class ElectricityDAO {

    // Transaction: Inserts appliance AND its initial monthly usage atomically
    public int addApplianceWithInitialUsage(Appliance app, String monthYear, double estimatedCost)
            throws SQLException {
        String insertApplianceSQL = "INSERT INTO appliances (name, category, appliance_type, power_watts, quantity, daily_hours) VALUES (?, ?, ?, ?, ?, ?)";
        String insertUsageSQL = "INSERT INTO monthly_usage (appliance_id, month_year, daily_hours, monthly_kwh, estimated_cost) VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start Transaction

            int generatedId = -1;
            try (PreparedStatement psApp = conn.prepareStatement(insertApplianceSQL, Statement.RETURN_GENERATED_KEYS)) {
                psApp.setString(1, app.getName());
                psApp.setString(2, app.getCategory());
                psApp.setString(3, app.getApplianceType());
                psApp.setDouble(4, app.getPowerWatts());
                psApp.setInt(5, app.getQuantity());
                psApp.setDouble(6, app.getDailyHours());
                psApp.executeUpdate();

                try (ResultSet rs = psApp.getGeneratedKeys()) {
                    if (rs.next()) {
                        generatedId = rs.getInt(1);
                    }
                }
            }

            try (PreparedStatement psUsage = conn.prepareStatement(insertUsageSQL)) {
                psUsage.setInt(1, generatedId);
                psUsage.setString(2, monthYear);
                psUsage.setDouble(3, app.getDailyHours());
                psUsage.setDouble(4, app.calculateMonthlyKWh());
                psUsage.setDouble(5, estimatedCost);
                psUsage.executeUpdate();
            }

            conn.commit(); // Commit Transaction
            return generatedId;
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); // Rollback on failure
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public ArrayList<Appliance> getAllAppliances() throws SQLException, InvalidApplianceDataException {
        ArrayList<Appliance> list = new ArrayList<>();
        String sql = "SELECT * FROM appliances ORDER BY appliance_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("appliance_id");
                String name = rs.getString("name");
                String category = rs.getString("category");
                String type = rs.getString("appliance_type");
                double watts = rs.getDouble("power_watts");
                int qty = rs.getInt("quantity");
                double hours = rs.getDouble("daily_hours");

                Appliance app = "HEAVY".equalsIgnoreCase(type)
                        ? new HeavyAppliance(id, name, category, watts, qty, hours)
                        : new StandardAppliance(id, name, category, watts, qty, hours);
                list.add(app);
            }
        }
        return list;
    }

    public ArrayList<TariffSlab> getTariffSlabs() throws SQLException {
        ArrayList<TariffSlab> slabs = new ArrayList<>();
        String sql = "SELECT * FROM tariff_slabs ORDER BY min_units ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                slabs.add(new TariffSlab(
                        rs.getInt("slab_id"),
                        rs.getDouble("min_units"),
                        rs.getDouble("max_units"),
                        rs.getDouble("rate_per_unit")
                ));
            }
        }
        return slabs;
    }

    public void logMonthlyUsage(int applianceId, String monthYear, double dailyHours, double monthlyKWh, double cost)
            throws SQLException {
        String sql = "INSERT INTO monthly_usage (appliance_id, month_year, daily_hours, monthly_kwh, estimated_cost) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applianceId);
            ps.setString(2, monthYear);
            ps.setDouble(3, dailyHours);
            ps.setDouble(4, monthlyKWh);
            ps.setDouble(5, cost);
            ps.executeUpdate();
        }
    }

    public ArrayList<MonthlyUsageRecord> getMonthlyUsageByMonth(String monthYear) throws SQLException {
        ArrayList<MonthlyUsageRecord> records = new ArrayList<>();
        String sql = "SELECT m.usage_id, m.appliance_id, a.name, m.month_year, m.daily_hours, m.monthly_kwh, m.estimated_cost "
                   + "FROM monthly_usage m JOIN appliances a ON m.appliance_id = a.appliance_id "
                   + "WHERE m.month_year = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, monthYear);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(new MonthlyUsageRecord(
                            rs.getInt("usage_id"),
                            rs.getInt("appliance_id"),
                            rs.getString("name"),
                            rs.getString("month_year"),
                            rs.getDouble("daily_hours"),
                            rs.getDouble("monthly_kwh"),
                            rs.getDouble("estimated_cost")
                    ));
                }
            }
        }
        return records;
    }
}