package lk.ijse.evon.evonrestaurentmanagementsystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RestaurantOrder {

    private int orderId;
    private Integer customerId;
    private String customerName;
    private int employeeId;
    private String employeeName;
    private String orderType;
    private LocalDateTime orderDate;
    private String status;
    private BigDecimal total;

    public RestaurantOrder() {
    }

    public RestaurantOrder(int orderId, Integer customerId, String customerName, int employeeId, String employeeName, String orderType, LocalDateTime orderDate, String status, BigDecimal total) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.orderType = orderType;
        this.orderDate = orderDate;
        this.status = status;
        this.total = total;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    // walk-in orders have no customer
    public String getCustomerDisplay() {
        return customerName == null ? "Walk-in" : customerName;
    }

    public String getOrderDateText() {
        return orderDate == null ? "" : orderDate.format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
    }

    @Override
    public String toString() {   // used by the Billing ComboBox
        return "Order #" + orderId + " - " + getCustomerDisplay() + " - Rs. " + total;
    }
}
