package com.pgmgmt.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Expense entity representing PG expenses
 */
public class Expense {
    private int expenseId;
    private Type type;
    private BigDecimal amount;
    private LocalDate expenseDate;
    private String description;
    private Integer assignedToTenant; // NULL for common expenses
    private LocalDateTime createdDate;
    
    // Enums
    public enum Type {
        ELECTRICITY, WATER, INTERNET, MAINTENANCE, OTHER
    }
    
    // Constructors
    public Expense() {}
    
    public Expense(Type type, BigDecimal amount, LocalDate expenseDate, String description) {
        this.type = type;
        this.amount = amount;
        this.expenseDate = expenseDate;
        this.description = description;
    }
    
    public Expense(Type type, BigDecimal amount, LocalDate expenseDate, String description, Integer assignedToTenant) {
        this(type, amount, expenseDate, description);
        this.assignedToTenant = assignedToTenant;
    }
    
    // Getters and Setters
    public int getExpenseId() { return expenseId; }
    public void setExpenseId(int expenseId) { this.expenseId = expenseId; }
    
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public LocalDate getExpenseDate() { return expenseDate; }
    public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Integer getAssignedToTenant() { return assignedToTenant; }
    public void setAssignedToTenant(Integer assignedToTenant) { this.assignedToTenant = assignedToTenant; }
    
    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }
    
    @Override
    public String toString() {
        return String.format("Expense{id=%d, type=%s, amount=%.2f, date=%s, tenant=%s}", 
                           expenseId, type, amount, expenseDate, 
                           assignedToTenant != null ? assignedToTenant : "Common");
    }
}
