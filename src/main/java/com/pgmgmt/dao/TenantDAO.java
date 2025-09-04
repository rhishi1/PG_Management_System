package com.pgmgmt.dao;

import com.pgmgmt.model.Tenant;
import com.pgmgmt.util.DatabaseConfig;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Tenant operations
 */
public class TenantDAO {
    
    /**
     * Add a new tenant
     */
    public boolean addTenant(Tenant tenant) {
        String sql = "INSERT INTO tenant (name, contact, age, gender, id_proof, id_proof_number, " +
                    "emergency_contact, check_in_date, room_id, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, tenant.getName());
            stmt.setString(2, tenant.getContact());
            stmt.setInt(3, tenant.getAge());
            stmt.setString(4, tenant.getGender().toString());
            stmt.setString(5, tenant.getIdProof());
            stmt.setString(6, tenant.getIdProofNumber());
            stmt.setString(7, tenant.getEmergencyContact());
            stmt.setDate(8, Date.valueOf(tenant.getCheckInDate()));
            stmt.setInt(9, tenant.getRoomId());
            stmt.setString(10, tenant.getStatus().toString());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get the generated tenant ID
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        tenant.setTenantId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding tenant: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Update an existing tenant
     */
    public boolean updateTenant(Tenant tenant) {
        String sql = "UPDATE tenant SET name=?, contact=?, age=?, gender=?, id_proof=?, " +
                    "id_proof_number=?, emergency_contact=?, check_in_date=?, check_out_date=?, " +
                    "room_id=?, status=? WHERE tenant_id=?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, tenant.getName());
            stmt.setString(2, tenant.getContact());
            stmt.setInt(3, tenant.getAge());
            stmt.setString(4, tenant.getGender().toString());
            stmt.setString(5, tenant.getIdProof());
            stmt.setString(6, tenant.getIdProofNumber());
            stmt.setString(7, tenant.getEmergencyContact());
            stmt.setDate(8, Date.valueOf(tenant.getCheckInDate()));
            stmt.setDate(9, tenant.getCheckOutDate() != null ? Date.valueOf(tenant.getCheckOutDate()) : null);
            stmt.setInt(10, tenant.getRoomId());
            stmt.setString(11, tenant.getStatus().toString());
            stmt.setInt(12, tenant.getTenantId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating tenant: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Delete a tenant
     */
    public boolean deleteTenant(int tenantId) {
        String sql = "DELETE FROM tenant WHERE tenant_id=?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, tenantId);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting tenant: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get tenant by ID
     */
    public Tenant getTenantById(int tenantId) {
        String sql = "SELECT * FROM tenant WHERE tenant_id=?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, tenantId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTenant(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting tenant by ID: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get all tenants
     */
    public List<Tenant> getAllTenants() {
        String sql = "SELECT * FROM tenant ORDER BY name";
        List<Tenant> tenants = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                tenants.add(mapResultSetToTenant(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all tenants: " + e.getMessage());
        }
        
        return tenants;
    }
    
    /**
     * Get active tenants
     */
    public List<Tenant> getActiveTenants() {
        String sql = "SELECT * FROM tenant WHERE status='ACTIVE' ORDER BY name";
        List<Tenant> tenants = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                tenants.add(mapResultSetToTenant(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting active tenants: " + e.getMessage());
        }
        
        return tenants;
    }
    
    /**
     * Search tenants by name or contact
     */
    public List<Tenant> searchTenants(String searchTerm) {
        String sql = "SELECT * FROM tenant WHERE name LIKE ? OR contact LIKE ? ORDER BY name";
        List<Tenant> tenants = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tenants.add(mapResultSetToTenant(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching tenants: " + e.getMessage());
        }
        
        return tenants;
    }
    
    /**
     * Check out a tenant
     */
    public boolean checkOutTenant(int tenantId, LocalDate checkOutDate) {
        String sql = "UPDATE tenant SET check_out_date=?, status='INACTIVE' WHERE tenant_id=?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(checkOutDate));
            stmt.setInt(2, tenantId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error checking out tenant: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Map ResultSet to Tenant object
     */
    private Tenant mapResultSetToTenant(ResultSet rs) throws SQLException {
        Tenant tenant = new Tenant();
        
        tenant.setTenantId(rs.getInt("tenant_id"));
        tenant.setName(rs.getString("name"));
        tenant.setContact(rs.getString("contact"));
        tenant.setAge(rs.getInt("age"));
        tenant.setGender(Tenant.Gender.valueOf(rs.getString("gender")));
        tenant.setIdProof(rs.getString("id_proof"));
        tenant.setIdProofNumber(rs.getString("id_proof_number"));
        tenant.setEmergencyContact(rs.getString("emergency_contact"));
        tenant.setCheckInDate(rs.getDate("check_in_date").toLocalDate());
        
        Date checkOutDate = rs.getDate("check_out_date");
        if (checkOutDate != null) {
            tenant.setCheckOutDate(checkOutDate.toLocalDate());
        }
        
        tenant.setRoomId(rs.getInt("room_id"));
        tenant.setStatus(Tenant.Status.valueOf(rs.getString("status")));
        
        Timestamp createdDate = rs.getTimestamp("created_date");
        if (createdDate != null) {
            tenant.setCreatedDate(createdDate.toLocalDateTime());
        }
        
        return tenant;
    }
}
