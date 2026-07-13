package manager_interface;

import entity_interface.MedicineInterface;

public interface MedicineManagerInterface {
    MedicineInterface getMedicine(String medicineId);
    boolean updateStock(String medicineId, int quantityChange);
    boolean checkStock(String medicineId, int requiredQuantity);
    void displayLowStockMedicines();
    void displayAllMedicines();
    int getMedicineCount();
    String getMedicineName(String medicineId);
}