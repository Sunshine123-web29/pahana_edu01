package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Bill {
    private int id;
    private int customerId;
    private LocalDateTime billDate;
    private double subtotal;
    private double tax;
    private double discount;
    private double total;
    private List<BillItem> items = new ArrayList<>();

    public Bill(int customerId) { this.customerId = customerId; }
    public int getId() { return id; }
    public int getCustomerId() { return customerId; }
    public LocalDateTime getBillDate() { return billDate; }
    public double getSubtotal() { return subtotal; }
    public double getTax() { return tax; }
    public double getDiscount() { return discount; }
    public double getTotal() { return total; }
    public List<BillItem> getItems() { return items; }

    public void setId(int id) { this.id = id; }
    public void setBillDate(LocalDateTime billDate) { this.billDate = billDate; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    public void setTax(double tax) { this.tax = tax; }
    public void setDiscount(double discount) { this.discount = discount; }
    public void setTotal(double total) { this.total = total; }
}
