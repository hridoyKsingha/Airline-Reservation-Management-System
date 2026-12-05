
package com.airline.ui;

import com.airline.service.PaymentService;

import javax.swing.*;
import java.awt.*;

public class PaymentFrame extends JFrame {

    private final int bookingId;
    private final double amount;

    private final PaymentService paymentService =
            new PaymentService();

    private final JComboBox<String> methodBox =
            new JComboBox<>(new String[]{
                    "BKASH", "NAGAD", "VISA", "MASTERCARD"
            });

    private final JTextField transactionField =
            new JTextField(20);

    public PaymentFrame(int bookingId, double amount) {

        this.bookingId = bookingId;
        this.amount = amount;

        setTitle("Payment");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("Complete Your Payment");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 15));

        form.add(new JLabel("Booking ID:"));
        form.add(new JLabel(String.valueOf(bookingId)));

        form.add(new JLabel("Amount:"));
        form.add(new JLabel(String.valueOf(amount)));

        form.add(new JLabel("Payment Method:"));
        form.add(methodBox);

        form.add(new JLabel("Transaction ID:"));
        form.add(transactionField);

        JButton payButton = new JButton("Pay Now");

        payButton.addActionListener(e -> processPayment());

        setLayout(new BorderLayout(15, 15));

        JPanel top = new JPanel();
        top.add(title);

        add(top, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.add(payButton);

        add(bottom, BorderLayout.SOUTH);
    }

    private void processPayment() {

        String method = (String) methodBox.getSelectedItem();

        String transactionId =
                transactionField.getText().trim();

        if (transactionId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter Transaction ID.");
            return;
        }

        boolean success = paymentService.processPayment(
                bookingId,
                method,
                transactionId
        );

        if (success) {

            JOptionPane.showMessageDialog(this,
                    "Payment Successful!\n"
                            + "Booking ID: " + bookingId
                            + "\nAmount: " + amount);

            dispose();

            new TicketFrame(bookingId).setVisible(true);

        } else {

            JOptionPane.showMessageDialog(this,
                    "Payment Failed!\n"
                            + "Please check your Booking.",
                    "Payment Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
