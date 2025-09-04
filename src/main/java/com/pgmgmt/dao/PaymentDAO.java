package com.pgmgmt.dao;

import com.pgmgmt.model.Payment;
import com.pgmgmt.util.DatabaseConfig;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Payment operations
 */
public class PaymentDAO {
    
    /**
     * Add a new payment record
     */
    public boolean addPayment(Payment payment) {
        String sql = "INSERT INTO payment (tenant_id, month_year, amount, payment_date, status, payment_method, remarks) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, payment.getTenantId());
            stmt.setString(2, payment.getMonthYear());
            stmt.setBigDecimal(3, payment.getAmount());
            stmt.setDate(4, payment.getPaymentDate() != null ? Date.valueOf(payment.getPaymentDate()) : null);
            stmt.setString(5, payment.getStatus().toString());
            stmt.setString(6, payment.getPaymentMethod().toString());
            stmt.setString(7, payment.getRemarks());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        payment.setPaymentId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding payment: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Update payment record
     */
    public boolean updatePayment(Payment payment) {
        String sql = "UPDATE payment SET tenant_id=?, month_year=?, amount=?, payment_date=?, " +
                    "status=?, payment_method=?, remarks=? WHERE payment_id=?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, payment.getTenantId());
            stmt.setString(2, payment.getMonthYear());
            stmt.setBigDecimal(3, payment.getAmount());
            stmt.setDate(4, payment.getPaymentDate() != null ? Date.valueOf(payment.getPaymentDate()) : null);
            stmt.setString(5, payment.getStatus().toString());
            stmt.setString(6, payment.getPaymentMethod().toString());
            stmt.setString(7, payment.getRemarks());
            stmt.setInt(8, payment.getPaymentId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating payment: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get all payments
     */
    public List<Payment> getAllPayments() {
        String sql = "SELECT * FROM payment ORDER BY month_year DESC, tenant_id";
        List<Payment> payments = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all payments: " + e.getMessage());
        }
        
        return payments;
    }
    
    /**
     * Get payments by tenant ID
     */
    public List<Payment> getPaymentsByTenant(int tenantId) {
        String sql = "SELECT * FROM payment WHERE tenant_id=? ORDER BY month_year DESC";
        List<Payment> payments = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, tenantId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSetToPayment(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting payments by tenant: " + e.getMessage());
        }
        
        return payments;
    }
    
    /**
     * Get pending payments
     */
    public List<Payment> getPendingPayments() {
        String sql = "SELECT * FROM payment WHERE status='UNPAID' ORDER BY month_year, tenant_id";
        List<Payment> payments = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting pending payments: " + e.getMessage());
        }
        
        return payments;
    }
    
    /**
     * Mark payment as paid
     */
    public boolean markPaymentAsPaid(int paymentId, LocalDate paymentDate, Payment.PaymentMethod method, String remarks) {
        String sql = "UPDATE payment SET status='PAID', payment_date=?, payment_method=?, remarks=? WHERE payment_id=?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(paymentDate));
            stmt.setString(2, method.toString());
            stmt.setString(3, remarks);
            stmt.setInt(4, paymentId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error marking payment as paid: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get payment statistics
     */
    public BigDecimal getTotalCollectedAmount() {
        String sql = "SELECT SUM(amount) FROM payment WHERE status='PAID'";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal(1);
                return total != null ? total : BigDecimal.ZERO;
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting total collected amount: " + e.getMessage());
        }
        
        return BigDecimal.ZERO;
    }
    
    /**
     * Get pending amount
     */
    public BigDecimal getTotalPendingAmount() {
        String sql = "SELECT SUM(amount) FROM payment WHERE status='UNPAID'";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal(1);
                return total != null ? total : BigDecimal.ZERO;
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting total pending amount: " + e.getMessage());
        }
        
        return BigDecimal.ZERO;
    }
    
    /**
     * Map ResultSet to Payment object
     */
    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        
        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setTenantId(rs.getInt("tenant_id"));
        payment.setMonthYear(rs.getString("month_year"));
        payment.setAmount(rs.getBigDecimal("amount"));
        
        Date paymentDate = rs.getDate("payment_date");
        if (paymentDate != null) {
            payment.setPaymentDate(paymentDate.toLocalDate());
        }
        
        payment.setStatus(Payment.Status.valueOf(rs.getString("status")));
        payment.setPaymentMethod(Payment.PaymentMethod.valueOf(rs.getString("payment_method")));
        payment.setRemarks(rs.getString("remarks"));
        
        Timestamp createdDate = rs.getTimestamp("created_date");
        if (createdDate != null) {
            payment.setCreatedDate(createdDate.toLocalDateTime());
        }
        
        return payment;
    }
}
