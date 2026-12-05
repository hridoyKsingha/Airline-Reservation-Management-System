
package com.airline.ui;

import com.airline.dao.BookingDAO;
import com.airline.model.Flight;
import com.airline.model.User;
import com.airline.service.FlightService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import java.awt.*;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

public class AdminDashboard extends JFrame {

    private final FlightService flightService = new FlightService();

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                            "ID", "Flight", "Origin", "Destination",
                            "Departure", "Arrival", "Price (BDT)", "Status"
                    }, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(model);

    private JLabel totalFlightsValue;
    private JLabel scheduledValue;
    private JLabel delayedValue;
    private JLabel cancelledValue;
    private JLabel clockLabel;
    private JLabel dateLabel;

    private final Color primaryColor = new Color(35, 75, 145);
    private final Color backgroundColor = new Color(242, 246, 252);

    public AdminDashboard(User admin) {

        setTitle("Admin Dashboard - " + admin.getFullName());
        setSize(1350, 850);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(backgroundColor);
        setLayout(new BorderLayout());

        add(createHeader(admin), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);

        startClock();
        loadFlights();
    }

    // ================= HEADER =================

    private JPanel createHeader(User admin) {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(primaryColor);
        header.setBorder(new EmptyBorder(18, 30, 18, 30));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("AIRLINE ADMINISTRATION");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel welcome = new JLabel("Welcome, " + admin.getFullName());
        welcome.setForeground(new Color(220, 232, 255));
        welcome.setFont(new Font("Arial", Font.PLAIN, 14));

        left.add(title);
        left.add(Box.createVerticalStrut(7));
        left.add(welcome);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        clockLabel = new JLabel("--:--:--");
        clockLabel.setForeground(Color.WHITE);
        clockLabel.setFont(new Font("Arial", Font.BOLD, 23));
        clockLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        dateLabel = new JLabel("--");
        dateLabel.setForeground(new Color(220, 232, 255));
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        dateLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        right.add(clockLabel);
        right.add(Box.createVerticalStrut(5));
        right.add(dateLabel);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    // ================= MAIN CONTENT =================

    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(15, 18));
        main.setBackground(backgroundColor);
        main.setBorder(new EmptyBorder(22, 25, 18, 25));

        JPanel topContent = new JPanel();
        topContent.setOpaque(false);
        topContent.setLayout(new BoxLayout(topContent, BoxLayout.Y_AXIS));

        JLabel sectionTitle = new JLabel("Dashboard Overview");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 22));
        sectionTitle.setForeground(new Color(35, 45, 65));
        sectionTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Manage flights, bookings and payments");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(110, 120, 140));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        topContent.add(sectionTitle);
        topContent.add(Box.createVerticalStrut(5));
        topContent.add(subtitle);
        topContent.add(Box.createVerticalStrut(18));

        JPanel statistics = new JPanel(new GridLayout(1, 4, 15, 0));
        statistics.setOpaque(false);

        totalFlightsValue = new JLabel("0");
        scheduledValue = new JLabel("0");
        delayedValue = new JLabel("0");
        cancelledValue = new JLabel("0");

        statistics.add(createStatCard(
                "TOTAL FLIGHTS", totalFlightsValue,
                new Color(49, 105, 190)));

        statistics.add(createStatCard(
                "SCHEDULED", scheduledValue,
                new Color(24, 155, 115)));

        statistics.add(createStatCard(
                "DELAYED", delayedValue,
                new Color(230, 155, 45)));

        statistics.add(createStatCard(
                "CANCELLED", cancelledValue,
                new Color(210, 75, 85)));

        topContent.add(statistics);
        topContent.add(Box.createVerticalStrut(20));
        topContent.add(createActionPanel());

        JPanel tableContainer = new JPanel(new BorderLayout(0, 10));
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 231, 240)),
                        new EmptyBorder(15, 15, 15, 15)));

        JLabel tableTitle = new JLabel("Flight Management");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 18));
        tableTitle.setForeground(new Color(35, 45, 65));

        styleTable();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        tableContainer.add(tableTitle, BorderLayout.NORTH);
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        main.add(topContent, BorderLayout.NORTH);
        main.add(tableContainer, BorderLayout.CENTER);

        return main;
    }

    // ================= STATISTICS =================

    private JPanel createStatCard(
            String title, JLabel value, Color accent) {

        JPanel card = new JPanel(new BorderLayout(5, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 5, 0, 0, accent),
                        new EmptyBorder(15, 15, 15, 15)));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 12));
        heading.setForeground(new Color(110, 120, 140));

        value.setFont(new Font("Arial", Font.BOLD, 30));
        value.setForeground(accent);

        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // ================= ACTION PANEL =================

    private JPanel createActionPanel() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(5, 5, 5, 5));

        JButton addButton = createButton(
                "Add Flight", new Color(35, 145, 105));

        JButton updateButton = createButton(
                "Update Selected", new Color(45, 105, 185));

        JButton deleteButton = createButton(
                "Delete Selected", new Color(205, 70, 80));

        JButton bookingsButton = createButton(
                "View Bookings & Payments",
                new Color(115, 80, 175));

        JButton finalListButton = createButton(
                "View Final Passenger List",
                new Color(20, 135, 145));

        JButton refreshButton = createButton(
                "Refresh", new Color(80, 95, 115));

        JButton logoutButton = createButton(
                "Logout", new Color(190, 115, 40));

        addButton.addActionListener(e -> addFlight());
        updateButton.addActionListener(e -> updateFlight());
        deleteButton.addActionListener(e -> deleteFlight());

        bookingsButton.addActionListener(
                e -> showSelectedFlightBookings());

        finalListButton.addActionListener(
                e -> showFinalPassengerList());

        refreshButton.addActionListener(e -> loadFlights());

        logoutButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(bookingsButton);
        panel.add(finalListButton);
        panel.add(refreshButton);
        panel.add(logoutButton);

        return panel;
    }

    // ================= BUTTON DESIGN =================

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(11, 15, 11, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(color.darker());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    // ================= TABLE DESIGN =================

    private void styleTable() {

        table.setRowHeight(34);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setForeground(new Color(45, 55, 75));
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(230, 235, 242));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(215, 230, 250));
        table.setSelectionForeground(new Color(30, 50, 80));
        table.setAutoCreateRowSorter(true);

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        table.getTableHeader().setBackground(
                new Color(230, 237, 248));

        table.getTableHeader().setForeground(
                new Color(35, 65, 110));

        table.getTableHeader().setPreferredSize(
                new Dimension(0, 38));

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }
    }

    // ================= FOOTER =================

    private JPanel createFooter() {

        JPanel footer = new JPanel();
        footer.setBackground(new Color(230, 237, 248));
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel developer = new JLabel(
                "Developed by Hridoy Kumar Singha");

        developer.setFont(new Font("Arial", Font.BOLD, 12));
        developer.setForeground(new Color(55, 65, 85));
        developer.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel socialLinks = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 4));

        socialLinks.setOpaque(false);

        socialLinks.add(createLink("Facebook",
                "https://www.facebook.com/hridoyKsingha"));

        socialLinks.add(createLink("GitHub",
                "https://github.com/hridoyKsingha"));

        socialLinks.add(createLink("LinkedIn",
                "https://www.linkedin.com/in/hridoy-kumar-singha/"));

        JLabel copyright = new JLabel(
                "© " + Year.now().getValue()
                        + " Airline Reservation Management System. All Rights Reserved.");

        copyright.setFont(new Font("Arial", Font.PLAIN, 11));
        copyright.setForeground(new Color(100, 110, 130));
        copyright.setAlignmentX(Component.CENTER_ALIGNMENT);

        footer.add(developer);
        footer.add(Box.createVerticalStrut(3));
        footer.add(socialLinks);
        footer.add(Box.createVerticalStrut(3));
        footer.add(copyright);

        return footer;
    }

    private JButton createLink(String text, String url) {

        JButton link = new JButton(text);

        link.setFont(new Font("Arial", Font.PLAIN, 12));
        link.setForeground(new Color(35, 95, 175));
        link.setBorderPainted(false);
        link.setContentAreaFilled(false);
        link.setFocusPainted(false);
        link.setCursor(new Cursor(Cursor.HAND_CURSOR));

        link.addActionListener(e -> {
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(new URI(url));
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this, "Could not open the link.");
            }
        });

        return link;
    }

    // ================= BANGLADESH CLOCK =================

    private void startClock() {

        DateTimeFormatter timeFormatter =
                DateTimeFormatter.ofPattern("HH:mm:ss");

        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");

        Timer timer = new Timer(1000, e -> {

            LocalDateTime now = LocalDateTime.now(
                    ZoneId.of("Asia/Dhaka"));

            clockLabel.setText(now.format(timeFormatter));
            dateLabel.setText(now.format(dateFormatter));
        });

        timer.start();
    }

    // ================= LOAD FLIGHTS =================

    private void loadFlights() {

        model.setRowCount(0);

        List<Flight> flights = flightService.getAllFlights();

        int scheduled = 0;
        int delayed = 0;
        int cancelled = 0;

        for (Flight flight : flights) {

            model.addRow(new Object[]{
                    flight.getFlightId(),
                    flight.getFlightNumber(),
                    flight.getOrigin(),
                    flight.getDestination(),
                    flight.getDepartureTime(),
                    flight.getArrivalTime(),
                    String.format("%.2f", flight.getPrice()),
                    flight.getStatus()
            });

            if ("SCHEDULED".equalsIgnoreCase(flight.getStatus())) {
                scheduled++;
            } else if ("DELAYED".equalsIgnoreCase(flight.getStatus())) {
                delayed++;
            } else if ("CANCELLED".equalsIgnoreCase(flight.getStatus())) {
                cancelled++;
            }
        }

        totalFlightsValue.setText(String.valueOf(flights.size()));
        scheduledValue.setText(String.valueOf(scheduled));
        delayedValue.setText(String.valueOf(delayed));
        cancelledValue.setText(String.valueOf(cancelled));
    }

    // ================= DATE AND TIME SPINNER =================

    private JSpinner createDateTimeSpinner(LocalDateTime initial) {

        Date date = Date.from(
                initial.atZone(ZoneId.systemDefault()).toInstant());

        SpinnerDateModel dateModel =
                new SpinnerDateModel(date, null, null,
                        java.util.Calendar.SECOND);

        JSpinner spinner = new JSpinner(dateModel);

        JSpinner.DateEditor editor =
                new JSpinner.DateEditor(
                        spinner, "yyyy-MM-dd HH:mm:ss");

        spinner.setEditor(editor);
        spinner.setFont(new Font("Arial", Font.PLAIN, 13));
        spinner.setPreferredSize(new Dimension(190, 32));

        return spinner;
    }

    private LocalDateTime getSpinnerDateTime(JSpinner spinner) {

        Date date = (Date) spinner.getValue();

        return LocalDateTime.ofInstant(
                date.toInstant(),
                ZoneId.systemDefault());
    }

    // ================= ADD FLIGHT =================

    private void addFlight() {

        JTextField number = new JTextField();
        JTextField origin = new JTextField();
        JTextField destination = new JTextField();

        LocalDateTime midnight =
                LocalDateTime.now(ZoneId.of("Asia/Dhaka"))
                        .toLocalDate()
                        .atStartOfDay();

        JSpinner departure = createDateTimeSpinner(midnight);
        JSpinner arrival = createDateTimeSpinner(midnight);

        JTextField price = new JTextField();

        JSpinner totalSeats = new JSpinner(
                new SpinnerNumberModel(20, 1, 10000, 1));

        totalSeats.setPreferredSize(new Dimension(150, 30));

        JComboBox<String> status = new JComboBox<>(
                new String[]{"SCHEDULED", "DELAYED", "CANCELLED"});

        JCheckBox customClosing = new JCheckBox(
                "Use Custom Booking Closing Time");

        JSpinner closingTime = createDateTimeSpinner(
                midnight.minusHours(1));

        closingTime.setEnabled(false);

        customClosing.addActionListener(e ->
                closingTime.setEnabled(customClosing.isSelected()));

        JPanel closingPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 5, 0));

        closingPanel.add(customClosing);
        closingPanel.add(closingTime);

        JPanel panel = new JPanel(new GridLayout(9, 2, 8, 8));

        panel.add(new JLabel("Flight Number:"));
        panel.add(number);

        panel.add(new JLabel("Origin:"));
        panel.add(origin);

        panel.add(new JLabel("Destination:"));
        panel.add(destination);

        panel.add(new JLabel("Departure Date & Time:"));
        panel.add(departure);

        panel.add(new JLabel("Arrival Date & Time:"));
        panel.add(arrival);

        panel.add(new JLabel("Price (BDT):"));
        panel.add(price);

        panel.add(new JLabel("Total Seats:"));
        panel.add(totalSeats);

        panel.add(new JLabel("Status:"));
        panel.add(status);

        panel.add(new JLabel("Booking Closing:"));
        panel.add(closingPanel);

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
                    getSpinnerDateTime(departure));

            flight.setArrivalTime(
                    getSpinnerDateTime(arrival));

            flight.setPrice(
                    Double.parseDouble(price.getText().trim()));

            flight.setStatus((String) status.getSelectedItem());

            int seatCount = (Integer) totalSeats.getValue();

            if (flight.getArrivalTime().isBefore(flight.getDepartureTime())) {
                JOptionPane.showMessageDialog(this,
                        "Arrival time cannot be before departure time.");
                return;
            }

            if (customClosing.isSelected()) {

                LocalDateTime customTime =
                        getSpinnerDateTime(closingTime);

                if (!customTime.isBefore(flight.getDepartureTime())) {
                    JOptionPane.showMessageDialog(this,
                            "Booking closing time must be before departure time.");
                    return;
                }

                flight.setBookingCloseTime(customTime);

            } else {

                flight.setBookingCloseTime(null);
            }

            if (flightService.addFlight(flight, seatCount)) {

                JOptionPane.showMessageDialog(this,
                        "Flight added successfully!\n"
                                + seatCount + " seats created.\n"
                                + (customClosing.isSelected()
                                ? "Custom booking closing time saved."
                                : "Automatic closing: 1 hour before departure."));

                loadFlights();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Could not add flight. Check the information.");
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Invalid information. Please check the date, price and seat count.");
        }
    }

    // ================= UPDATE FLIGHT =================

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

        JSpinner departure =
                createDateTimeSpinner(flight.getDepartureTime());

        JSpinner arrival =
                createDateTimeSpinner(flight.getArrivalTime());

        JTextField price = new JTextField(
                String.valueOf(flight.getPrice()));

        JComboBox<String> status = new JComboBox<>(
                new String[]{"SCHEDULED", "DELAYED", "CANCELLED"});

        status.setSelectedItem(flight.getStatus());

        boolean hasCustomClosing =
                flight.getBookingCloseTime() != null;

        JCheckBox customClosing = new JCheckBox(
                "Use Custom Booking Closing Time",
                hasCustomClosing);

        LocalDateTime initialClosing = hasCustomClosing
                ? flight.getBookingCloseTime()
                : flight.getDepartureTime().minusHours(1);

        JSpinner closingTime =
                createDateTimeSpinner(initialClosing);

        closingTime.setEnabled(hasCustomClosing);

        customClosing.addActionListener(e ->
                closingTime.setEnabled(customClosing.isSelected()));

        JPanel closingPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 5, 0));

        closingPanel.add(customClosing);
        closingPanel.add(closingTime);

        JPanel panel = new JPanel(new GridLayout(8, 2, 8, 8));

        panel.add(new JLabel("Flight Number:"));
        panel.add(number);

        panel.add(new JLabel("Origin:"));
        panel.add(origin);

        panel.add(new JLabel("Destination:"));
        panel.add(destination);

        panel.add(new JLabel("Departure Date & Time:"));
        panel.add(departure);

        panel.add(new JLabel("Arrival Date & Time:"));
        panel.add(arrival);

        panel.add(new JLabel("Price (BDT):"));
        panel.add(price);

        panel.add(new JLabel("Status:"));
        panel.add(status);

        panel.add(new JLabel("Booking Closing:"));
        panel.add(closingPanel);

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
                    getSpinnerDateTime(departure));

            flight.setArrivalTime(
                    getSpinnerDateTime(arrival));

            flight.setPrice(
                    Double.parseDouble(price.getText().trim()));

            flight.setStatus((String) status.getSelectedItem());

            if (flight.getArrivalTime().isBefore(flight.getDepartureTime())) {
                JOptionPane.showMessageDialog(this,
                        "Arrival time cannot be before departure time.");
                return;
            }

            if (customClosing.isSelected()) {

                LocalDateTime customTime =
                        getSpinnerDateTime(closingTime);

                if (!customTime.isBefore(flight.getDepartureTime())) {
                    JOptionPane.showMessageDialog(this,
                            "Booking closing time must be before departure time.");
                    return;
                }

                flight.setBookingCloseTime(customTime);

            } else {

                flight.setBookingCloseTime(null);
            }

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

    // ================= DELETE FLIGHT =================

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

    // ================= SELECTED FLIGHT BOOKINGS =================

    private void showSelectedFlightBookings() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a flight from the table first.",
                    "No Flight Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        int flightId = (int) model.getValueAt(modelRow, 0);
        String flightNumber = String.valueOf(
                model.getValueAt(modelRow, 1));

        BookingDAO bookingDAO = new BookingDAO();

        List<Object[]> records =
                bookingDAO.getBookingsWithPaymentsByFlight(flightId);

        String[] columns = {
                "Booking ID", "Customer Name", "Email",
                "Flight", "Seat", "Booking Date",
                "Booking Status", "Payment Method",
                "Transaction ID", "Amount", "Payment Status"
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
                    "No booking records found for Flight "
                            + flightNumber + ".",
                    "Flight Bookings & Payments",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        JTable bookingTable = new JTable(bookingModel);
        bookingTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        bookingTable.setRowHeight(30);
        bookingTable.setFont(new Font("Arial", Font.PLAIN, 12));

        int[] columnWidths = {
                85, 150, 190, 90, 65, 155,
                120, 110, 150, 100, 110
        };

        for (int i = 0; i < columnWidths.length; i++) {
            bookingTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(columnWidths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(bookingTable);
        scrollPane.setPreferredSize(new Dimension(1200, 400));

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Bookings & Payments - Flight " + flightNumber,
                JOptionPane.PLAIN_MESSAGE
        );
    }

    // ================= FINAL PASSENGER LIST =================

    private void showFinalPassengerList() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a flight from the table first.",
                    "No Flight Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        int flightId = (int) model.getValueAt(modelRow, 0);

        String flightNumber = String.valueOf(
                model.getValueAt(modelRow, 1));

        BookingDAO bookingDAO = new BookingDAO();

        List<Object[]> records =
                bookingDAO.getFinalPassengerListByFlight(flightId);

        String[] columns = {
                "Booking ID",
                "Passenger Name",
                "Email",
                "Flight Number",
                "Seat Number",
                "Booking Date",
                "Payment Status"
        };

        DefaultTableModel finalModel =
                new DefaultTableModel(columns, 0) {

                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        for (Object[] record : records) {
            finalModel.addRow(record);
        }

        JTable finalTable = new JTable(finalModel);

        finalTable.setRowHeight(30);
        finalTable.setFont(new Font("Arial", Font.PLAIN, 12));
        finalTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] widths = {90, 160, 190, 110, 100, 170, 120};

        for (int i = 0; i < widths.length; i++) {
            finalTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        JLabel title = new JLabel(
                "FINAL LIST - FLIGHT " + flightNumber,
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(25, 75, 135));

        JLabel count = new JLabel(
                "Total Confirmed & Paid Passengers: "
                        + records.size(),
                SwingConstants.CENTER);

        count.setFont(new Font("Arial", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(finalTable);
        scrollPane.setPreferredSize(new Dimension(1000, 350));

        JButton printButton = createButton(
                "Print Final List", new Color(35, 105, 185));

        JButton pdfButton = createButton(
                "Save as PDF", new Color(35, 145, 105));

        JButton closeButton = createButton(
                "Close", new Color(100, 110, 125));

        JPanel header = new JPanel(new GridLayout(2, 1, 5, 5));
        header.setBackground(Color.WHITE);
        header.add(title);
        header.add(count);

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 8));

        bottom.add(printButton);
        bottom.add(pdfButton);
        bottom.add(closeButton);

        JPanel content = new JPanel(new BorderLayout(10, 12));
        content.setBorder(new EmptyBorder(15, 15, 15, 15));
        content.add(header, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(
                this,
                "Final Passenger List - " + flightNumber,
                true);

        dialog.setSize(1100, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.add(content, BorderLayout.CENTER);

        printButton.addActionListener(e ->
                printFinalList(finalTable, flightNumber));

        pdfButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                    dialog,
                    "In the Print Dialog, select Microsoft Print to PDF "
                            + "and click Print to save the PDF.",
                    "Save Final List as PDF",
                    JOptionPane.INFORMATION_MESSAGE
            );

            printFinalList(finalTable, flightNumber);
        });

        closeButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    // ================= PRINT FINAL LIST =================

    private void printFinalList(JTable finalTable, String flightNumber) {

        try {

            java.text.MessageFormat header =
                    new java.text.MessageFormat(
                            "FINAL PASSENGER LIST - FLIGHT " + flightNumber);

            java.text.MessageFormat footer =
                    new java.text.MessageFormat("Page {0}");

            boolean complete = finalTable.print(
                    JTable.PrintMode.FIT_WIDTH,
                    header,
                    footer
            );

            if (complete) {
                JOptionPane.showMessageDialog(
                        this,
                        "Final Passenger List printed successfully.");
            }

        } catch (java.awt.print.PrinterException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Printing failed: " + e.getMessage(),
                    "Print Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
