
package com.airline.ui;

import com.airline.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    private final JTextField nameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    private final AuthService authService = new AuthService();

    public RegisterFrame() {
        setTitle("Create Customer Account");
        setSize(430, 370);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("CUSTOMER REGISTRATION",
                SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 19));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;

        addField(panel, gbc, 1, "Full Name:", nameField);
        addField(panel, gbc, 2, "Email:", emailField);
        addField(panel, gbc, 3, "Phone:", phoneField);
        addField(panel, gbc, 4, "Password:", passwordField);

        JButton registerButton = new JButton("Register");
        JButton backButton = new JButton("Back to Login");

        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(registerButton, gbc);

        gbc.gridx = 1;
        panel.add(backButton, gbc);

        registerButton.addActionListener(e -> register());
        backButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        add(panel);
    }

    private void addField(JPanel panel, GridBagConstraints gbc,
                          int row, String label, JComponent field) {

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void register() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty() || email.isEmpty()
                || phone.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields!");
            return;
        }

        boolean success = authService.register(
                name, email, password, phone);

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Registration successful! Please login.");

            new LoginFrame().setVisible(true);
            dispose();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Registration failed. Email may already exist "
                            + "or the information is invalid.");
        }
    }
}
