
package com.airline.ui;

import com.airline.util.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.print.PrinterException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TicketFrame extends JFrame {

    private final int bookingId;
    private final JTextArea ticketArea = new JTextArea();

    public TicketFrame(int bookingId) {

        this.bookingId = bookingId;

        setTitle("Airline E-Ticket");
        setSize(600, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        ticketArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        ticketArea.setEditable(false);
        ticketArea.setMargin(new Insets(20, 20, 20, 20));

        JButton printButton = new JButton("Print / Save as PDF");

        printButton.addActionListener(e -> printTicket());

        add(new JScrollPane(ticketArea), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.add(printButton);

        add(bottom, BorderLayout.SOUTH);

        loadTicket();
    }

    private void loadTicket() {

        String sql = """
                SELECT b.booking_id, b.booking_date, b.status,
                       u.full_name, u.email,
                       f.flight_number, f.origin, f.destination,
                       f.departure_time, f.arrival_time, f.price,
                       s.seat_number,
                       p.payment_method, p.transaction_id,
                       p.payment_status
                FROM bookings b
                JOIN users u ON b.user_id = u.user_id
                JOIN flights f ON b.flight_id = f.flight_id
                JOIN seats s ON b.seat_id = s.seat_id
                LEFT JOIN payments p
                    ON b.booking_id = p.booking_id
                    AND p.payment_status = 'SUCCESS'
                WHERE b.booking_id = ?
                ORDER BY p.payment_date DESC
                LIMIT 1
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String ticket = """
                            ==============================================
                                  AIRLINE RESERVATION SYSTEM
                                      E-TICKET / RECEIPT
                            ==============================================

                            PASSENGER INFORMATION
                            ----------------------------------------------
                            Passenger Name : %s
                            Email          : %s

                            FLIGHT INFORMATION
                            ----------------------------------------------
                            Flight Number  : %s
                            From           : %s
                            To             : %s
                            Departure      : %s
                            Arrival        : %s

                            BOOKING INFORMATION
                            ----------------------------------------------
                            Booking ID     : %d
                            Booking Date   : %s
                            Seat Number    : %s
                            Booking Status : %s

                            PAYMENT INFORMATION
                            ----------------------------------------------
                            Amount         : BDT %.2f
                            Payment Method : %s
                            Transaction ID : %s
                            Payment Status : %s

                            ==============================================
                                  THANK YOU FOR CHOOSING US!
                            ==============================================
                            """.formatted(
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("flight_number"),
                            rs.getString("origin"),
                            rs.getString("destination"),
                            rs.getTimestamp("departure_time"),
                            rs.getTimestamp("arrival_time"),
                            rs.getInt("booking_id"),
                            rs.getTimestamp("booking_date"),
                            rs.getString("seat_number"),
                            rs.getString("status"),
                            rs.getDouble("price"),
                            rs.getString("payment_method") == null
                                    ? "NOT PAID"
                                    : rs.getString("payment_method"),
                            rs.getString("transaction_id") == null
                                    ? "N/A"
                                    : rs.getString("transaction_id"),
                            rs.getString("payment_status") == null
                                    ? "PENDING"
                                    : rs.getString("payment_status")
                    );

                    ticketArea.setText(ticket);

                } else {
                    ticketArea.setText("Ticket information not found.");
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Could not load ticket: " + e.getMessage());
        }
    }

    private void printTicket() {

        try {
            boolean printed = ticketArea.print();

            if (printed) {
                JOptionPane.showMessageDialog(this,
                        "Print completed.");
            }

        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this,
                    "Printing failed: " + e.getMessage());
        }
    }
}
