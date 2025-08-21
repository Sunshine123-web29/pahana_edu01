package dao;

import model.Bill;
import model.BillItem;

import java.sql.*;

public class BillingDAO {

    /** Inserts bill + items in one transaction, returns generated bill id */
    public static int save(Bill bill) throws SQLException {
        String billSql = "INSERT INTO bills (customer_id, subtotal, tax, discount, total) VALUES (?, ?, ?, ?, ?)";
        String itemSql = "INSERT INTO bill_items (bill_id, item_id, item_name, price_per_unit, qty, line_total) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement billStmt = conn.prepareStatement(billSql, Statement.RETURN_GENERATED_KEYS)) {
                billStmt.setInt(1, bill.getCustomerId());
                billStmt.setDouble(2, bill.getSubtotal());
                billStmt.setDouble(3, bill.getTax());
                billStmt.setDouble(4, bill.getDiscount());
                billStmt.setDouble(5, bill.getTotal());
                billStmt.executeUpdate();

                int billId;
                try (ResultSet rs = billStmt.getGeneratedKeys()) {
                    rs.next();
                    billId = rs.getInt(1);
                }

                try (PreparedStatement itemStmt = conn.prepareStatement(itemSql)) {
                    for (BillItem it : bill.getItems()) {
                        itemStmt.setInt(1, billId);
                        itemStmt.setInt(2, it.getItemId());
                        itemStmt.setString(3, it.getItemName());
                        itemStmt.setDouble(4, it.getPricePerUnit());
                        itemStmt.setInt(5, it.getQty());
                        itemStmt.setDouble(6, it.getLineTotal());
                        itemStmt.addBatch();
                    }
                    itemStmt.executeBatch();
                }

                conn.commit();
                return billId;

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
