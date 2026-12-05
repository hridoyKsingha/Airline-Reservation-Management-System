
package com.airline.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.airline.model.Booking;
import com.airline.util.DBConnection;

public class BookingDAO {

    // Create Booking
    public boolean createBooking(Booking booking) {

        String sql = "INSERT INTO bookings "
                + "(user_id, flight_id, seat_id, booking_date, status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, booking.getUserId());
            ps.setInt(2, booking.getFlightId());
            ps.setInt(3, booking.getSeatId());
            ps.setTimestamp(4,
                    Timestamp.valueOf(booking.getBookingDate()));
            ps.setString(5, booking.getStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Booking Error: " + e.getMessage());
            return false;
        }
    }

    // Customer: Booking History
    public List<Booking> getBookingsByUser(int userId) {

        List<Booking> bookings = new ArrayList<>();

        String sql = "SELECT * FROM bookings "
                + "WHERE user_id = ? "
                + "ORDER BY booking_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Booking booking = new Booking();

                    booking.setBookingId(rs.getInt("booking_id"));
                    booking.setUserId(rs.getInt("user_id"));
                    booking.setFlightId(rs.getInt("flight_id"));
                    booking.setSeatId(rs.getInt("seat_id"));

                    booking.setBookingDate(
                            rs.getTimestamp("booking_date")
                                    .toLocalDateTime());

                    booking.setStatus(rs.getString("status"));

                    bookings.add(booking);
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Booking History Error: " + e.getMessage());
        }

        return bookings;
    }

    // Cancel Booking
    public boolean cancelBooking(int bookingId) {

        String sql = "UPDATE bookings "
                + "SET status = 'CANCELLED' "
                + "WHERE booking_id = ? "
                + "AND status = 'CONFIRMED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(
                    "Cancel Booking Error: " + e.getMessage());
            return false;
        }
    }

    // Admin: View All Bookings With Payments
    public List<Object[]> getAllBookingsWithPayments() {

        return getBookingsWithPayments(null);
    }

    // Admin: View Bookings Of Selected Flight
    public List<Object[]> getBookingsWithPaymentsByFlight(int flightId) {

        return getBookingsWithPayments(flightId);
    }

    // Admin: Final Passenger List
    // Only CONFIRMED and PAID passengers
    public List<Object[]> getFinalPassengerListByFlight(int flightId) {

        List<Object[]> records = new ArrayList<>();

        String sql =
                "SELECT b.booking_id, u.full_name, u.email, "
                + "f.flight_number, s.seat_number, b.booking_date, "
                + "p.payment_status "
                + "FROM bookings b "
                + "JOIN users u ON b.user_id = u.user_id "
                + "JOIN flights f ON b.flight_id = f.flight_id "
                + "JOIN seats s ON b.seat_id = s.seat_id "
                + "JOIN payments p ON p.payment_id = ("
                + "SELECT p2.payment_id FROM payments p2 "
                + "WHERE p2.booking_id = b.booking_id "
                + "ORDER BY p2.payment_date DESC, "
                + "p2.payment_id DESC LIMIT 1) "
                + "WHERE b.flight_id = ? "
                + "AND UPPER(b.status) = 'CONFIRMED' "
                + "AND UPPER(p.payment_status) = 'SUCCESS' "
                + "ORDER BY s.seat_number ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, flightId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    records.add(new Object[]{
                            rs.getInt("booking_id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("flight_number"),
                            rs.getString("seat_number"),
                            rs.getTimestamp("booking_date"),
                            rs.getString("payment_status")
                    });
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Final Passenger List Error: " + e.getMessage());
        }

        return records;
    }

    // Private Helper: Booking and Payment Information
    private List<Object[]> getBookingsWithPayments(Integer flightId) {

        List<Object[]> records = new ArrayList<>();

        String sql =
                "SELECT b.booking_id, u.full_name, u.email, "
                + "f.flight_number, s.seat_number, b.booking_date, b.status, "
                + "p.payment_method, p.transaction_id, p.amount, "
                + "p.payment_status "
                + "FROM bookings b "
                + "JOIN users u ON b.user_id = u.user_id "
                + "JOIN flights f ON b.flight_id = f.flight_id "
                + "JOIN seats s ON b.seat_id = s.seat_id "
                + "LEFT JOIN payments p ON p.payment_id = ("
                + "SELECT p2.payment_id FROM payments p2 "
                + "WHERE p2.booking_id = b.booking_id "
                + "ORDER BY p2.payment_date DESC, "
                + "p2.payment_id DESC LIMIT 1) "
                + (flightId == null ? "" : "WHERE b.flight_id = ? ")
                + "ORDER BY b.booking_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (flightId != null) {
                ps.setInt(1, flightId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    records.add(new Object[]{
                            rs.getInt("booking_id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("flight_number"),
                            rs.getString("seat_number"),
                            rs.getTimestamp("booking_date"),
                            rs.getString("status"),

                            rs.getString("payment_method") == null
                                    ? "N/A"
                                    : rs.getString("payment_method"),

                            rs.getString("transaction_id") == null
                                    ? "N/A"
                                    : rs.getString("transaction_id"),

                            rs.getBigDecimal("amount") == null
                                    ? "N/A"
                                    : rs.getBigDecimal("amount"),

                            rs.getString("payment_status") == null
                                    ? "NOT PAID"
                                    : rs.getString("payment_status")
                    });
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Bookings & Payments Error: " + e.getMessage());
        }

        return records;
    }
}
