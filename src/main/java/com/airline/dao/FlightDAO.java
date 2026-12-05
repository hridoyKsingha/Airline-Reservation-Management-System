
package com.airline.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.airline.model.Flight;
import com.airline.util.DBConnection;

public class FlightDAO {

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

        String sql = "SELECT * FROM flights WHERE origin = ? AND destination = ? AND status = 'SCHEDULED' ORDER BY departure_time";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, origin);
            ps.setString(2, destination);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                flights.add(mapFlight(rs));
            }

        } catch (SQLException e) {
            System.out.println("Flight Search Error: " + e.getMessage());
        }

        return flights;
    }

    public boolean addFlight(Flight flight) {
        String sql = "INSERT INTO flights (flight_number, origin, destination, departure_time, arrival_time, price, status) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, flight.getFlightNumber());
            ps.setString(2, flight.getOrigin());
            ps.setString(3, flight.getDestination());
            ps.setTimestamp(4, Timestamp.valueOf(flight.getDepartureTime()));
            ps.setTimestamp(5, Timestamp.valueOf(flight.getArrivalTime()));
            ps.setDouble(6, flight.getPrice());
            ps.setString(7, flight.getStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Add Flight Error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateFlight(Flight flight) {
        String sql = "UPDATE flights SET flight_number=?, origin=?, destination=?, departure_time=?, arrival_time=?, price=?, status=? WHERE flight_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, flight.getFlightNumber());
            ps.setString(2, flight.getOrigin());
            ps.setString(3, flight.getDestination());
            ps.setTimestamp(4, Timestamp.valueOf(flight.getDepartureTime()));
            ps.setTimestamp(5, Timestamp.valueOf(flight.getArrivalTime()));
            ps.setDouble(6, flight.getPrice());
            ps.setString(7, flight.getStatus());
            ps.setInt(8, flight.getFlightId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Update Flight Error: " + e.getMessage());
            return false;
        }
    }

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

        return flight;
    }
}