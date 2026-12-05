
package com.airline.ui;

import com.airline.model.User;
import com.airline.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final JTextField emailField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("Airline Reservation System - Login");
        setSize(430, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("AIRLINE RESERVATION", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 21));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;

        gbc.gridy++;
        panel.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1;
        panel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Create Account");

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(loginButton, gbc);

        gbc.gridx = 1;
        panel.add(registerButton, gbc);

        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        add(panel);
    }

    private void login() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        User user = authService.login(email, password);

        if (user == null) {
            JOptionPane.showMessageDialog(this,
                    "Invalid email or password!");
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Welcome, " + user.getFullName() + "!");

        dispose();

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            new AdminDashboard(user).setVisible(true);
        } else {
            new CustomerDashboard(user).setVisible(true);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new LoginFrame().setVisible(true));
    }
}
