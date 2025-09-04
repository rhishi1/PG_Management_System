package com.pgmgmt.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Payment entity representing rent payments
 */
public class Payment {
    private int paymentId;
    private int tenantId;
    private String monthYear; // Format: YYYY-MM
    private BigDecimal amount;
    private LocalDate paymentDate;
    private Status status;
    private PaymentMethod paymentMethod;
    private String remarks;
    private LocalDateTime createdDate;
    
    // Enums
    public enum Status {
        PAID, UNPAID, PARTIAL
    }
    
    public enum PaymentMethod {
        CASH, CARD, UPI, BANK_TRANSFER
    }
    
    // Constructors
    public Payment() {}
    
    public Payment(int tenantId, String monthYear, BigDecimal amount, PaymentMethod paymentMethod) {
        this.tenantId = tenantId;
        this.monthYear = monthYear;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.status = Status.UNPAID;
    }
    
    // Getters and Setters
    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }
    
    public int getTenantId() { return tenantId; }
    public void setTenantId(int tenantId) { this.tenantId = tenantId; }
    
    public String getMonthYear() { return monthYear; }
    public void setMonthYear(String monthYear) { this.monthYear = monthYear; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    
    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }
    
    @Override
    public String toString() {
        return String.format("Payment{id=%d, tenant=%d, month='%s', amount=%.2f, status=%s}", 
                           paymentId, tenantId, monthYear, amount, status);
    }
}
