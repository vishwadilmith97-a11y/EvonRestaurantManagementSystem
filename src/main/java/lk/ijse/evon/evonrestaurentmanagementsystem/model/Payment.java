package lk.ijse.evon.evonrestaurentmanagementsystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Payment {

    private int paymentId;
    private int orderId;
    private BigDecimal amount;
    private String method;
    private LocalDateTime paymentDate;
    private String status;

    public Payment() {
    }

    public Payment(int paymentId, int orderId, BigDecimal amount, String method, LocalDateTime paymentDate, String status) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.method = method;
        this.paymentDate = paymentDate;
        this.status = status;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentDateText() {
        return paymentDate == null ? "" : paymentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    // bill number on the receipt, like B0007
    public String getBillNo() {
        return String.format("B%04d", paymentId);
    }
}
