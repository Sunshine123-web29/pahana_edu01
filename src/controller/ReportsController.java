package controller;

import dao.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.ReportEntry;

import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ReportsController {

    @FXML private DatePicker fromDate;
    @FXML private DatePicker toDate;
    @FXML private TableView<ReportEntry> reportTable;
    @FXML private TableColumn<ReportEntry, String> colDate;
    @FXML private TableColumn<ReportEntry, String> colCustomer;
    @FXML private TableColumn<ReportEntry, Double> colTotal;
    @FXML private Label totalSalesLbl;

    private final ObservableList<ReportEntry> reports = FXCollections.observableArrayList();
    private final DateTimeFormatter viewFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    public void initialize() {
        colDate.setCellValueFactory(data -> data.getValue().dateProperty());
        colCustomer.setCellValueFactory(data -> data.getValue().customerProperty());
        colTotal.setCellValueFactory(data -> data.getValue().totalProperty().asObject());

        reportTable.setItems(reports);

        // sensible defaults (last 30 days)
        toDate.setValue(LocalDate.now());
        fromDate.setValue(LocalDate.now().minusDays(30));
        onGenerate();
    }

    @FXML
    public void onGenerate() {
        reports.clear();
        double totalSales = 0.0;

        // fallback defaults if user cleared dates
        LocalDate from = (fromDate.getValue() == null) ? LocalDate.now().minusDays(30) : fromDate.getValue();
        LocalDate to   = (toDate.getValue()   == null) ? LocalDate.now()               : toDate.getValue();

        LocalDateTime fromDT = LocalDateTime.of(from, LocalTime.MIN); // 00:00:00
        LocalDateTime toDT   = LocalDateTime.of(to,   LocalTime.MAX); // 23:59:59.999999999

        String sql =
                "SELECT b.bill_date, c.name AS customer, b.total " +
                        "FROM bills b " +
                        "JOIN customers c ON c.id = b.customer_id " +
                        "WHERE b.bill_date BETWEEN ? AND ? " +
                        "ORDER BY b.bill_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(fromDT));
            ps.setTimestamp(2, Timestamp.valueOf(toDT));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("bill_date");
                    String when  = (ts == null) ? "" : ts.toLocalDateTime().format(viewFmt);
                    String cust  = rs.getString("customer");
                    double total = rs.getDouble("total");

                    reports.add(new ReportEntry(when, cust, total));
                    totalSales += total;
                }
            }

            totalSalesLbl.setText(String.format("%.2f", totalSales));

        } catch (SQLException e) {
            showAlert("Error", "Failed to load report data:\n" + e.getMessage());
        }
    }

    @FXML
    public void onExport() {
        if (reports.isEmpty()) {
            showAlert("Warning", "No data to export.");
            return;
        }

        try (FileWriter writer = new FileWriter("sales_report.csv")) {
            writer.write("Date,Customer,Total\n");
            for (ReportEntry r : reports) {
                writer.write(String.format("%s,%s,%.2f%n", r.getDate(), r.getCustomer(), r.getTotal()));
            }
            showAlert("Success", "Report exported to sales_report.csv");
        } catch (IOException e) {
            showAlert("Error", "Failed to export report:\n" + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }
}
