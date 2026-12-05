package com.airline.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.text.NumberFormat;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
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
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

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

    private final Color PRIMARY = new Color(35, 75, 145);
    private final Color DARK = new Color(25, 45, 85);
    private final Color BACKGROUND = new Color(242, 246, 252);
    private final Color BLUE = new Color(52, 120, 246);
    private final Color GREEN = new Color(25, 160, 115);
    private final Color ORANGE = new Color(240, 145, 45);
    private final Color RED = new Color(220, 75, 75);

    private final JTextField originField = new JTextField(12);
    private final JTextField destinationField = new JTextField(12);

    private final JLabel clockLabel = new JLabel();
    private final JLabel dateLabel = new JLabel();

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "ID", "Flight", "From", "To",
                            "Departure", "Arrival", "Price (BDT)", "Status"
                    }, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable flightTable = new JTable(tableModel);

    public CustomerDashboard(User user) {

        this.user = user;

        setTitle("Airline Reservation Management System - Customer Dashboard");
        setSize(1250, 750);
        setMinimumSize(new Dimension(1050, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);

        JPanel header = createHeader();

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(18, 25, 15, 25));

        JLabel sectionTitle = new JLabel("Available Flights");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 23));
        sectionTitle.setForeground(DARK);
        sectionTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sectionSubtitle =
                new JLabel("Search and book your preferred flight");
        sectionSubtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        sectionSubtitle.setForeground(new Color(105, 115, 130));
        sectionSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new javax.swing.BoxLayout(
                titlePanel, javax.swing.BoxLayout.Y_AXIS));
        titlePanel.setBackground(BACKGROUND);
        titlePanel.add(sectionTitle);
        titlePanel.add(javax.swing.Box.createVerticalStrut(5));
        titlePanel.add(sectionSubtitle);

        JPanel searchPanel = createSearchPanel();

        JPanel topContent = new JPanel(new BorderLayout(0, 15));
        topContent.setBackground(BACKGROUND);
        topContent.add(titlePanel, BorderLayout.NORTH);
        topContent.add(searchPanel, BorderLayout.SOUTH);

        styleFlightTable();

        JScrollPane scrollPane = new JScrollPane(flightTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(220, 226, 235)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 235)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(topContent, BorderLayout.NORTH);
        mainPanel.add(tablePanel, BorderLayout.CENTER);

        JPanel footer = createFooter();

        add(header, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        loadFlights(flightService.getAllFlights());

        startClock();
    }

    // ================= HEADER =================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JPanel welcomePanel = new JPanel();
        welcomePanel.setLayout(new javax.swing.BoxLayout(
                welcomePanel, javax.swing.BoxLayout.Y_AXIS));
        welcomePanel.setOpaque(false);

        JLabel title = new JLabel("AIRLINE RESERVATION SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setForeground(Color.WHITE);

        JLabel welcome = new JLabel(
                "Welcome, " + user.getFullName());
        welcome.setFont(new Font("Arial", Font.PLAIN, 14));
        welcome.setForeground(new Color(225, 235, 255));

        welcomePanel.add(title);
        welcomePanel.add(javax.swing.Box.createVerticalStrut(5));
        welcomePanel.add(welcome);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new javax.swing.BoxLayout(
                rightPanel, javax.swing.BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);

        clockLabel.setFont(new Font("Arial", Font.BOLD, 19));
        clockLabel.setForeground(Color.WHITE);
        clockLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        dateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        dateLabel.setForeground(new Color(220, 230, 250));
        dateLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        rightPanel.add(clockLabel);
        rightPanel.add(javax.swing.Box.createVerticalStrut(4));
        rightPanel.add(dateLabel);

        header.add(welcomePanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);

        return header;
    }

    // ================= SEARCH PANEL =================

    private JPanel createSearchPanel() {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 235)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JLabel originLabel = new JLabel("Origin");
        originLabel.setFont(new Font("Arial", Font.BOLD, 13));

        JLabel destinationLabel = new JLabel("Destination");
        destinationLabel.setFont(new Font("Arial", Font.BOLD, 13));

        styleTextField(originField);
        styleTextField(destinationField);

        JButton searchButton = createButton("Search Flights", BLUE);
        JButton allButton = createButton("Show All Flights", GREEN);
        JButton bookButton = createButton("Book Selected Flight", ORANGE);
        JButton historyButton = createButton("My Bookings", PRIMARY);
        JButton logoutButton = createButton("Logout", RED);

        panel.add(originLabel);
        panel.add(originField);
        panel.add(destinationLabel);
        panel.add(destinationField);
        panel.add(searchButton);
        panel.add(allButton);
        panel.add(bookButton);
        panel.add(historyButton);
        panel.add(logoutButton);

        searchButton.addActionListener(e ->
                loadFlights(flightService.searchFlights(
                        originField.getText(),
                        destinationField.getText()
                )));

        allButton.addActionListener(e -> {
            originField.setText("");
            destinationField.setText("");
            loadFlights(flightService.getAllFlights());
        });

        bookButton.addActionListener(e -> bookSelectedFlight());

        historyButton.addActionListener(e -> showBookingHistory());

        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        return panel;
    }

    // ================= TABLE DESIGN =================

    private void styleFlightTable() {

        flightTable.setRowHeight(35);
        flightTable.setFont(new Font("Arial", Font.PLAIN, 13));
        flightTable.setForeground(new Color(45, 55, 70));
        flightTable.setBackground(Color.WHITE);
        flightTable.setSelectionBackground(new Color(215, 230, 255));
        flightTable.setSelectionForeground(DARK);
        flightTable.setGridColor(new Color(230, 235, 242));
        flightTable.setShowVerticalLines(false);
        flightTable.setShowHorizontalLines(true);
        flightTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        flightTable.setAutoCreateRowSorter(true);

        JTableHeader header = flightTable.getTableHeader();
        header.setBackground(DARK);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < flightTable.getColumnCount(); i++) {
            flightTable.getColumnModel()
                    .getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    // ================= LOAD FLIGHTS =================

    private void loadFlights(List<Flight> flights) {

        tableModel.setRowCount(0);

        if (flights == null || flights.isEmpty()) {
            return;
        }

        NumberFormat currencyFormat =
                NumberFormat.getNumberInstance(Locale.US);

        for (Flight flight : flights) {

            tableModel.addRow(new Object[]{
                    flight.getFlightId(),
                    flight.getFlightNumber(),
                    flight.getOrigin(),
                    flight.getDestination(),
                    flight.getDepartureTime(),
                    flight.getArrivalTime(),
                    "BDT " + currencyFormat.format(flight.getPrice()),
                    flight.getStatus()
            });
        }
    }

    // ================= BOOK FLIGHT =================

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

        boolean hasAvailableSeat = seats.stream()
                .anyMatch(Seat::isAvailable);

        if (!hasAvailableSeat) {
            JOptionPane.showMessageDialog(this,
                    "Sorry! All seats are booked.");
            return;
        }

        // Arrange seats according to row and seat letter
        Map<String, Map<Character, Seat>> seatRows =
                new LinkedHashMap<>();

        for (Seat seat : seats) {

            String seatNumber = seat.getSeatNumber();

            if (seatNumber == null || seatNumber.length() < 2) {
                continue;
            }

            String rowNumber =
                    seatNumber.substring(0, seatNumber.length() - 1);

            char seatLetter = Character.toUpperCase(
                    seatNumber.charAt(seatNumber.length() - 1));

            seatRows.putIfAbsent(rowNumber, new LinkedHashMap<>());

            seatRows.get(rowNumber).put(seatLetter, seat);
        }

        if (seatRows.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Seat information is invalid.");
            return;
        }

        // Create seat selection window
        JDialog seatDialog = new JDialog(
                this, "Select Your Seat", true);

        seatDialog.setSize(560, 480);
        seatDialog.setMinimumSize(new Dimension(500, 400));
        seatDialog.setLocationRelativeTo(this);
        seatDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        seatDialog.setLayout(new BorderLayout(10, 10));

        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel title = new JLabel(
                "SELECT YOUR PREFERRED SEAT",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 19));
        title.setForeground(DARK);

        JLabel subtitle = new JLabel(
                "Choose an available seat from the aircraft layout.",
                SwingConstants.CENTER);

        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(Color.GRAY);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 5, 5));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // A B | AISLE | C D
        JPanel seatPanel = new JPanel(
                new GridLayout(seatRows.size(), 5, 10, 12));

        seatPanel.setBackground(Color.WHITE);
        seatPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        Seat[] selectedSeat = {null};
        JButton[] selectedButton = {null};
        boolean[] confirmed = {false};

        for (Map<Character, Seat> row : seatRows.values()) {

            char[] positions = {'A', 'B', 'X', 'C', 'D'};

            for (char position : positions) {

                if (position == 'X') {

                    JLabel aisle = new JLabel(
                            "AISLE", SwingConstants.CENTER);

                    aisle.setFont(new Font("Arial", Font.BOLD, 9));
                    aisle.setForeground(Color.GRAY);

                    seatPanel.add(aisle);
                    continue;
                }

                Seat seat = row.get(position);

                if (seat == null) {
                    seatPanel.add(new JLabel(""));
                    continue;
                }

                JButton seatButton = new JButton(
                        seat.getSeatNumber());

                seatButton.setFont(
                        new Font("Arial", Font.BOLD, 12));

                seatButton.setForeground(Color.WHITE);
                seatButton.setOpaque(true);
                seatButton.setFocusPainted(false);
                seatButton.setBorderPainted(false);
                seatButton.setPreferredSize(
                        new Dimension(65, 42));

                if (seat.isAvailable()) {

                    seatButton.setBackground(GREEN);
                    seatButton.setCursor(
                            new Cursor(Cursor.HAND_CURSOR));

                    seatButton.setToolTipText("Available");

                    seatButton.addActionListener(e -> {

                        if (selectedButton[0] != null) {
                            selectedButton[0].setBackground(GREEN);
                        }

                        selectedSeat[0] = seat;
                        selectedButton[0] = seatButton;

                        seatButton.setBackground(BLUE);
                    });

                } else {

                    seatButton.setBackground(RED);
                    seatButton.setEnabled(false);
                    seatButton.setToolTipText("Already Booked");
                }

                seatPanel.add(seatButton);
            }
        }

        JScrollPane seatScroll = new JScrollPane(seatPanel);
        seatScroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 226, 235)));

        mainPanel.add(seatScroll, BorderLayout.CENTER);

        // Seat status legend
        JPanel legendPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 8));

        legendPanel.setOpaque(false);

        JLabel availableLabel = new JLabel("● Available");
        availableLabel.setForeground(GREEN);

        JLabel selectedLabel = new JLabel("● Selected");
        selectedLabel.setForeground(BLUE);

        JLabel bookedLabel = new JLabel("● Booked");
        bookedLabel.setForeground(RED);

        legendPanel.add(availableLabel);
        legendPanel.add(selectedLabel);
        legendPanel.add(bookedLabel);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.add(legendPanel, BorderLayout.NORTH);

        JButton confirmButton = createButton(
                "Confirm Seat", GREEN);

        JButton closeButton = createButton(
                "Cancel", RED);

        JPanel actionPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 8));

        actionPanel.setOpaque(false);
        actionPanel.add(confirmButton);
        actionPanel.add(closeButton);

        bottomPanel.add(actionPanel, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        seatDialog.add(mainPanel);

        confirmButton.addActionListener(e -> {

            if (selectedSeat[0] == null) {

                JOptionPane.showMessageDialog(
                        seatDialog,
                        "Please select an available seat first.");

                return;
            }

            confirmed[0] = true;
            seatDialog.dispose();
        });

        closeButton.addActionListener(e -> {
            confirmed[0] = false;
            seatDialog.dispose();
        });

        seatDialog.setVisible(true);

        // Continue only if Confirm Seat was clicked
        if (!confirmed[0] || selectedSeat[0] == null) {
            return;
        }

        Seat chosenSeat = selectedSeat[0];

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Confirm booking for seat "
                        + chosenSeat.getSeatNumber() + "?",
                "Confirm Booking",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = bookingService.bookSeat(
                user.getUserId(),
                flightId,
                chosenSeat.getSeatId()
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

    // ================= BOOKING HISTORY =================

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
        historyTable.setRowHeight(32);
        historyTable.setFont(new Font("Arial", Font.PLAIN, 13));
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyTable.setAutoCreateRowSorter(true);

        JTableHeader historyHeader = historyTable.getTableHeader();
        historyHeader.setBackground(DARK);
        historyHeader.setForeground(Color.WHITE);
        historyHeader.setFont(new Font("Arial", Font.BOLD, 13));
        historyHeader.setPreferredSize(new Dimension(0, 38));

        JButton payButton = createButton("Pay Selected Booking", GREEN);
        JButton ticketButton = createButton("View Ticket", BLUE);
        JButton cancelButton = createButton("Cancel Selected Booking", RED);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane historyScroll = new JScrollPane(historyTable);
        panel.add(historyScroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 8));
        buttonPanel.setBackground(BACKGROUND);
        buttonPanel.add(payButton);
        buttonPanel.add(ticketButton);
        buttonPanel.add(cancelButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, "My Bookings", true);
        dialog.setSize(900, 380);
        dialog.setMinimumSize(new Dimension(750, 320));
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

            int modelRow = historyTable.convertRowIndexToModel(selectedRow);
            int bookingId = (int) historyModel.getValueAt(modelRow, 0);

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

            int modelRow = historyTable.convertRowIndexToModel(selectedRow);

            int bookingId = (int) historyModel.getValueAt(modelRow, 0);
            int flightId = (int) historyModel.getValueAt(modelRow, 1);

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

            int modelRow = historyTable.convertRowIndexToModel(selectedRow);
            int bookingId = (int) historyModel.getValueAt(modelRow, 0);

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

    // ================= BUTTON DESIGN =================

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        Color originalColor = color;

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(originalColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(originalColor);
            }
        });

        return button;
    }

    // ================= TEXT FIELD DESIGN =================

    private void styleTextField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(145, 36));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(195, 205, 220)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }

    // ================= BANGLADESH CLOCK =================

    private void startClock() {

        DateTimeFormatter timeFormatter =
                DateTimeFormatter.ofPattern("HH:mm:ss");

        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern(
                        "EEEE, dd MMMM yyyy", Locale.ENGLISH);

        Runnable updateClock = () -> {

            ZonedDateTime now =
                    ZonedDateTime.now(ZoneId.of("Asia/Dhaka"));

            clockLabel.setText(
                    now.format(timeFormatter) + " (BDT)");

            dateLabel.setText(
                    now.format(dateFormatter));
        };

        updateClock.run();

        Timer timer = new Timer(1000, e -> updateClock.run());
        timer.start();
    }

    // ================= FOOTER =================

    private JPanel createFooter() {

        JPanel footer = new JPanel();
        footer.setLayout(new javax.swing.BoxLayout(
                footer, javax.swing.BoxLayout.Y_AXIS));

        footer.setBackground(DARK);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel developer = new JLabel(
                "Developed by Hridoy Kumar Singha");

        developer.setFont(new Font("Arial", Font.BOLD, 12));
        developer.setForeground(Color.WHITE);
        developer.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel socialPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 3));
        socialPanel.setOpaque(false);

        socialPanel.add(createSocialLink(
                "Facebook",
                "https://www.facebook.com/hridoyKsingha"
        ));

        socialPanel.add(createSocialLink(
                "GitHub",
                "https://github.com/hridoyKsingha"
        ));

        socialPanel.add(createSocialLink(
                "LinkedIn",
                "https://www.linkedin.com/in/hridoy-kumar-singha/"
        ));

        JLabel copyright = new JLabel(
                "© " + java.time.Year.now().getValue()
                        + " Airline Reservation Management System. All Rights Reserved.");

        copyright.setFont(new Font("Arial", Font.PLAIN, 11));
        copyright.setForeground(new Color(195, 205, 225));
        copyright.setAlignmentX(Component.CENTER_ALIGNMENT);

        footer.add(developer);
        footer.add(socialPanel);
        footer.add(copyright);

        return footer;
    }

    // ================= SOCIAL LINKS =================

    private JLabel createSocialLink(String text, String url) {

        JLabel link = new JLabel(text);

        link.setFont(new Font("Arial", Font.PLAIN, 12));
        link.setForeground(new Color(140, 190, 255));
        link.setCursor(new Cursor(Cursor.HAND_CURSOR));

        link.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                try {

                    if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().browse(new URI(url));
                    }

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            CustomerDashboard.this,
                            "Unable to open the link.",
                            "Link Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                link.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                link.setForeground(new Color(140, 190, 255));
            }
        });

        return link;
    }
}