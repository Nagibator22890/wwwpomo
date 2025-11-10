package org.example;

public class Order {
    private final String itemName;
    private final int quantity;
    private final double price;

    public Order(String itemName, int quantity, double price) {
        this.itemName = itemName;
        this.quantity = quantity;
        this.price = price;
    }

    public String getItemName() { return itemName; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public double getTotalPrice() { return price * quantity; }

    @Override
    public String toString() {
        return itemName + " × " + quantity + " = " + (int)getTotalPrice() + "Cумм";
    }
}
