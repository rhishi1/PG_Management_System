package com.pgmgmt.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tenant entity representing a PG tenant
 */
public class Tenant {
    private int tenantId;
    private String name;
    private String contact;
    private int age;
    private Gender gender;
    private String idProof;
    private String idProofNumber;
    private String emergencyContact;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private int roomId;
    private Status status;
    private LocalDateTime createdDate;
    
    // Enums
    public enum Gender {
        MALE, FEMALE, OTHER
    }
    
    public enum Status {
        ACTIVE, INACTIVE
    }
    
    // Constructors
    public Tenant() {}
    
    public Tenant(String name, String contact, int age, Gender gender, 
                  String idProof, String idProofNumber, String emergencyContact,
                  LocalDate checkInDate, int roomId) {
        this.name = name;
        this.contact = contact;
        this.age = age;
        this.gender = gender;
        this.idProof = idProof;
        this.idProofNumber = idProofNumber;
        this.emergencyContact = emergencyContact;
        this.checkInDate = checkInDate;
        this.roomId = roomId;
        this.status = Status.ACTIVE;
    }
    
    // Getters and Setters
    public int getTenantId() { return tenantId; }
    public void setTenantId(int tenantId) { this.tenantId = tenantId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    
    public String getIdProof() { return idProof; }
    public void setIdProof(String idProof) { this.idProof = idProof; }
    
    public String getIdProofNumber() { return idProofNumber; }
    public void setIdProofNumber(String idProofNumber) { this.idProofNumber = idProofNumber; }
    
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
    
    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }
    
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }
    
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }
    
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    
    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }
    
    @Override
    public String toString() {
        return String.format("Tenant{id=%d, name='%s', contact='%s', room=%d, status=%s}", 
                           tenantId, name, contact, roomId, status);
    }
}
