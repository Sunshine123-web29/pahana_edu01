package model;

public class BillItem {
    private int itemId;
    private String itemName;
    private double pricePerUnit;
    private int qty;
    private double lineTotal;

    public BillItem(int itemId, String itemName, double pricePerUnit, int qty) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.pricePerUnit = pricePerUnit;
        this.qty = qty;
        this.lineTotal = pricePerUnit * qty;
    }

    public int getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public double getPricePerUnit() { return pricePerUnit; }
    public int getQty() { return qty; }
    public double getLineTotal() { return lineTotal; }

    public void setQty(int qty) { this.qty = qty; this.lineTotal = pricePerUnit * qty; }
}
