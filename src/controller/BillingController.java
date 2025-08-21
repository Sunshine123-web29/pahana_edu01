package controller;

import dao.BillingDAO;
import dao.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Bill;
import model.BillItem;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class BillingController {

    // Top controls
    @FXML private ComboBox<Map.Entry<Integer, String>> customerCombo;
    @FXML private ComboBox<Map.Entry<Integer, ItemSnapshot>> itemCombo;
    @FXML private TextField qtyField;
    @FXML private TextField taxField;
    @FXML private TextField discountField;

    // Table
    @FXML private TableView<BillItem> billTable;
    @FXML private TableColumn<BillItem, String> colName;
    @FXML private TableColumn<BillItem, Double> colPrice;
    @FXML private TableColumn<BillItem, Integer> colQty;
    @FXML private TableColumn<BillItem, Double> colLine;

    // Totals
    @FXML private Label subtotalLbl;
    @FXML private Label taxLbl;
    @FXML private Label discountLbl;
    @FXML private Label grandTotalLbl;

    private final ObservableList<BillItem> lines = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colName.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("pricePerUnit"));
        colQty.setCellValueFactory(new PropertyValueFactory<>("qty"));
        colLine.setCellValueFactory(new PropertyValueFactory<>("lineTotal"));
        billTable.setItems(lines);

        loadCustomers();
        loadItems();

        qtyField.setText("1");
        taxField.setText("0");
        discountField.setText("0.00");

        // Recalc when tax/discount changes
        taxField.textProperty().addListener((o,a,b)->updateTotals());
        discountField.textProperty().addListener((o,a,b)->updateTotals());

        updateTotals();
    }

    // Snapshot holder for items combo
    public static class ItemSnapshot {
        public final int id;
        public final String name;
        public final double pricePerUnit;
        public ItemSnapshot(int id, String name, double pricePerUnit) {
            this.id=id; this.name=name; this.pricePerUnit=pricePerUnit;
        }
        @Override public String toString() { return name + " (Rs. " + pricePerUnit + ")"; }
    }

    private void loadCustomers() {
        customerCombo.getItems().clear();
        String q = "SELECT id, name FROM customers ORDER BY name";
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(q)) {
            while (rs.next()) {
                customerCombo.getItems().add(Map.entry(rs.getInt("id"), rs.getString("name")));
            }
        } catch (SQLException e) { alert("Error", "Load customers failed:\n" + e.getMessage(), Alert.AlertType.ERROR); }
    }

    private void loadItems() {
        itemCombo.getItems().clear();
        String q = "SELECT id, name, price_per_unit FROM items ORDER BY name";
        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(q)) {
            while (rs.next()) {
                itemCombo.getItems().add(Map.entry(rs.getInt("id"),
                        new ItemSnapshot(rs.getInt("id"), rs.getString("name"), rs.getDouble("price_per_unit"))));
            }
        } catch (SQLException e) { alert("Error", "Load items failed:\n" + e.getMessage(), Alert.AlertType.ERROR); }

        // render entry as item name (ItemSnapshot.toString handles price text)
        itemCombo.setCellFactory(cb -> new ListCell<>() {
            @Override protected void updateItem(Map.Entry<Integer, ItemSnapshot> it, boolean empty) {
                super.updateItem(it, empty);
                setText(empty || it == null ? null : it.getValue().toString());
            }
        });
        itemCombo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Map.Entry<Integer, ItemSnapshot> it, boolean empty) {
                super.updateItem(it, empty);
                setText(empty || it == null ? null : it.getValue().toString());
            }
        });
    }

    @FXML
    public void onAddItem() {
        var entry = itemCombo.getSelectionModel().getSelectedItem();
        if (entry == null) { alert("Validation", "Select an item.", Alert.AlertType.WARNING); return; }

        int qty;
        try { qty = Integer.parseInt(qtyField.getText().trim()); }
        catch (Exception e) { alert("Validation","Enter a valid quantity.", Alert.AlertType.WARNING); return; }
        if (qty <= 0) { alert("Validation", "Quantity must be > 0", Alert.AlertType.WARNING); return; }

        var snap = entry.getValue();
        // If the same item already exists, increase qty
        for (BillItem bi : lines) {
            if (bi.getItemId() == snap.id) {
                bi.setQty(bi.getQty() + qty);
                billTable.refresh();
                updateTotals();
                return;
            }
        }

        lines.add(new BillItem(snap.id, snap.name, snap.pricePerUnit, qty));
        updateTotals();
    }

    private void updateTotals() {
        double subtotal = lines.stream().mapToDouble(BillItem::getLineTotal).sum();

        double taxPerc = parseDoubleOrZero(taxField.getText());
        double tax = subtotal * (taxPerc / 100.0);

        double discount = parseDoubleOrZero(discountField.getText());
        double total = subtotal + tax - discount;
        if (total < 0) total = 0;

        subtotalLbl.setText(String.format("%.2f", subtotal));
        taxLbl.setText(String.format("%.2f", tax));
        discountLbl.setText(String.format("%.2f", discount));
        grandTotalLbl.setText(String.format("%.2f", total));
    }

    @FXML
    public void onSave() {
        var custEntry = customerCombo.getSelectionModel().getSelectedItem();
        if (custEntry == null) { alert("Validation","Select a customer.", Alert.AlertType.WARNING); return; }
        if (lines.isEmpty()) { alert("Validation","Add at least one item.", Alert.AlertType.WARNING); return; }

        Bill bill = new Bill(custEntry.getKey());
        bill.getItems().addAll(lines);
        bill.setSubtotal(parseLabel(subtotalLbl));
        bill.setTax(parseLabel(taxLbl));
        bill.setDiscount(parseLabel(discountLbl));
        bill.setTotal(parseLabel(grandTotalLbl));

        try {
            int billId = BillingDAO.save(bill);
            alert("Success", "Bill saved with ID: " + billId, Alert.AlertType.INFORMATION);
            onClear();
        } catch (SQLException e) {
            alert("Error", "Saving bill failed:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void onClear() {
        customerCombo.getSelectionModel().clearSelection();
        itemCombo.getSelectionModel().clearSelection();
        qtyField.setText("1");
        lines.clear();
        taxField.setText("0");
        discountField.setText("0.00");
        updateTotals();
    }

    private double parseDoubleOrZero(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0; }
    }
    private double parseLabel(Label l) {
        try { return Double.parseDouble(l.getText()); } catch (Exception e) { return 0; }
    }

    private void alert(String title, String msg, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
