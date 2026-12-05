
package com.airline.model;

import java.time.LocalDateTime;

public class Booking {

    private int bookingId;
    private int userId;
    private int flightId;
    private int seatId;
    private LocalDateTime bookingDate;
    private String status;

    public Booking() {
    }

    public Booking(int bookingId, int userId, int flightId,
                   int seatId, LocalDateTime bookingDate,
                   String status) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.flightId = flightId;
        this.seatId = seatId;
        this.bookingDate = bookingDate;
        this.status = status;
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getFlightId() { return flightId; }
    public void setFlightId(int flightId) { this.flightId = flightId; }

    public int getSeatId() { return seatId; }
    public void setSeatId(int seatId) { this.seatId = seatId; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}