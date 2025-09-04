package com.pgmgmt.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Room entity representing a PG room
 */
public class Room {
    private int roomId;
    private String roomNumber;
    private Type type;
    private String features;
    private BigDecimal rentAmount;
    private Status status;
    private LocalDateTime createdDate;
    
    // Enums
    public enum Type {
        SINGLE, SHARED
    }
    
    public enum Status {
        VACANT, OCCUPIED
    }
    
    // Constructors
    public Room() {}
    
    public Room(String roomNumber, Type type, String features, BigDecimal rentAmount) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.features = features;
        this.rentAmount = rentAmount;
        this.status = Status.VACANT;
    }
    
    // Getters and Setters
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    
    public String getFeatures() { return features; }
    public void setFeatures(String features) { this.features = features; }
    
    public BigDecimal getRentAmount() { return rentAmount; }
    public void setRentAmount(BigDecimal rentAmount) { this.rentAmount = rentAmount; }
    
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    
    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }
    
    @Override
    public String toString() {
        return String.format("Room{id=%d, number='%s', type=%s, rent=%.2f, status=%s}", 
                           roomId, roomNumber, type, rentAmount, status);
    }
}
