package labs.lab9;

public class Item {
    private String description;
    private double unitPrice;
    private int quantity;

    public Item(String description, double unitPrice, int quantity) {
        this.description = description;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public double getTotal() {
        return unitPrice * quantity;
    }

    @Override
    public String toString() {
        return description + " ($" + unitPrice + " x " + quantity + " = $" + String.format("%.2f", getTotal()) + ")";
    }
}