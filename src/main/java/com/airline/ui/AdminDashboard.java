
package com.airline.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.airline.dao.BookingDAO;
import com.airline.model.Flight;
import com.airline.model.User;
import com.airline.service.FlightService;

public class AdminDashboard extends JFrame {

    private final FlightService flightService = new FlightService();

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{"ID", "Flight", "Origin", "Destination",
                            "Departure", "Arrival", "Price", "Status"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(model);

    public AdminDashboard(User admin) {

        setTitle("Admin Dashboard - " + admin.getFullName());
        setSize(1250, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("ADMIN DASHBOARD");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JButton addButton = new JButton("Add Flight");
        JButton updateButton = new JButton("Update Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton bookingsButton = new JButton("View All Bookings & Payments");
        JButton refreshButton = new JButton("Refresh");
        JButton logoutButton = new JButton("Logout");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(title);
        top.add(addButton);
        top.add(updateButton);
        top.add(deleteButton);
        top.add(bookingsButton);
        top.add(refreshButton);
        top.add(logoutButton);

        table.setRowHeight(25);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        addButton.addActionListener(e -> addFlight());
        updateButton.addActionListener(e -> updateFlight());
        deleteButton.addActionListener(e -> deleteFlight());
        bookingsButton.addActionListener(e -> showAllBookings());
        refreshButton.addActionListener(e -> loadFlights());

        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        loadFlights();
    }

    private void loadFlights() {

        model.setRowCount(0);

        List<Flight> flights = flightService.getAllFlights();

        for (Flight flight : flights) {
            model.addRow(new Object[]{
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

    private void addFlight() {

        JTextField number = new JTextField();
        JTextField origin = new JTextField();
        JTextField destination = new JTextField();
        JTextField departure = new JTextField();
        JTextField arrival = new JTextField();
        JTextField price = new JTextField();

        JComboBox<String> status = new JComboBox<>(
                new String[]{"SCHEDULED", "DELAYED", "CANCELLED"});

        JPanel panel = new JPanel(new GridLayout(7, 2, 5, 5));

        panel.add(new JLabel("Flight Number:"));
        panel.add(number);
        panel.add(new JLabel("Origin:"));
        panel.add(origin);
        panel.add(new JLabel("Destination:"));
        panel.add(destination);
        panel.add(new JLabel("Departure (yyyy-MM-ddTHH:mm):"));
        panel.add(departure);
        panel.add(new JLabel("Arrival (yyyy-MM-ddTHH:mm):"));
        panel.add(arrival);
        panel.add(new JLabel("Price:"));
        panel.add(price);
        panel.add(new JLabel("Status:"));
        panel.add(status);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Add New Flight",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Flight flight = new Flight();

            flight.setFlightNumber(number.getText().trim());
            flight.setOrigin(origin.getText().trim());
            flight.setDestination(destination.getText().trim());
            flight.setDepartureTime(
                    LocalDateTime.parse(departure.getText().trim()));
            flight.setArrivalTime(
                    LocalDateTime.parse(arrival.getText().trim()));
            flight.setPrice(Double.parseDouble(price.getText().trim()));
            flight.setStatus((String) status.getSelectedItem());

            if (flightService.addFlight(flight)) {
                JOptionPane.showMessageDialog(this,
                        "Flight added successfully!");
                loadFlights();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Could not add flight. Check the information.");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid information. Please check date and price.");
        }
    }

    private void updateFlight() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a flight first.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        int flightId = (int) model.getValueAt(modelRow, 0);

        Flight flight = flightService.getAllFlights()
                .stream()
                .filter(f -> f.getFlightId() == flightId)
                .findFirst()
                .orElse(null);

        if (flight == null) {
            JOptionPane.showMessageDialog(this,
                    "Flight not found.");
            return;
        }

        JTextField number = new JTextField(flight.getFlightNumber());
        JTextField origin = new JTextField(flight.getOrigin());
        JTextField destination = new JTextField(flight.getDestination());
        JTextField departure = new JTextField(
                flight.getDepartureTime().toString());
        JTextField arrival = new JTextField(
                flight.getArrivalTime().toString());
        JTextField price = new JTextField(
                String.valueOf(flight.getPrice()));

        JComboBox<String> status = new JComboBox<>(
                new String[]{"SCHEDULED", "DELAYED", "CANCELLED"});

        status.setSelectedItem(flight.getStatus());

        JPanel panel = new JPanel(new GridLayout(7, 2, 5, 5));

        panel.add(new JLabel("Flight Number:"));
        panel.add(number);
        panel.add(new JLabel("Origin:"));
        panel.add(origin);
        panel.add(new JLabel("Destination:"));
        panel.add(destination);
        panel.add(new JLabel("Departure (yyyy-MM-ddTHH:mm):"));
        panel.add(departure);
        panel.add(new JLabel("Arrival (yyyy-MM-ddTHH:mm):"));
        panel.add(arrival);
        panel.add(new JLabel("Price:"));
        panel.add(price);
        panel.add(new JLabel("Status:"));
        panel.add(status);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Update Flight",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            flight.setFlightNumber(number.getText().trim());
            flight.setOrigin(origin.getText().trim());
            flight.setDestination(destination.getText().trim());
            flight.setDepartureTime(
                    LocalDateTime.parse(departure.getText().trim()));
            flight.setArrivalTime(
                    LocalDateTime.parse(arrival.getText().trim()));
            flight.setPrice(Double.parseDouble(price.getText().trim()));
            flight.setStatus((String) status.getSelectedItem());

            if (flightService.updateFlight(flight)) {
                JOptionPane.showMessageDialog(this,
                        "Flight updated successfully!");
                loadFlights();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Update failed. Please check the information.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid information. Please check date and price.");
        }
    }

    private void deleteFlight() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a flight first.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        int flightId = (int) model.getValueAt(modelRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this, "Delete this flight?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {

            if (flightService.deleteFlight(flightId)) {
                JOptionPane.showMessageDialog(this,
                        "Flight deleted successfully!");
                loadFlights();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Delete failed. This flight may have bookings.");
            }
        }
    }

    private void showAllBookings() {

        BookingDAO bookingDAO = new BookingDAO();

        List<Object[]> records = bookingDAO.getAllBookingsWithPayments();

        String[] columns = {
                "Booking ID",
                "Customer Name",
                "Email",
                "Flight",
                "Seat",
                "Booking Date",
                "Booking Status",
                "Payment Method",
                "Transaction ID",
                "Amount",
                "Payment Status"
        };

        DefaultTableModel bookingModel =
                new DefaultTableModel(columns, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        for (Object[] record : records) {
            bookingModel.addRow(record);
        }

        if (records.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No booking records found.",
                    "All Bookings & Payments",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        JTable bookingTable = new JTable(bookingModel);
        bookingTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        bookingTable.setRowHeight(25);

        int[] columnWidths = {
                85, 150, 190, 90, 65, 155, 120, 110, 150, 100, 110
        };

        for (int i = 0; i < columnWidths.length; i++) {
            bookingTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(columnWidths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(bookingTable);
        scrollPane.setPreferredSize(new java.awt.Dimension(1200, 400));

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "All Bookings & Payments",
                JOptionPane.PLAIN_MESSAGE
        );
    }
}
