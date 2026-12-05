
package com.airline.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Set;

import com.airline.util.DBConnection;

public class PaymentService {

    private static final Set<String> METHODS = Set.of(
            "BKASH", "NAGAD", "VISA", "MASTERCARD"
    );

    public boolean processPayment(int bookingId,
                                  String method,
                                  String transactionId) {

        if (bookingId <= 0 || method == null
                || transactionId == null
                || transactionId.isBlank()) {
            return false;
        }

        method = method.trim().toUpperCase();
        transactionId = transactionId.trim();

        if (!METHODS.contains(method)) {
            return false;
        }

        String bookingSql = """
                SELECT f.price, b.status
                FROM bookings b
                JOIN flights f ON b.flight_id = f.flight_id
                WHERE b.booking_id = ?
                FOR UPDATE
                """;

        String paymentCheck = """
                SELECT payment_id FROM payments
                WHERE booking_id = ? AND payment_status = 'SUCCESS'
                """;

        String insertSql = """
                INSERT INTO payments
                (booking_id, payment_method, amount,
                 transaction_id, payment_status, payment_date)
                VALUES (?, ?, ?, ?, 'SUCCESS', ?)
                """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                double amount;

                try (PreparedStatement ps =
                             con.prepareStatement(bookingSql)) {

                    ps.setInt(1, bookingId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()
                                || !"CONFIRMED".equals(
                                        rs.getString("status"))) {
                            con.rollback();
                            return false;
                        }

                        amount = rs.getDouble("price");
                    }
                }

                try (PreparedStatement ps =
                             con.prepareStatement(paymentCheck)) {

                    ps.setInt(1, bookingId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement ps =
                             con.prepareStatement(insertSql)) {

                    ps.setInt(1, bookingId);
                    ps.setString(2, method);
                    ps.setDouble(3, amount);
                    ps.setString(4, transactionId);
                    ps.setTimestamp(5,
                            Timestamp.valueOf(LocalDateTime.now()));

                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Payment Error: " + e.getMessage());
            return false;
        }
    }
}
