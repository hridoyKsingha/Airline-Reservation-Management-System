
package com.airline.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.airline.model.Booking;
import com.airline.util.DBConnection;

public class BookingService {

    public boolean bookSeat(int userId, int flightId, int seatId) {

        String checkBookingTime = """
                SELECT departure_time, booking_close_time
                FROM flights
                WHERE flight_id = ?
                FOR UPDATE
                """;

        String checkSeat = """
                SELECT is_available
                FROM seats
                WHERE seat_id = ? AND flight_id = ?
                FOR UPDATE
                """;

        String updateSeat = """
                UPDATE seats
                SET is_available = FALSE
                WHERE seat_id = ? AND flight_id = ?
                """;

        String insertBooking = """
                INSERT INTO bookings
                (user_id, flight_id, seat_id, booking_date, status)
                VALUES (?, ?, ?, ?, 'CONFIRMED')
                """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                LocalDateTime departureTime;
                LocalDateTime customCloseTime;

                // Check flight booking closing time
                try (PreparedStatement ps =
                             con.prepareStatement(checkBookingTime)) {

                    ps.setInt(1, flightId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        departureTime = rs.getTimestamp(
                                "departure_time").toLocalDateTime();

                        Timestamp closeTimestamp =
                                rs.getTimestamp("booking_close_time");

                        customCloseTime = closeTimestamp == null
                                ? null
                                : closeTimestamp.toLocalDateTime();
                    }
                }

                LocalDateTime closingTime = customCloseTime != null
                        ? customCloseTime
                        : departureTime.minusHours(1);

                if (!LocalDateTime.now().isBefore(closingTime)) {
                    con.rollback();
                    System.out.println("Booking Closed!");
                    return false;
                }

                // Check seat availability
                boolean available;

                try (PreparedStatement ps = con.prepareStatement(checkSeat)) {

                    ps.setInt(1, seatId);
                    ps.setInt(2, flightId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        available = rs.getBoolean("is_available");
                    }
                }

                if (!available) {
                    con.rollback();
                    return false;
                }

                // Reserve seat
                try (PreparedStatement ps = con.prepareStatement(updateSeat)) {

                    ps.setInt(1, seatId);
                    ps.setInt(2, flightId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                // Create booking
                try (PreparedStatement ps =
                             con.prepareStatement(insertBooking)) {

                    ps.setInt(1, userId);
                    ps.setInt(2, flightId);
                    ps.setInt(3, seatId);
                    ps.setTimestamp(4,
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

            System.out.println("Booking Error: " + e.getMessage());
            return false;
        }
    }

    public List<Booking> getBookingHistory(int userId) {

        List<Booking> bookings = new ArrayList<>();

        String sql = """
                SELECT * FROM bookings
                WHERE user_id = ?
                ORDER BY booking_date DESC
                """;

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

            System.out.println("Booking History Error: " + e.getMessage());
        }

        return bookings;
    }

    public boolean cancelBooking(int bookingId, int userId) {

        String findSeat = """
                SELECT seat_id, flight_id
                FROM bookings
                WHERE booking_id = ? AND user_id = ?
                AND status = 'CONFIRMED'
                FOR UPDATE
                """;

        String cancel = """
                UPDATE bookings SET status = 'CANCELLED'
                WHERE booking_id = ? AND user_id = ?
                """;

        String releaseSeat = """
                UPDATE seats SET is_available = TRUE
                WHERE seat_id = ? AND flight_id = ?
                """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int seatId;
                int flightId;

                try (PreparedStatement ps = con.prepareStatement(findSeat)) {

                    ps.setInt(1, bookingId);
                    ps.setInt(2, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        seatId = rs.getInt("seat_id");
                        flightId = rs.getInt("flight_id");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(cancel)) {

                    ps.setInt(1, bookingId);
                    ps.setInt(2, userId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps =
                             con.prepareStatement(releaseSeat)) {

                    ps.setInt(1, seatId);
                    ps.setInt(2, flightId);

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

            System.out.println("Cancellation Error: " + e.getMessage());
            return false;
        }
    }
}