package ua.customs.model;

import java.io.Serializable;

public class DeclaredItem implements Serializable {
    private String type;
    private String name;
    private int quantity;
    private double cost;
    private String direction;
    private double customsDuty;
    private double customsTax;
    private final String itemId;

    public DeclaredItem(String type, String name, int quantity, double cost, String direction, 
                        double customsDuty, double customsTax, String itemId) {
        this.type = type;
        this.name = name;
        this.quantity = quantity;
        this.cost = cost;
        this.direction = direction;
        this.customsDuty = customsDuty;
        this.customsTax = customsTax;
        this.itemId = itemId;
    }

    public String getInfo() {
        return String.format("ID: %s | %s (%s) | %s | Кількість: %d | Вартість: %.2f | Збір: %.2f | Податок: %.2f",
                itemId, name, type, direction, quantity, cost, customsDuty, customsTax);
    }

    public String getType() { return type; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getCost() { return cost; }
    public String getDirection() { return direction; }
    public double getCustomsTax() { return customsTax; }
    public double getCustomsDuty() { return customsDuty; }
    public String getItemId() { return itemId; }

    public void setType(String type) { this.type = type; }
    public void setName(String name) { this.name = name; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setCost(double cost) { this.cost = cost; }
    public void setDirection(String direction) { this.direction = direction; }
    public void setCustomsDuty(double customsDuty) { this.customsDuty = customsDuty; }
    public void setCustomsTax(double customsTax) { this.customsTax = customsTax; }

    public double getTotalCost() { return quantity * cost; }
    public double getTotalDuty() { return customsDuty * quantity; }
    public double getTotalTax() { return customsTax * quantity; }

    public static boolean isValidItemId(String itemId) { return itemId != null && itemId.matches("ITEM\\d{3}"); }
    public static boolean isValidQuantity(int quantity) { return quantity > 0 && quantity <= 10000; }
    public static boolean isValidCost(double cost) { return cost >= 0 && cost <= 1000000; }

    public String toTxtFormat() {
        return String.format("%s|%s|%s|%d|%.2f|%s|%.2f|%.2f",
                itemId, type, name, quantity, cost, direction, customsDuty, customsTax);
    }

    public static DeclaredItem fromTxtFormat(String line) {
        try {
            String[] parts = line.split("\\|");
            if (parts.length == 8) {
                return new DeclaredItem(
                    parts[1],
                    parts[2],
                    Integer.parseInt(parts[3]),
                    Double.parseDouble(parts[4]),
                    parts[5],
                    Double.parseDouble(parts[6]),
                    Double.parseDouble(parts[7]),
                    parts[0]
                );
            }
        } catch (NumberFormatException e) {
            System.err.println("Помилка парсингу числа: " + e.getMessage());
        }
        return null;
    }
}
