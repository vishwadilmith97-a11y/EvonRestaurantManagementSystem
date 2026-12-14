package lk.ijse.evon.evonrestaurentmanagementsystem.model;

import java.math.BigDecimal;

public class Ingredient {

    private int ingredientId;
    private String name;
    private String unit;
    private BigDecimal stockQty;
    private BigDecimal reorderLevel;

    public Ingredient() {
    }

    public Ingredient(int ingredientId, String name, String unit, BigDecimal stockQty, BigDecimal reorderLevel) {
        this.ingredientId = ingredientId;
        this.name = name;
        this.unit = unit;
        this.stockQty = stockQty;
        this.reorderLevel = reorderLevel;
    }

    public int getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(int ingredientId) {
        this.ingredientId = ingredientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getStockQty() {
        return stockQty;
    }

    public void setStockQty(BigDecimal stockQty) {
        this.stockQty = stockQty;
    }

    public BigDecimal getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(BigDecimal reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public boolean isLowStock() {
        return stockQty != null && reorderLevel != null && stockQty.compareTo(reorderLevel) <= 0;
    }
}
