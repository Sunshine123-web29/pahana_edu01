package controller;

import dao.ItemDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import model.Item;

import java.sql.SQLException;
import java.util.List;

public class ItemsController {

    // FXML refs (match your items_view.fxml)
    @FXML private TextField searchField;
    @FXML private TableView<Item> itemTable;
    @FXML private TableColumn<Item, Integer> idColumn;
    @FXML private TableColumn<Item, String> nameColumn;
    @FXML private TableColumn<Item, Double> pricePerUnitColumn;
    @FXML private TableColumn<Item, Integer> totalItemsColumn;
    @FXML private TableColumn<Item, Double> totalColumn;
    @FXML private Label placeholderLabel;

    private final ObservableList<Item> items = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        pricePerUnitColumn.setCellValueFactory(new PropertyValueFactory<>("pricePerUnit"));
        totalItemsColumn.setCellValueFactory(new PropertyValueFactory<>("totalItems"));
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("total"));

        itemTable.setItems(items);
        refresh();
    }

    private void refresh() {
        items.clear();
        try {
            List<Item> all = ItemDAO.getAll();
            items.addAll(all);
            placeholderLabel.setVisible(items.isEmpty());
        } catch (SQLException e) {
            alert("Error", "Failed to load items:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void onSearch() {
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim();
        if (keyword.isEmpty()) {
            refresh();
            return;
        }
        items.clear();
        try {
            items.addAll(ItemDAO.search(keyword));
            placeholderLabel.setVisible(items.isEmpty());
        } catch (SQLException e) {
            alert("Error", "Search failed:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void onAdd() {
        // Build one dialog with all fields
        Dialog<Item> dialog = new Dialog<>();
        dialog.setTitle("Add Item");
        dialog.setHeaderText("Enter item details");

        ButtonType saveBtnType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        // Form
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPrefWidth(380);

        TextField nameField = new TextField();
        nameField.setPromptText("Item name");

        TextField priceField = new TextField();
        priceField.setPromptText("Price per unit (e.g., 450.00)");

        TextField qtyField = new TextField();
        qtyField.setPromptText("Total items (e.g., 10)");

        Label totalLabel = new Label("Total: 0.00");

        grid.addRow(0, new Label("Item:"), nameField);
        grid.addRow(1, new Label("Price / Unit:"), priceField);
        grid.addRow(2, new Label("Total Items:"), qtyField);
        grid.add(totalLabel, 1, 3);

        dialog.getDialogPane().setContent(grid);

        // Disable Save until valid
        Node saveBtn = dialog.getDialogPane().lookupButton(saveBtnType);
        saveBtn.setDisable(true);

        // Live validation + total compute
        Runnable validate = () -> {
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            Double ppu = tryParseDouble(priceField.getText());
            Integer qty = tryParseInt(qtyField.getText());

            double total = (ppu == null || qty == null) ? 0.0 : ppu * qty;
            totalLabel.setText(String.format("Total: %.2f", total));

            boolean ok = !name.isEmpty() && ppu != null && ppu >= 0 && qty != null && qty >= 0;
            saveBtn.setDisable(!ok);
        };

        nameField.textProperty().addListener((obs, o, n) -> validate.run());
        priceField.textProperty().addListener((obs, o, n) -> validate.run());
        qtyField.textProperty().addListener((obs, o, n) -> validate.run());

        // Initial validate
        validate.run();

        // Convert result
        dialog.setResultConverter(btn -> {
            if (btn == saveBtnType) {
                String name = nameField.getText().trim();
                double ppu = Double.parseDouble(priceField.getText().trim());
                int qty = Integer.parseInt(qtyField.getText().trim());
                return new Item(name, ppu, qty);
            }
            return null;
        });

        var result = dialog.showAndWait();
        if (result.isEmpty()) return;

        try {
            // DB generates 'total' column automatically
            ItemDAO.add(result.get());
            refresh();
        } catch (SQLException e) {
            alert("Error", "Failed to add item:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /** Helpers for safe parsing (keeps your existing parsePrice/parseQty if you prefer) */
    private Double tryParseDouble(String s) {
        if (s == null) return null;
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer tryParseInt(String s) {
        if (s == null) return null;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @FXML
    public void onUpdate() {
        Item selected = itemTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alert("Warning", "Please select an item to update.", Alert.AlertType.WARNING);
            return;
        }

        Dialog<Item> dialog = new Dialog<>();
        dialog.setTitle("Update Item");
        dialog.setHeaderText("Edit item details");

        ButtonType saveBtnType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPrefWidth(380);

        TextField nameField  = new TextField(selected.getName());
        TextField priceField = new TextField(String.valueOf(selected.getPricePerUnit()));
        TextField qtyField   = new TextField(String.valueOf(selected.getTotalItems()));
        Label totalLabel     = new Label();

        grid.addRow(0, new Label("Item:"),         nameField);
        grid.addRow(1, new Label("Price / Unit:"), priceField);
        grid.addRow(2, new Label("Total Items:"),  qtyField);
        grid.add(totalLabel, 1, 3);

        dialog.getDialogPane().setContent(grid);

        Node saveBtn = dialog.getDialogPane().lookupButton(saveBtnType);
        saveBtn.setDisable(true);

        Runnable validate = () -> {
            String name = nameField.getText() == null ? "" : nameField.getText().trim();
            Double ppu  = parseDoubleSafe(priceField.getText());
            Integer qty = parseIntSafe(qtyField.getText());

            double total = (ppu == null || qty == null) ? 0.0 : ppu * qty;
            totalLabel.setText(String.format("Total: %.2f", total));

            boolean ok = !name.isEmpty() && ppu != null && ppu >= 0 && qty != null && qty >= 0;
            saveBtn.setDisable(!ok);
        };

        nameField.textProperty().addListener((o, a, b) -> validate.run());
        priceField.textProperty().addListener((o, a, b) -> validate.run());
        qtyField.textProperty().addListener((o, a, b) -> validate.run());
        validate.run();

        dialog.setResultConverter(btn -> {
            if (btn == saveBtnType) {
                String name = nameField.getText().trim();
                double ppu  = Double.parseDouble(priceField.getText().trim());
                int qty     = Integer.parseInt(qtyField.getText().trim());
                return new Item(selected.getId(), name, ppu, qty, 0 /* total generated in DB */);
            }
            return null;
        });

        var result = dialog.showAndWait();
        if (result.isEmpty()) return;

        try {
            Item updated = result.get();
            selected.setName(updated.getName());
            selected.setPricePerUnit(updated.getPricePerUnit());
            selected.setTotalItems(updated.getTotalItems());
            ItemDAO.update(updated);
            refresh();
            itemTable.getSelectionModel().clearSelection();
        } catch (SQLException e) {
            alert("Error", "Failed to update item:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /** Unique, silent parsers to avoid duplicate/ambiguous methods */
    private Double parseDoubleSafe(String s) {
        if (s == null) return null;
        try { return Double.parseDouble(s.trim()); } catch (NumberFormatException e) { return null; }
    }
    private Integer parseIntSafe(String s) {
        if (s == null) return null;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    @FXML
    public void onDelete() {
        Item selected = itemTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alert("Warning", "Please select an item to delete.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete \"" + selected.getName() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Delete Confirmation");
        confirm.showAndWait();

        if (confirm.getResult() == ButtonType.YES) {
            try {
                ItemDAO.delete(selected.getId());
                refresh();
                itemTable.getSelectionModel().clearSelection();
            } catch (SQLException e) {
                alert("Error", "Failed to delete item:\n" + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    // ---------- helpers ----------
    private String prompt(String message) {
        TextInputDialog d = new TextInputDialog();
        d.setHeaderText(message);
        return d.showAndWait().orElse(null);
    }

    private String prompt(String message, String defaultValue) {
        TextInputDialog d = new TextInputDialog(defaultValue);
        d.setHeaderText(message);
        return d.showAndWait().orElse(null);
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private Double parsePrice(String s) {
        try {
            double p = Double.parseDouble(s.trim());
            if (p < 0) throw new NumberFormatException("negative");
            return p;
        } catch (NumberFormatException ex) {
            alert("Validation", "Invalid price. Use a positive number like 450.00.", Alert.AlertType.WARNING);
            return null;
        }
    }

    private Integer parseQty(String s) {
        try {
            int q = Integer.parseInt(s.trim());
            if (q < 0) throw new NumberFormatException("negative");
            return q;
        } catch (NumberFormatException ex) {
            alert("Validation", "Invalid quantity. Use a positive whole number.", Alert.AlertType.WARNING);
            return null;
        }
    }

    private void alert(String title, String msg, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
