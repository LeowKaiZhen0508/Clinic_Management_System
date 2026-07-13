package entity_implementation;

import entity_interface.MedicineInterface;

public class Medicine implements MedicineInterface {
    private String medicineId;
    private String name;
    private String description;
    private double price;
    private int quantityInStock;
    private int reorderLevel;
    private String category;

    public Medicine(String medicineId, String name, String description, double price, 
                   int quantityInStock, int reorderLevel, String category) {
        this.medicineId = medicineId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantityInStock = quantityInStock;
        this.reorderLevel = reorderLevel;
        this.category = category;
    }

    // Getters and setters
    public String getMedicineId() { return medicineId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public int getQuantityInStock() { return quantityInStock; }
    public int getReorderLevel() { return reorderLevel; }
    public String getCategory() { return category; }
    
    public void setQuantityInStock(int quantity) { this.quantityInStock = quantity; }
    public void setPrice(double price) { this.price = price; }
    
    @Override
    public String toString() {
        return String.format("Medicine[ID=%s, Name=%s, Price=RM%.2f, Stock=%d, Category=%s]", 
                           medicineId, name, price, quantityInStock, category);
    }

    public void discontinue() {
        this.quantityInStock = 0;
    }
}