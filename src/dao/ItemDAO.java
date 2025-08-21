package dao;

import model.Item;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {

    public static List<Item> getAll() throws SQLException {
        String q = "SELECT id, name, price_per_unit, total_items, total FROM items ORDER BY id DESC";
        List<Item> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(q)) {
            while (rs.next()) {
                list.add(new Item(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price_per_unit"),
                        rs.getInt("total_items"),
                        rs.getDouble("total")
                ));
            }
        }
        return list;
    }

    public static List<Item> search(String keyword) throws SQLException {
        String q = """
                   SELECT id, name, price_per_unit, total_items, total
                   FROM items
                   WHERE name LIKE ? OR CAST(price_per_unit AS CHAR) LIKE ? OR CAST(total_items AS CHAR) LIKE ?
                   ORDER BY id DESC
                   """;
        List<Item> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(q)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Item(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price_per_unit"),
                        rs.getInt("total_items"),
                        rs.getDouble("total")
                ));
            }
        }
        return list;
    }

    public static void add(Item item) throws SQLException {
        String q = "INSERT INTO items (name, price_per_unit, total_items) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, item.getName());
            ps.setDouble(2, item.getPricePerUnit());
            ps.setInt(3, item.getTotalItems());
            ps.executeUpdate();
        }
    }

    public static void update(Item item) throws SQLException {
        String q = "UPDATE items SET name = ?, price_per_unit = ?, total_items = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(q)) {
            ps.setString(1, item.getName());
            ps.setDouble(2, item.getPricePerUnit());
            ps.setInt(3, item.getTotalItems());
            ps.setInt(4, item.getId());
            ps.executeUpdate();
        }
    }

    public static void delete(int id) throws SQLException {
        String q = "DELETE FROM items WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(q)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
