
package com.airline.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.ByteArrayOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.border.EmptyBorder;

import com.airline.util.DBConnection;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;

public class TicketFrame extends JFrame {

    private final int bookingId;

    private final Color NAVY = new Color(25, 45, 85);
    private final Color BLUE = new Color(45, 105, 210);
    private final Color BACKGROUND = new Color(240, 244, 250);

    private final JTextPane ticketPane = new JTextPane();

    private String tokenNumber = "";

    public TicketFrame(int bookingId) {

        this.bookingId = bookingId;

        setTitle("Airline Reservation System - E-Ticket");
        setSize(850, 750);
        setMinimumSize(new Dimension(650, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        getContentPane().setBackground(BACKGROUND);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(15, 22, 15, 22));

        JLabel title = new JLabel("AIRLINE RESERVATION SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("ELECTRONIC BOARDING TICKET");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(new Color(200, 215, 245));

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.add(title);
        headerText.add(Box.createVerticalStrut(5));
        headerText.add(subtitle);

        header.add(headerText, BorderLayout.WEST);

        JLabel badge = new JLabel("E-TICKET");
        badge.setFont(new Font("Arial", Font.BOLD, 14));
        badge.setForeground(Color.WHITE);
        header.add(badge, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Ticket content
        ticketPane.setContentType("text/html");
        ticketPane.setEditable(false);
        ticketPane.setBackground(Color.WHITE);
        ticketPane.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(ticketPane);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        bottom.setBackground(NAVY);

        JButton printButton = new JButton("Print / Save as PDF");
        JButton closeButton = new JButton("Close");

        styleButton(printButton, BLUE);
        styleButton(closeButton, new Color(100, 110, 125));

        bottom.add(printButton);
        bottom.add(closeButton);

        add(bottom, BorderLayout.SOUTH);

        printButton.addActionListener(e -> printTicket());
        closeButton.addActionListener(e -> dispose());

        loadTicket();

        // Bring ticket in front of other application windows
        setAlwaysOnTop(true);
        setVisible(true);
        toFront();
        requestFocus();
        setAlwaysOnTop(false);
    }

    // ================= LOAD TICKET =================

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

                if (!rs.next()) {
                    ticketPane.setText(
                            "<html><body>Ticket information not found.</body></html>");
                    return;
                }

                String passenger = rs.getString("full_name");
                String email = rs.getString("email");
                String flight = rs.getString("flight_number");
                String origin = rs.getString("origin");
                String destination = rs.getString("destination");
                String seat = rs.getString("seat_number");

                LocalDateTime departure = rs.getTimestamp(
                        "departure_time").toLocalDateTime();

                LocalDateTime arrival = rs.getTimestamp(
                        "arrival_time").toLocalDateTime();

                LocalDateTime bookingDate = rs.getTimestamp(
                        "booking_date").toLocalDateTime();

                String bookingStatus = rs.getString("status");
                String paymentStatus = rs.getString("payment_status");

                String paymentMethod = rs.getString("payment_method");
                String transactionId = rs.getString("transaction_id");

                if (paymentMethod == null) paymentMethod = "N/A";
                if (transactionId == null) transactionId = "N/A";

                String status;

                if ("CANCELLED".equalsIgnoreCase(bookingStatus)) {
                    status = "CANCELLED";
                } else if ("SUCCESS".equalsIgnoreCase(paymentStatus)) {
                    status = "PAID";
                } else {
                    status = "UNPAID";
                }

                NumberFormat currency =
                        NumberFormat.getNumberInstance(Locale.US);

                currency.setMinimumFractionDigits(2);
                currency.setMaximumFractionDigits(2);

                String amount = currency.format(rs.getDouble("price"));

                // Token: last two digits of year + day + seat
                String year = String.format(
                        "%02d", departure.getYear() % 100);

                String day = String.format(
                        "%02d", departure.getDayOfMonth());

                String cleanSeat = seat.replaceAll("[^A-Za-z0-9]", "");

                tokenNumber = year + day + cleanSeat;

                // QR information
                String qrData =
                        "Passenger: " + passenger +
                        "\nFlight: " + flight +
                        "\nFlight Date: " + departure.toLocalDate() +
                        "\nSeat: " + seat +
                        "\nStatus: " + status;

                String qrImage = generateCode(
                        qrData, BarcodeFormat.QR_CODE, 170, 170);

                String barcodeImage = generateCode(
                        tokenNumber, BarcodeFormat.CODE_128, 380, 65);

                String departureText = departure.format(
                        DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

                String arrivalText = arrival.format(
                        DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

                String bookingText = bookingDate.format(
                        DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));

                String statusColor = status.equals("PAID")
                        ? "#16865D"
                        : status.equals("CANCELLED")
                        ? "#D93025" : "#D18B00";

                String html = """
                        <html>
                        <head>
                        <style>
                        body {
                            font-family: Arial;
                            color: #374151;
                            background-color: white;
                            font-size: 11px;
                        }
                        h2 {
                            color: #19345f;
                            margin-bottom: 4px;
                        }
                        h3 {
                            color: #19345f;
                            margin-top: 10px;
                            margin-bottom: 5px;
                        }
                        table {
                            width: 100%%;
                            border-collapse: collapse;
                        }
                        td {
                            padding: 5px;
                            border-bottom: 1px solid #e4e9f1;
                        }
                        .token {
                            font-size: 27px;
                            font-weight: bold;
                            color: #19345f;
                            letter-spacing: 3px;
                        }
                        .label {
                            color: #718096;
                            font-size: 10px;
                        }
                        </style>
                        </head>
                        <body>

                        <table>
                        <tr>
                        <td width="65%%">
                            <h2>AIRLINE RESERVATION SYSTEM</h2>
                            <b style="color:#3975cf;">
                                ELECTRONIC BOARDING TICKET
                            </b>
                            <p class="label">
                                Booking Reference: #%d
                            </p>
                        </td>
                        <td align="right" width="35%%">
                            <div class="token">%s</div>
                            <div class="label">TOKEN NUMBER</div>
                            <img src="data:image/png;base64,%s"
                                 width="190" height="35">
                        </td>
                        </tr>
                        </table>

                        <hr color="#dce3ed">

                        <table>
                        <tr>
                        <td width="67%%">
                            <h3>PASSENGER INFORMATION</h3>
                            <table>
                            <tr><td><b>Passenger</b></td><td>%s</td></tr>
                            <tr><td><b>Email</b></td><td>%s</td></tr>
                            <tr><td><b>Seat Number</b></td>
                                <td><b style="color:#2875d0;">%s</b></td>
                            </tr>
                            </table>

                            <h3>FLIGHT INFORMATION</h3>
                            <table>
                            <tr><td><b>Flight Number</b></td><td>%s</td></tr>
                            <tr><td><b>From</b></td><td>%s</td></tr>
                            <tr><td><b>To</b></td><td>%s</td></tr>
                            <tr><td><b>Departure</b></td><td>%s</td></tr>
                            <tr><td><b>Arrival</b></td><td>%s</td></tr>
                            </table>
                        </td>

                        <td align="center" valign="middle" width="33%%">
                            <img src="data:image/png;base64,%s"
                                 width="145" height="145">
                            <p><b>SCAN TO VERIFY</b></p>
                            <p class="label">E-TICKET QR CODE</p>
                        </td>
                        </tr>
                        </table>

                        <h3>BOOKING AND PAYMENT INFORMATION</h3>

                        <table>
                        <tr>
                            <td><b>Booking ID</b></td><td>%d</td>
                            <td><b>Booking Date</b></td><td>%s</td>
                        </tr>
                        <tr>
                            <td><b>Amount</b></td>
                            <td><b style="color:#16865d;">BDT %s</b></td>
                            <td><b>Payment</b></td><td>%s</td>
                        </tr>
                        <tr>
                            <td><b>Method</b></td><td>%s</td>
                            <td><b>Transaction</b></td><td>%s</td>
                        </tr>
                        </table>

                        <div style="
                            background-color:#f0f5ff;
                            padding:9px;
                            margin-top:10px;
                            text-align:center;
                            border:1px solid #dce6f5;
                        ">
                            <b style="color:%s;font-size:14px;">
                                BOOKING STATUS: %s
                            </b>
                            <p style="margin:4px;">
                                Please keep this ticket for your journey.
                            </p>
                        </div>

                        <p style="text-align:center;color:#8993a5;">
                            Thank you for choosing Airline Reservation System.
                            <br>
                            © %d Airline Reservation Management System.
                            All Rights Reserved.
                        </p>

                        </body>
                        </html>
                        """.formatted(
                        bookingId,
                        escapeHtml(tokenNumber),
                        barcodeImage,
                        escapeHtml(passenger),
                        escapeHtml(email),
                        escapeHtml(seat),
                        escapeHtml(flight),
                        escapeHtml(origin),
                        escapeHtml(destination),
                        escapeHtml(departureText),
                        escapeHtml(arrivalText),
                        qrImage,
                        bookingId,
                        escapeHtml(bookingText),
                        amount,
                        status,
                        escapeHtml(paymentMethod),
                        escapeHtml(transactionId),
                        statusColor,
                        status,
                        java.time.Year.now().getValue()
                );

                ticketPane.setText(html);
                ticketPane.setCaretPosition(0);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load ticket: " + e.getMessage(),
                    "Ticket Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= QR / BARCODE GENERATION =================

    private String generateCode(
            String data,
            BarcodeFormat format,
            int width,
            int height) throws Exception {

        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.MARGIN, 1);

        BitMatrix matrix = new MultiFormatWriter().encode(
                data, format, width, height, hints);

        BufferedImage image =
                MatrixToImageWriter.toBufferedImage(matrix);

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        javax.imageio.ImageIO.write(image, "png", output);

        return Base64.getEncoder().encodeToString(
                output.toByteArray());
    }

    // ================= HTML SECURITY =================

    private String escapeHtml(String value) {

        if (value == null) return "N/A";

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    // ================= BUTTON DESIGN =================

    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(11, 20, 11, 20));
    }

    // ================= ONE PAGE PRINT =================

    private void printTicket() {

        try {

            PrinterJob job = PrinterJob.getPrinterJob();

            job.setJobName("Airline E-Ticket - " + tokenNumber);

            job.setPrintable((graphics, pageFormat, pageIndex) -> {

                if (pageIndex > 0) {
                    return Printable.NO_SUCH_PAGE;
                }

                Graphics2D g2 = (Graphics2D) graphics.create();

                double imageableWidth = pageFormat.getImageableWidth();
                double imageableHeight = pageFormat.getImageableHeight();

                double componentWidth = ticketPane.getPreferredSize().width;
                double componentHeight = ticketPane.getPreferredSize().height;

                if (componentWidth <= 0 || componentHeight <= 0) {
                    componentWidth = ticketPane.getWidth();
                    componentHeight = ticketPane.getHeight();
                }

                double scale = Math.min(
                        imageableWidth / componentWidth,
                        imageableHeight / componentHeight
                );

                g2.translate(
                        pageFormat.getImageableX(),
                        pageFormat.getImageableY()
                );

                g2.scale(scale, scale);

                ticketPane.setSize(
                        (int) componentWidth,
                        (int) componentHeight
                );

                ticketPane.printAll(g2);

                g2.dispose();

                return Printable.PAGE_EXISTS;
            });

            if (job.printDialog()) {
                job.print();

                JOptionPane.showMessageDialog(
                        this,
                        "Ticket printing completed."
                );
            }

        } catch (PrinterException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Printing failed: " + e.getMessage(),
                    "Print Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
