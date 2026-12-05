
package com.airline.dao;

import com.airline.model.Seat;
import com.airline.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SeatDAO {

    public List<Seat> getSeatsByFlight(int flightId) {
        List<Seat> seats = new ArrayList<>();
        String sql = "SELECT * FROM seats WHERE flight_id = ? ORDER BY seat_number";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, flightId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Seat seat = new Seat();
                seat.setSeatId(rs.getInt("seat_id"));
                seat.setFlightId(rs.getInt("flight_id"));
                seat.setSeatNumber(rs.getString("seat_number"));
                seat.setAvailable(rs.getBoolean("is_available"));
                seats.add(seat);
            }

        } catch (SQLException e) {
            System.out.println("Seat Error: " + e.getMessage());
        }

        return seats;
    }

    public boolean addSeat(int flightId, String seatNumber) {
        String sql = "INSERT INTO seats (flight_id, seat_number, is_available) VALUES (?, ?, TRUE)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, flightId);
            ps.setString(2, seatNumber);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Add Seat Error: " + e.getMessage());
            return false;
        }
    }
}