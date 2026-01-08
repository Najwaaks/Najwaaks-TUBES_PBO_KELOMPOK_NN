package com.percetakan.dao;

import com.percetakan.model.Payment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    private final DatabaseConnection dbConnection;

    public PaymentDAO(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    /* ================= CREATE PAYMENT ================= */
    public boolean createPayment(Payment payment) {
        String sql = """
            INSERT INTO payment 
            (id_order, id_customer, total_harga, payment_status, tanggal_payment)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, payment.getIdOrder());
            stmt.setInt(2, payment.getIdCustomer());
            stmt.setDouble(3, payment.getTotalHarga());
            stmt.setString(4, "SUDAH BAYAR");
            stmt.setTimestamp(5, Timestamp.valueOf(payment.getTanggalPayment()));
            
            boolean paymentCreated = stmt.executeUpdate() > 0;

            if (paymentCreated) {
                updateOrderPaymentStatus(payment.getIdOrder(), "SUDAH BAYAR");
            }

            return paymentCreated;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /* ================= GET PAYMENT BY ORDER ================= */
    public List<Payment> getPaymentsByOrder(int orderId) {
        List<Payment> payments = new ArrayList<>();

        String sql = """
            SELECT *
            FROM payment
            WHERE id_order = ?
            ORDER BY tanggal_payment DESC
        """;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                payments.add(mapPayment(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payments;
    }

    // PaymentDAO.java - PERBAIKI metode updateOrderPaymentStatus()
    private boolean updateOrderPaymentStatus(int orderId, String status) {
        String sql = "UPDATE orders SET payment_status = ? WHERE id_order = ?";
        
        try (Connection conn = dbConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, orderId);
            
            int rowsUpdated = stmt.executeUpdate();
            System.out.println("DEBUG: Updated " + rowsUpdated + " rows in orders table for order ID: " + orderId);
            
            return rowsUpdated > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /* ================= MAPPING ================= */
    private Payment mapPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setIdPayment(rs.getInt("id_payment"));
        payment.setIdOrder(rs.getInt("id_order"));
        payment.setIdCustomer(rs.getInt("id_customer"));
        payment.setTotalHarga(rs.getDouble("total_harga"));
        payment.setStatusPayment(rs.getString("payment_status"));
        payment.setTanggalPayment(
                rs.getTimestamp("tanggal_payment").toLocalDateTime()
        );
        return payment;
    }
}