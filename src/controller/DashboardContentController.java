package controller;

import dao.DBConnection;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.*;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class DashboardContentController {

    // KPIs
    @FXML private Label kpiTodaySales;
    @FXML private Label kpiMonthSales;
    @FXML private Label kpiBillsCount;
    @FXML private Label kpiCustomers;

    // Range
    @FXML private ChoiceBox<String> rangeChoice;

    // Charts
    @FXML private LineChart<String, Number> salesLine;
    @FXML private BarChart<String, Number> topItemsBar;
    @FXML private PieChart customerPie;

    // Recent table
    @FXML private TableView<RecentBill> recentTable;
    @FXML private TableColumn<RecentBill, Integer> colBillId;
    @FXML private TableColumn<RecentBill, String>  colBillDate;
    @FXML private TableColumn<RecentBill, String>  colCustomer;
    @FXML private TableColumn<RecentBill, Double>  colTotal;

    private final ObservableList<RecentBill> recentData = FXCollections.observableArrayList();
    private final DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static class RecentBill {
        private final int id; private final String date; private final String customer; private final double total;
        public RecentBill(int id, String date, String customer, double total) {
            this.id = id; this.date = date; this.customer = customer; this.total = total;
        }
        public int getId() { return id; }
        public String getDate() { return date; }
        public String getCustomer() { return customer; }
        public double getTotal() { return total; }
    }

    @FXML
    public void initialize() {
        // table bindings
        colBillId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colBillDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customer"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        recentTable.setItems(recentData);

        // range
        rangeChoice.setItems(FXCollections.observableArrayList("Last 7 days", "Last 14 days", "Last 30 days"));
        rangeChoice.getSelectionModel().select("Last 14 days");
        rangeChoice.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> loadAll());

        loadAll();
    }

    @FXML
    public void onRefresh() { loadAll(); }

    private void loadAll() {
        Task<Void> task = new Task<>() {
            @Override protected Void call() throws Exception {
                int days = getRangeDays();
                loadKPIs();
                loadSalesTrend(days);
                loadTopItems(days);
                loadCustomerShare(days);
                loadRecentBills();
                return null;
            }
        };
        task.setOnFailed(e -> showError(task.getException()));
        new Thread(task, "dashboard-load").start();
    }

    private int getRangeDays() {
        String sel = rangeChoice.getSelectionModel().getSelectedItem();
        if (sel == null) return 14;
        if (sel.contains("7"))  return 7;
        if (sel.contains("30")) return 30;
        return 14;
    }

    private void loadKPIs() {
        String sqlToday = "SELECT COALESCE(SUM(total),0) FROM bills WHERE DATE(bill_date)=CURDATE()";
        String sqlMonth = "SELECT COALESCE(SUM(total),0) FROM bills WHERE YEAR(bill_date)=? AND MONTH(bill_date)=?";
        String sqlBills  = "SELECT COUNT(*) FROM bills";
        String sqlCust   = "SELECT COUNT(*) FROM customers";
        try (Connection c = DBConnection.getConnection()) {
            double today;
            try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sqlToday)) { rs.next(); today = rs.getDouble(1); }
            YearMonth ym = YearMonth.now();
            double month;
            try (PreparedStatement ps = c.prepareStatement(sqlMonth)) {
                ps.setInt(1, ym.getYear()); ps.setInt(2, ym.getMonthValue());
                try (ResultSet rs = ps.executeQuery()) { rs.next(); month = rs.getDouble(1); }
            }
            int bills;
            try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sqlBills)) { rs.next(); bills = rs.getInt(1); }
            int cust;
            try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sqlCust)) { rs.next(); cust = rs.getInt(1); }

            Platform.runLater(() -> {
                kpiTodaySales.setText(fmt(today));
                kpiMonthSales.setText(fmt(month));
                kpiBillsCount.setText(String.valueOf(bills));
                kpiCustomers.setText(String.valueOf(cust));
            });
        } catch (SQLException e) { showError(e); }
    }

    private void loadSalesTrend(int daysBack) {
        String sql = """
            SELECT DATE(bill_date) d, COALESCE(SUM(total),0) amt
            FROM bills
            WHERE bill_date >= (CURDATE() - INTERVAL ? DAY)
            GROUP BY DATE(bill_date) ORDER BY d ASC
        """;
        XYChart.Series<String, Number> s = new XYChart.Series<>();
        s.setName("Sales");
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, daysBack);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    s.getData().add(new XYChart.Data<>(rs.getDate("d").toLocalDate().format(dayFmt), rs.getDouble("amt")));
                }
            }
            Platform.runLater(() -> {
                salesLine.getData().clear();
                salesLine.getData().add(s);
            });
        } catch (SQLException e) { showError(e); }
    }

    private void loadTopItems(int daysBack) {
        String sql = """
            SELECT bi.item_name, COALESCE(SUM(bi.line_total),0) sum_amt
            FROM bill_items bi JOIN bills b ON b.id = bi.bill_id
            WHERE b.bill_date >= (CURDATE() - INTERVAL ? DAY)
            GROUP BY bi.item_id, bi.item_name
            ORDER BY sum_amt DESC LIMIT 8
        """;
        XYChart.Series<String, Number> s = new XYChart.Series<>();
        s.setName("Top Items");
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, daysBack);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    s.getData().add(new XYChart.Data<>(rs.getString(1), rs.getDouble(2)));
                }
            }
            Platform.runLater(() -> {
                topItemsBar.getData().clear();
                topItemsBar.getData().add(s);
            });
        } catch (SQLException e) { showError(e); }
    }

    private void loadCustomerShare(int daysBack) {
        String sql = """
            SELECT c.name, COALESCE(SUM(b.total),0) sum_amt
            FROM bills b JOIN customers c ON c.id = b.customer_id
            WHERE b.bill_date >= (CURDATE() - INTERVAL ? DAY)
            GROUP BY c.id, c.name
            ORDER BY sum_amt DESC LIMIT 8
        """;
        ObservableList<PieChart.Data> pie = FXCollections.observableArrayList();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, daysBack);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pie.add(new PieChart.Data(rs.getString(1), rs.getDouble(2)));
                }
            }
            Platform.runLater(() -> customerPie.setData(pie));
        } catch (SQLException e) { showError(e); }
    }

    private void loadRecentBills() {
        String sql = """
            SELECT b.id, b.bill_date, c.name, b.total
            FROM bills b JOIN customers c ON c.id = b.customer_id
            ORDER BY b.bill_date DESC LIMIT 10
        """;
        ObservableList<RecentBill> tmp = FXCollections.observableArrayList();
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                String d = rs.getTimestamp(2).toLocalDateTime().toString().replace('T', ' ');
                tmp.add(new RecentBill(rs.getInt(1), d, rs.getString(3), rs.getDouble(4)));
            }
            Platform.runLater(() -> recentData.setAll(tmp));
        } catch (SQLException e) { showError(e); }
    }

    private String fmt(double v) { return String.format("%,.2f", v); }

    private void showError(Throwable e) {
        e.printStackTrace();
        // keep UI chill; you can add a toast/alert here if you want
    }
}
