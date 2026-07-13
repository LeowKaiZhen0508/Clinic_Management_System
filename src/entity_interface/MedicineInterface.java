/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entity_interface;

public interface MedicineInterface {
    String getMedicineId();
    String getName();
    String getDescription();
    double getPrice();
    int getQuantityInStock();
    int getReorderLevel();
    String getCategory();
    String toString();
}