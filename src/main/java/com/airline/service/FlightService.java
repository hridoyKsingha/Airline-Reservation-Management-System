
package com.airline.service;

import java.util.List;

import com.airline.dao.FlightDAO;
import com.airline.model.Flight;

public class FlightService {

    private final FlightDAO flightDAO = new FlightDAO();

    public List<Flight> getAllFlights() {
        return flightDAO.getAllFlights();
    }

    public List<Flight> searchFlights(String origin, String destination) {

        if (origin == null || origin.isBlank()
                || destination == null || destination.isBlank()) {
            return List.of();
        }

        if (origin.trim().equalsIgnoreCase(destination.trim())) {
            return List.of();
        }

        return flightDAO.searchFlights(
                origin.trim(), destination.trim());
    }

    public boolean addFlight(Flight flight, int totalSeats) {

        if (flight == null
                || flight.getFlightNumber() == null
                || flight.getOrigin() == null
                || flight.getDestination() == null
                || flight.getDepartureTime() == null
                || flight.getArrivalTime() == null) {
            return false;
        }

        if (totalSeats < 1
                || flight.getPrice() <= 0
                || flight.getOrigin().isBlank()
                || flight.getDestination().isBlank()
                || flight.getDepartureTime().isAfter(flight.getArrivalTime())
                || flight.getOrigin().equalsIgnoreCase(
                        flight.getDestination())) {
            return false;
        }

        return flightDAO.addFlight(flight, totalSeats);
    }

    public boolean updateFlight(Flight flight) {

        if (flight == null || flight.getFlightId() <= 0) {
            return false;
        }

        return flightDAO.updateFlight(flight);
    }

    public boolean deleteFlight(int flightId) {

        if (flightId <= 0) {
            return false;
        }

        return flightDAO.deleteFlight(flightId);
    }
}