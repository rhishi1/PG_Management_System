package com.pgmgmt.dao;

import com.pgmgmt.model.Room;
import com.pgmgmt.util.DatabaseConfig;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Room operations
 */
public class RoomDAO {
    
    /**
     * Add a new room
     */
    public boolean addRoom(Room room) {
        String sql = "INSERT INTO room (room_number, type, features, rent_amount, status) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, room.getRoomNumber());
            stmt.setString(2, room.getType().toString());
            stmt.setString(3, room.getFeatures());
            stmt.setBigDecimal(4, room.getRentAmount());
            stmt.setString(5, room.getStatus().toString());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        room.setRoomId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding room: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Update an existing room
     */
    public boolean updateRoom(Room room) {
        String sql = "UPDATE room SET room_number=?, type=?, features=?, rent_amount=?, status=? WHERE room_id=?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, room.getRoomNumber());
            stmt.setString(2, room.getType().toString());
            stmt.setString(3, room.getFeatures());
            stmt.setBigDecimal(4, room.getRentAmount());
            stmt.setString(5, room.getStatus().toString());
            stmt.setInt(6, room.getRoomId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating room: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Delete a room
     */
    public boolean deleteRoom(int roomId) {
        String sql = "DELETE FROM room WHERE room_id=?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomId);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting room: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get room by ID
     */
    public Room getRoomById(int roomId) {
        String sql = "SELECT * FROM room WHERE room_id=?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRoom(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting room by ID: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get all rooms
     */
    public List<Room> getAllRooms() {
        String sql = "SELECT * FROM room ORDER BY room_number";
        List<Room> rooms = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                rooms.add(mapResultSetToRoom(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all rooms: " + e.getMessage());
        }
        
        return rooms;
    }
    
    /**
     * Get vacant rooms
     */
    public List<Room> getVacantRooms() {
        String sql = "SELECT * FROM room WHERE status='VACANT' ORDER BY room_number";
        List<Room> rooms = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                rooms.add(mapResultSetToRoom(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting vacant rooms: " + e.getMessage());
        }
        
        return rooms;
    }
    
    /**
     * Get occupied rooms
     */
    public List<Room> getOccupiedRooms() {
        String sql = "SELECT * FROM room WHERE status='OCCUPIED' ORDER BY room_number";
        List<Room> rooms = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                rooms.add(mapResultSetToRoom(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting occupied rooms: " + e.getMessage());
        }
        
        return rooms;
    }
    
    /**
     * Update room status
     */
    public boolean updateRoomStatus(int roomId, Room.Status status) {
        String sql = "UPDATE room SET status=? WHERE room_id=?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.toString());
            stmt.setInt(2, roomId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating room status: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Check if room number already exists
     */
    public boolean roomNumberExists(String roomNumber, int excludeRoomId) {
        String sql = "SELECT COUNT(*) FROM room WHERE room_number=? AND room_id!=?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, roomNumber);
            stmt.setInt(2, excludeRoomId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking room number existence: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get room occupancy statistics
     */
    public int[] getRoomOccupancyStats() {
        String sql = "SELECT status, COUNT(*) FROM room GROUP BY status";
        int[] stats = new int[2]; // [vacant, occupied]
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt(2);
                
                if ("VACANT".equals(status)) {
                    stats[0] = count;
                } else if ("OCCUPIED".equals(status)) {
                    stats[1] = count;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting room occupancy stats: " + e.getMessage());
        }
        
        return stats;
    }
    
    /**
     * Map ResultSet to Room object
     */
    private Room mapResultSetToRoom(ResultSet rs) throws SQLException {
        Room room = new Room();
        
        room.setRoomId(rs.getInt("room_id"));
        room.setRoomNumber(rs.getString("room_number"));
        room.setType(Room.Type.valueOf(rs.getString("type")));
        room.setFeatures(rs.getString("features"));
        room.setRentAmount(rs.getBigDecimal("rent_amount"));
        room.setStatus(Room.Status.valueOf(rs.getString("status")));
        
        Timestamp createdDate = rs.getTimestamp("created_date");
        if (createdDate != null) {
            room.setCreatedDate(createdDate.toLocalDateTime());
        }
        
        return room;
    }
}
