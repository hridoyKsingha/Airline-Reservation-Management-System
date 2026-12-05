
package com.airline.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.airline.model.Flight;
import com.airline.util.DBConnection;

public class FlightDAO {

    private static final char[] SEAT_LETTERS = {'A', 'B', 'C', 'D'};

    public List<Flight> getAllFlights() {

        List<Flight> flights = new ArrayList<>();

        String sql = "SELECT * FROM flights ORDER BY departure_time";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                flights.add(mapFlight(rs));
            }

        } catch (SQLException e) {
            System.out.println("Flight Error: " + e.getMessage());
        }

        return flights;
    }

    public List<Flight> searchFlights(String origin, String destination) {

        List<Flight> flights = new ArrayList<>();

        String sql = """
                SELECT * FROM flights
                WHERE origin = ?
                AND destination = ?
                AND status = 'SCHEDULED'
                ORDER BY departure_time
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, origin);
            ps.setString(2, destination);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    flights.add(mapFlight(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Flight Search Error: " + e.getMessage());
        }

        return flights;
    }

    // ================= ADD FLIGHT WITH CUSTOM SEATS =================

    public boolean addFlight(Flight flight, int totalSeats) {

        if (flight == null || totalSeats < 1) {
            return false;
        }

        String flightSql = """
                INSERT INTO flights
                (flight_number, origin, destination,
                 departure_time, arrival_time, price, status,
                 booking_close_time)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        String seatSql = """
                INSERT INTO seats
                (flight_id, seat_number, is_available)
                VALUES (?, ?, TRUE)
                """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int flightId;

                try (PreparedStatement ps = con.prepareStatement(
                        flightSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, flight.getFlightNumber());
                    ps.setString(2, flight.getOrigin());
                    ps.setString(3, flight.getDestination());

                    ps.setTimestamp(4,
                            Timestamp.valueOf(flight.getDepartureTime()));

                    ps.setTimestamp(5,
                            Timestamp.valueOf(flight.getArrivalTime()));

                    ps.setDouble(6, flight.getPrice());
                    ps.setString(7, flight.getStatus());

                    if (flight.getBookingCloseTime() == null) {
                        ps.setNull(8, java.sql.Types.TIMESTAMP);
                    } else {
                        ps.setTimestamp(8,
                                Timestamp.valueOf(
                                        flight.getBookingCloseTime()));
                    }

                    int affectedRows = ps.executeUpdate();

                    if (affectedRows == 0) {
                        throw new SQLException(
                                "Flight could not be created.");
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Flight ID could not be generated.");
                        }

                        flightId = keys.getInt(1);
                    }
                }

                // Create exactly the requested number of seats

                try (PreparedStatement seatStatement =
                             con.prepareStatement(seatSql)) {

                    for (int i = 0; i < totalSeats; i++) {

                        int rowNumber = (i / 4) + 1;
                        char seatLetter = SEAT_LETTERS[i % 4];

                        String seatNumber =
                                rowNumber + String.valueOf(seatLetter);

                        seatStatement.setInt(1, flightId);
                        seatStatement.setString(2, seatNumber);

                        seatStatement.addBatch();
                    }

                    int[] results = seatStatement.executeBatch();

                    if (results.length != totalSeats) {
                        throw new SQLException(
                                "All requested seats could not be created.");
                    }
                }

                con.commit();

                System.out.println(
                        "Flight created successfully with "
                                + totalSeats + " seats. Flight ID: "
                                + flightId);

                return true;

            } catch (SQLException e) {

                con.rollback();

                System.out.println(
                        "Flight and seat creation failed: "
                                + e.getMessage());

                return false;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {

            System.out.println("Add Flight Error: " + e.getMessage());
            return false;
        }
    }

    // ================= UPDATE FLIGHT =================

    public boolean updateFlight(Flight flight) {

        String sql = """
                UPDATE flights
                SET flight_number=?, origin=?, destination=?,
                    departure_time=?, arrival_time=?, price=?, status=?,
                    booking_close_time=?
                WHERE flight_id=?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, flight.getFlightNumber());
            ps.setString(2, flight.getOrigin());
            ps.setString(3, flight.getDestination());

            ps.setTimestamp(4,
                    Timestamp.valueOf(flight.getDepartureTime()));

            ps.setTimestamp(5,
                    Timestamp.valueOf(flight.getArrivalTime()));

            ps.setDouble(6, flight.getPrice());
            ps.setString(7, flight.getStatus());

            if (flight.getBookingCloseTime() == null) {
                ps.setNull(8, java.sql.Types.TIMESTAMP);
            } else {
                ps.setTimestamp(8,
                        Timestamp.valueOf(flight.getBookingCloseTime()));
            }

            ps.setInt(9, flight.getFlightId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            System.out.println("Update Flight Error: " + e.getMessage());
            return false;
        }
    }

    // ================= DELETE FLIGHT =================

    public boolean deleteFlight(int flightId) {

        String sql = "DELETE FROM flights WHERE flight_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, flightId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            System.out.println("Delete Flight Error: " + e.getMessage());
            return false;
        }
    }

    // ================= MAP FLIGHT =================

    private Flight mapFlight(ResultSet rs) throws SQLException {

        Flight flight = new Flight();

        flight.setFlightId(rs.getInt("flight_id"));
        flight.setFlightNumber(rs.getString("flight_number"));
        flight.setOrigin(rs.getString("origin"));
        flight.setDestination(rs.getString("destination"));

        flight.setDepartureTime(
                rs.getTimestamp("departure_time").toLocalDateTime());

        flight.setArrivalTime(
                rs.getTimestamp("arrival_time").toLocalDateTime());

        flight.setPrice(rs.getDouble("price"));
        flight.setStatus(rs.getString("status"));

        Timestamp closeTimestamp =
                rs.getTimestamp("booking_close_time");

        flight.setBookingCloseTime(
                closeTimestamp == null
                        ? null
                        : closeTimestamp.toLocalDateTime());

        return flight;
    }
}
