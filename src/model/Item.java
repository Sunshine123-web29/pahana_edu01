package model;

public class Item {
    private int id;
    private String name;
    private double pricePerUnit;
    private int totalItems;
    private double total; // read-only from DB (generated)

    public Item(int id, String name, double pricePerUnit, int totalItems, double total) {
        this.id = id;
        this.name = name;
        this.pricePerUnit = pricePerUnit;
        this.totalItems = totalItems;
        this.total = total;
    }

    public Item(String name, double pricePerUnit, int totalItems) {
        this.name = name;
        this.pricePerUnit = pricePerUnit;
        this.totalItems = totalItems;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPricePerUnit() { return pricePerUnit; }
    public int getTotalItems() { return totalItems; }
    public double getTotal() { return total; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPricePerUnit(double pricePerUnit) { this.pricePerUnit = pricePerUnit; }
    public void setTotalItems(int totalItems) { this.totalItems = totalItems; }
    // no setter for total (DB generated)
}
