
package com.airline.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.airline.dao.PaymentDAO;
import com.airline.dao.SeatDAO;
import com.airline.model.Booking;
import com.airline.model.Flight;
import com.airline.model.Payment;
import com.airline.model.Seat;
import com.airline.model.User;
import com.airline.service.BookingService;
import com.airline.service.FlightService;

public class CustomerDashboard extends JFrame {

    private final User user;
    private final FlightService flightService = new FlightService();
    private final BookingService bookingService = new BookingService();
    private final SeatDAO seatDAO = new SeatDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    private final JTextField originField = new JTextField(12);
    private final JTextField destinationField = new JTextField(12);

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{"ID", "Flight", "From", "To",
                            "Departure", "Arrival", "Price", "Status"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable flightTable = new JTable(tableModel);

    public CustomerDashboard(User user) {

        this.user = user;

        setTitle("Customer Dashboard");
        setSize(1100, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel welcome = new JLabel("Welcome, " + user.getFullName());
        welcome.setFont(new Font("Arial", Font.BOLD, 20));

        JButton historyButton = new JButton("My Bookings");
        JButton bookButton = new JButton("Book Selected Flight");
        JButton logoutButton = new JButton("Logout");

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(welcome);
        topPanel.add(historyButton);
        topPanel.add(bookButton);
        topPanel.add(logoutButton);

        JButton searchButton = new JButton("Search Flights");
        JButton allButton = new JButton("Show All Flights");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Origin:"));
        searchPanel.add(originField);
        searchPanel.add(new JLabel("Destination:"));
        searchPanel.add(destinationField);
        searchPanel.add(searchButton);
        searchPanel.add(allButton);

        flightTable.setRowHeight(25);
        flightTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(topPanel, BorderLayout.NORTH);
        northPanel.add(searchPanel, BorderLayout.SOUTH);

        setLayout(new BorderLayout(10, 10));
        add(northPanel, BorderLayout.NORTH);
        add(new JScrollPane(flightTable), BorderLayout.CENTER);

        searchButton.addActionListener(e ->
                loadFlights(flightService.searchFlights(
                        originField.getText(),
                        destinationField.getText())));

        allButton.addActionListener(e ->
                loadFlights(flightService.getAllFlights()));

        bookButton.addActionListener(e -> bookSelectedFlight());

        historyButton.addActionListener(e -> showBookingHistory());

        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        loadFlights(flightService.getAllFlights());
    }

    private void loadFlights(List<Flight> flights) {

        tableModel.setRowCount(0);

        for (Flight flight : flights) {
            tableModel.addRow(new Object[]{
                    flight.getFlightId(),
                    flight.getFlightNumber(),
                    flight.getOrigin(),
                    flight.getDestination(),
                    flight.getDepartureTime(),
                    flight.getArrivalTime(),
                    flight.getPrice(),
                    flight.getStatus()
            });
        }
    }

    private void bookSelectedFlight() {

        int selectedRow = flightTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a flight first.");
            return;
        }

        int modelRow = flightTable.convertRowIndexToModel(selectedRow);
        int flightId = (int) tableModel.getValueAt(modelRow, 0);

        List<Seat> seats = seatDAO.getSeatsByFlight(flightId);

        if (seats == null || seats.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No seats available for this flight.");
            return;
        }

        DefaultComboBoxModel<Seat> seatModel =
                new DefaultComboBoxModel<>();

        for (Seat seat : seats) {
            if (seat.isAvailable()) {
                seatModel.addElement(seat);
            }
        }

        if (seatModel.getSize() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Sorry! All seats are booked.");
            return;
        }

        JComboBox<Seat> seatBox = new JComboBox<>(seatModel);

        seatBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof Seat) {
                    Seat seat = (Seat) value;
                    setText(seat.getSeatNumber());
                }

                return this;
            }
        });

        int choice = JOptionPane.showConfirmDialog(
                this,
                seatBox,
                "Select Your Seat",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        Seat selectedSeat = (Seat) seatBox.getSelectedItem();

        if (selectedSeat == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Confirm booking for seat "
                        + selectedSeat.getSeatNumber() + "?",
                "Confirm Booking",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = bookingService.bookSeat(
                user.getUserId(),
                flightId,
                selectedSeat.getSeatId()
        );

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Flight booked successfully!");

            showBookingHistory();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Booking failed! The seat may already be booked.",
                    "Booking Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showBookingHistory() {

        List<Booking> bookings =
                bookingService.getBookingHistory(user.getUserId());

        if (bookings == null || bookings.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "You have no bookings yet.");
            return;
        }

        String[] columns = {
                "Booking ID", "Flight ID", "Seat ID",
                "Booking Date", "Status"
        };

        DefaultTableModel historyModel =
                new DefaultTableModel(columns, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        for (Booking booking : bookings) {
            historyModel.addRow(new Object[]{
                    booking.getBookingId(),
                    booking.getFlightId(),
                    booking.getSeatId(),
                    booking.getBookingDate(),
                    booking.getStatus()
            });
        }

        JTable historyTable = new JTable(historyModel);
        historyTable.setRowHeight(25);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton payButton = new JButton("Pay Selected Booking");
        JButton ticketButton = new JButton("View Ticket");
        JButton cancelButton = new JButton("Cancel Selected Booking");

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(payButton);
        buttonPanel.add(ticketButton);
        buttonPanel.add(cancelButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, "My Bookings", true);
        dialog.setSize(850, 320);
        dialog.setLocationRelativeTo(this);
        dialog.add(panel);

        // View Ticket
        ticketButton.addActionListener(e -> {

            int selectedRow = historyTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog,
                        "Please select a booking first.");
                return;
            }

            int bookingId = (int) historyModel.getValueAt(selectedRow, 0);

            Booking selectedBooking = bookings.stream()
                    .filter(b -> b.getBookingId() == bookingId)
                    .findFirst()
                    .orElse(null);

            if (selectedBooking == null ||
                    !"CONFIRMED".equals(selectedBooking.getStatus())) {
                JOptionPane.showMessageDialog(dialog,
                        "Ticket is not available for this booking.");
                return;
            }

            Payment existingPayment =
                    paymentDAO.getPaymentByBooking(bookingId);

            if (existingPayment == null ||
                    !"SUCCESS".equals(existingPayment.getPaymentStatus())) {
                JOptionPane.showMessageDialog(dialog,
                        "Please complete payment first.");
                return;
            }

            new TicketFrame(bookingId).setVisible(true);
        });

        // Pay Booking
        payButton.addActionListener(e -> {

            int selectedRow = historyTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog,
                        "Please select a booking first.");
                return;
            }

            int bookingId = (int) historyModel.getValueAt(selectedRow, 0);
            int flightId = (int) historyModel.getValueAt(selectedRow, 1);

            Booking selectedBooking = bookings.stream()
                    .filter(b -> b.getBookingId() == bookingId)
                    .findFirst()
                    .orElse(null);

            if (selectedBooking == null ||
                    !"CONFIRMED".equals(selectedBooking.getStatus())) {
                JOptionPane.showMessageDialog(dialog,
                        "This booking cannot be paid.");
                return;
            }

            Payment existingPayment =
                    paymentDAO.getPaymentByBooking(bookingId);

            if (existingPayment != null &&
                    "SUCCESS".equals(existingPayment.getPaymentStatus())) {
                JOptionPane.showMessageDialog(dialog,
                        "This booking has already been paid.");
                return;
            }

            Flight selectedFlight = flightService.getAllFlights()
                    .stream()
                    .filter(f -> f.getFlightId() == flightId)
                    .findFirst()
                    .orElse(null);

            if (selectedFlight == null) {
                JOptionPane.showMessageDialog(dialog,
                        "Flight information not found.");
                return;
            }

            dialog.dispose();

            new PaymentFrame(
                    bookingId,
                    selectedFlight.getPrice()
            ).setVisible(true);
        });

        // Cancel Booking
        cancelButton.addActionListener(e -> {

            int selectedRow = historyTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(dialog,
                        "Please select a booking first.");
                return;
            }

            int bookingId = (int) historyModel.getValueAt(selectedRow, 0);

            Booking selectedBooking = bookings.stream()
                    .filter(b -> b.getBookingId() == bookingId)
                    .findFirst()
                    .orElse(null);

            if (selectedBooking == null ||
                    !"CONFIRMED".equals(selectedBooking.getStatus())) {

                JOptionPane.showMessageDialog(dialog,
                        "Only confirmed bookings can be cancelled.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    dialog,
                    "Are you sure you want to cancel Booking ID "
                            + bookingId + "?\n\n"
                            + "The seat will become available again.\n"
                            + "Payment refund is not automatic.",
                    "Confirm Cancellation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            boolean success = bookingService.cancelBooking(
                    bookingId,
                    user.getUserId()
            );

            if (success) {

                JOptionPane.showMessageDialog(dialog,
                        "Booking cancelled successfully!\n"
                                + "The seat is now available again.");

                dialog.dispose();

                showBookingHistory();

            } else {

                JOptionPane.showMessageDialog(dialog,
                        "Booking cancellation failed!\n"
                                + "Please try again.",
                        "Cancellation Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }
}
