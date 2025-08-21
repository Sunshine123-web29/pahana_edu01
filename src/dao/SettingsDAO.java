package dao;

import model.Settings;
import java.sql.*;

public class SettingsDAO {
    public static Settings get() throws SQLException {
        String q = "SELECT company_name, company_address, company_phone, default_tax_percent, default_discount, dark_mode " +
                "FROM settings WHERE id = 1";
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(q)) {
            if (rs.next()) {
                return new Settings(
                        rs.getString("company_name"),
                        rs.getString("company_address"),
                        rs.getString("company_phone"),
                        rs.getDouble("default_tax_percent"),
                        rs.getDouble("default_discount"),
                        rs.getBoolean("dark_mode")
                );
            }
        }
        // fallback if row somehow missing
        return new Settings("Pahana Edu Bookshop", "", "", 0, 0, false);
    }

    public static void save(Settings st) throws SQLException {
        String q = "INSERT INTO settings (id, company_name, company_address, company_phone, default_tax_percent, default_discount, dark_mode) " +
                "VALUES (1, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE company_name=?, company_address=?, company_phone=?, default_tax_percent=?, default_discount=?, dark_mode=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, st.getCompanyName());
            ps.setString(2, st.getCompanyAddress());
            ps.setString(3, st.getCompanyPhone());
            ps.setDouble(4, st.getDefaultTaxPercent());
            ps.setDouble(5, st.getDefaultDiscount());
            ps.setBoolean(6, st.isDarkMode());
            ps.setString(7, st.getCompanyName());
            ps.setString(8, st.getCompanyAddress());
            ps.setString(9, st.getCompanyPhone());
            ps.setDouble(10, st.getDefaultTaxPercent());
            ps.setDouble(11, st.getDefaultDiscount());
            ps.setBoolean(12, st.isDarkMode());
            ps.executeUpdate();
        }
    }
}
