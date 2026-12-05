
package com.airline.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import com.airline.model.Payment;
import com.airline.util.DBConnection;

public class PaymentDAO {

    public boolean savePayment(Payment payment) {
        String sql = "INSERT INTO payments (booking_id, payment_method, amount, transaction_id, payment_status, payment_date) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, payment.getBookingId());
            ps.setString(2, payment.getPaymentMethod());
            ps.setDouble(3, payment.getAmount());
            ps.setString(4, payment.getTransactionId());
            ps.setString(5, payment.getPaymentStatus());
            ps.setTimestamp(6, Timestamp.valueOf(
                    payment.getPaymentDate()));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Payment Error: " + e.getMessage());
            return false;
        }
    }

    public Payment getPaymentByBooking(int bookingId) {
        String sql = "SELECT * FROM payments WHERE booking_id = ? ORDER BY payment_date DESC LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Payment payment = new Payment();
                payment.setPaymentId(rs.getInt("payment_id"));
                payment.setBookingId(rs.getInt("booking_id"));
                payment.setPaymentMethod(rs.getString("payment_method"));
                payment.setAmount(rs.getDouble("amount"));
                payment.setTransactionId(rs.getString("transaction_id"));
                payment.setPaymentStatus(rs.getString("payment_status"));

                Timestamp date = rs.getTimestamp("payment_date");
                if (date != null) {
                    payment.setPaymentDate(date.toLocalDateTime());
                }

                return payment;
            }

        } catch (SQLException e) {
            System.out.println("Payment Search Error: " + e.getMessage());
        }

        return null;
    }
}