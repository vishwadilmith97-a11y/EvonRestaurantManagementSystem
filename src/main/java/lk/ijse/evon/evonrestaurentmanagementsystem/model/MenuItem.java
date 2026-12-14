package lk.ijse.evon.evonrestaurentmanagementsystem.model;

import java.math.BigDecimal;

public class MenuItem {

    private int itemId;
    private int categoryId;
    private String categoryName;
    private String itemName;
    private String description;
    private BigDecimal price;
    private boolean available;

    public MenuItem() {
    }

    public MenuItem(int itemId, int categoryId, String categoryName, String itemName, String description, BigDecimal price, boolean available) {
        this.itemId = itemId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.itemName = itemName;
        this.description = description;
        this.price = price;
        this.available = available;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    // shown in the table (availability is a tinyint(1) in the db)
    public String getAvailabilityText() {
        return available ? "Available" : "Unavailable";
    }

    @Override
    public String toString() {
        return itemName;   // used by ComboBox
    }
}
