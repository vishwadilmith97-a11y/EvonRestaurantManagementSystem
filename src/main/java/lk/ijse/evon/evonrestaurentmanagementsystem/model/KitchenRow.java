package lk.ijse.evon.evonrestaurentmanagementsystem.model;

public class KitchenRow {

    private int orderId;
    private String itemName;
    private int quantity;
    private String orderType;
    private String status;

    public KitchenRow() {
    }

    public KitchenRow(int orderId, String itemName, int quantity, String orderType, String status) {
        this.orderId = orderId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.orderType = orderType;
        this.status = status;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
