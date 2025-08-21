package model;

import javafx.beans.property.*;

public class ReportEntry {
    private final StringProperty date;
    private final StringProperty customer;
    private final DoubleProperty total;

    public ReportEntry(String date, String customer, double total) {
        this.date = new SimpleStringProperty(date);
        this.customer = new SimpleStringProperty(customer);
        this.total = new SimpleDoubleProperty(total);
    }

    public String getDate() { return date.get(); }
    public StringProperty dateProperty() { return date; }

    public String getCustomer() { return customer.get(); }
    public StringProperty customerProperty() { return customer; }

    public double getTotal() { return total.get(); }
    public DoubleProperty totalProperty() { return total; }
}
