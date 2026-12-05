
package com.airline.ui;

import com.airline.model.User;
import com.airline.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Year;
import java.time.format.DateTimeFormatter;

public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();

    private final JTextField adminEmail = new JTextField();
    private final JPasswordField adminPassword = new JPasswordField();

    private final JTextField customerEmail = new JTextField();
    private final JPasswordField customerPassword = new JPasswordField();

    private final JLabel clockLabel = new JLabel("", SwingConstants.CENTER);

    private final Color backgroundColor = new Color(240, 245, 255);
    private final Color adminColor = new Color(35, 75, 145);
    private final Color customerColor = new Color(0, 145, 150);
    private final Color purpleColor = new Color(115, 75, 195);
    private final Color textColor = new Color(45, 55, 75);

    private final DateTimeFormatter timeFormatter =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");

    public LoginFrame() {

        setTitle("Airline Reservation Management System");
        setSize(1100, 790);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        GradientPanel mainPanel = new GradientPanel(
                new Color(245, 248, 255),
                new Color(225, 235, 255)
        );

        mainPanel.setLayout(new BorderLayout());

        mainPanel.add(createHeader(), BorderLayout.NORTH);
        mainPanel.add(createLoginSection(), BorderLayout.CENTER);
        mainPanel.add(createFooter(), BorderLayout.SOUTH);

        add(mainPanel);

        startClock();
    }

    // HEADER
    private JPanel createHeader() {

        GradientPanel header = new GradientPanel(
                new Color(25, 55, 110),
                new Color(65, 105, 190)
        );

        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(24, 20, 22, 20));

        JLabel title = new JLabel(
                "AIRLINE RESERVATION SYSTEM"
        );

        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Experience a smarter and more comfortable journey"
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(new Color(225, 235, 255));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        clockLabel.setFont(new Font("Arial", Font.BOLD, 14));
        clockLabel.setForeground(Color.WHITE);
        clockLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        clockLabel.setBorder(new EmptyBorder(13, 0, 0, 0));

        header.add(title);
        header.add(Box.createVerticalStrut(9));
        header.add(subtitle);
        header.add(clockLabel);

        return header;
    }

    // LOGIN SECTION
    private JPanel createLoginSection() {

        JPanel section = new JPanel(new GridBagLayout());
        section.setOpaque(false);
        section.setBorder(new EmptyBorder(18, 30, 18, 30));

        JPanel cards = new JPanel(new GridLayout(1, 2, 30, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(880, 455));

        cards.add(createAdminCard());
        cards.add(createCustomerCard());

        section.add(cards);

        return section;
    }

    // ADMIN CARD
    private JPanel createAdminCard() {

        JPanel card = createCard(adminColor);

        AirlineLogo logo = new AirlineLogo(adminColor);

        JLabel title = createTitle("ADMIN PORTAL", adminColor);

        JLabel subtitle = createSubtitle(
                "Administrator Access"
        );

        styleField(adminEmail);
        styleField(adminPassword);

        JButton loginButton = createButton(
                "ADMIN LOGIN  →", adminColor
        );

        loginButton.addActionListener(e -> login("ADMIN"));

        card.add(logo);
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(Box.createVerticalStrut(5));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));

        card.add(createFieldLabel("Admin Email"));
        card.add(adminEmail);

        card.add(Box.createVerticalStrut(15));

        card.add(createFieldLabel("Password"));
        card.add(createPasswordPanel(adminPassword));

        card.add(Box.createVerticalStrut(27));
        card.add(loginButton);

        JLabel note = new JLabel(
                "Authorized administrators only"
        );

        note.setFont(new Font("Arial", Font.ITALIC, 11));
        note.setForeground(Color.GRAY);
        note.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalStrut(18));
        card.add(note);

        return card;
    }

    // CUSTOMER CARD
    private JPanel createCustomerCard() {

        JPanel card = createCard(customerColor);

        AirlineLogo logo = new AirlineLogo(customerColor);

        JLabel title = createTitle(
                "CUSTOMER PORTAL", customerColor
        );

        JLabel subtitle = createSubtitle(
                "Your personal booking access"
        );

        styleField(customerEmail);
        styleField(customerPassword);

        JButton loginButton = createButton(
                "CUSTOMER LOGIN  →", customerColor
        );

        JButton registerButton = createButton(
                "CREATE NEW ACCOUNT", purpleColor
        );

        loginButton.addActionListener(e -> login("CUSTOMER"));

        registerButton.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        card.add(logo);
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(Box.createVerticalStrut(5));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));

        card.add(createFieldLabel("Customer Email"));
        card.add(customerEmail);

        card.add(Box.createVerticalStrut(15));

        card.add(createFieldLabel("Password"));
        card.add(createPasswordPanel(customerPassword));

        card.add(Box.createVerticalStrut(22));
        card.add(loginButton);

        card.add(Box.createVerticalStrut(12));
        card.add(registerButton);

        return card;
    }

    // CARD DESIGN
    private JPanel createCard(Color accentColor) {

        JPanel card = new JPanel() {

            private boolean hovered = false;

            {
                setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
                setOpaque(false);
                setBorder(new EmptyBorder(20, 30, 20, 30));

                addMouseListener(new MouseAdapter() {

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(0, 0, 0, 20));
                g2.fillRoundRect(5, 7, getWidth() - 10,
                        getHeight() - 10, 25, 25);

                g2.setColor(Color.WHITE);
                g2.fillRoundRect(2, 2, getWidth() - 8,
                        getHeight() - 10, 25, 25);

                g2.setColor(accentColor);
                g2.fillRoundRect(2, 2, getWidth() - 8,
                        7, 25, 25);

                g2.dispose();

                super.paintComponent(g);
            }
        };

        return card;
    }

    // ANIMATED AIRLINE LOGO
    private class AirlineLogo extends JPanel {

        private double angle = 0;
        private final Color logoColor;

        AirlineLogo(Color color) {

            logoColor = color;

            setOpaque(false);
            setPreferredSize(new Dimension(100, 85));
            setMaximumSize(new Dimension(100, 85));
            setAlignmentX(Component.CENTER_ALIGNMENT);

            Timer animation = new Timer(45, e -> {
                angle += 0.035;

                if (angle >= Math.PI * 2) {
                    angle = 0;
                }

                repaint();
            });

            animation.start();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int size = 65;
            int x = (getWidth() - size) / 2;
            int y = 8;

            g2.setColor(new Color(
                    logoColor.getRed(),
                    logoColor.getGreen(),
                    logoColor.getBlue(),
                    25
            ));

            g2.fillOval(x, y, size, size);

            g2.setColor(logoColor);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval(x, y, size, size);

            AffineTransform oldTransform = g2.getTransform();

            g2.rotate(angle, getWidth() / 2.0, y + size / 2.0);

            g2.setFont(new Font("Segoe UI Symbol", Font.BOLD, 34));

            FontMetrics fm = g2.getFontMetrics();

            String plane = "✈";

            int textX = (getWidth() - fm.stringWidth(plane)) / 2;
            int textY = y + (size - fm.getHeight()) / 2
                    + fm.getAscent();

            g2.drawString(plane, textX, textY);

            g2.setTransform(oldTransform);
            g2.dispose();
        }
    }

    // TITLE
    private JLabel createTitle(String text, Color color) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Arial", Font.BOLD, 21));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        return label;
    }

    // SUBTITLE
    private JLabel createSubtitle(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setForeground(new Color(110, 120, 140));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        return label;
    }

    // FIELD LABEL
    private JLabel createFieldLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(textColor);

        label.setPreferredSize(new Dimension(300, 20));
        label.setMaximumSize(new Dimension(300, 20));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        return label;
    }

    // FIELD STYLE
    private void styleField(JTextField field) {

        field.setPreferredSize(new Dimension(300, 40));
        field.setMinimumSize(new Dimension(300, 40));
        field.setMaximumSize(new Dimension(300, 40));

        field.setFont(new Font("Arial", Font.PLAIN, 14));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(205, 215, 235), 1
                ),
                new EmptyBorder(5, 10, 5, 10)
        ));

        field.setBackground(new Color(248, 250, 255));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    // PASSWORD PANEL WITH EYE ICON
    private JPanel createPasswordPanel(JPasswordField passwordField) {

        JPanel panel = new JPanel(new BorderLayout(8, 0));

        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(300, 40));
        panel.setMinimumSize(new Dimension(300, 40));
        panel.setMaximumSize(new Dimension(300, 40));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        styleField(passwordField);

        char defaultEcho = passwordField.getEchoChar();

        JButton eyeButton = new JButton("◉");

        eyeButton.setFont(new Font("Arial", Font.BOLD, 19));
        eyeButton.setForeground(new Color(65, 85, 120));
        eyeButton.setBackground(Color.WHITE);
        eyeButton.setBorderPainted(false);
        eyeButton.setFocusPainted(false);
        eyeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        eyeButton.setToolTipText("Show password");
        eyeButton.setPreferredSize(new Dimension(38, 40));
        eyeButton.setVisible(false);

        eyeButton.addActionListener(e -> {

            if (passwordField.getEchoChar() == 0) {

                passwordField.setEchoChar(defaultEcho);
                eyeButton.setToolTipText("Show password");

            } else {

                passwordField.setEchoChar((char) 0);
                eyeButton.setToolTipText("Hide password");
            }
        });

        passwordField.getDocument().addDocumentListener(
                new DocumentListener() {

            private void updateEye() {

                boolean hasText =
                        passwordField.getPassword().length > 0;

                eyeButton.setVisible(hasText);

                if (!hasText) {
                    passwordField.setEchoChar(defaultEcho);
                    eyeButton.setToolTipText("Show password");
                }

                panel.revalidate();
                panel.repaint();
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                updateEye();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateEye();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateEye();
            }
        });

        panel.add(passwordField, BorderLayout.CENTER);
        panel.add(eyeButton, BorderLayout.EAST);

        return panel;
    }

    // BUTTON DESIGN
    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 44
        ));

        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    // LOGIN VALIDATION
    private void login(String expectedRole) {

        String email;
        String password;

        if ("ADMIN".equals(expectedRole)) {

            email = adminEmail.getText().trim();
            password = new String(adminPassword.getPassword());

        } else {

            email = customerEmail.getText().trim();
            password = new String(customerPassword.getPassword());
        }

        if (email.isBlank() || password.isBlank()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter email and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        User user = authService.login(email, password);

        if (user == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid email or password!",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        if (!expectedRole.equalsIgnoreCase(user.getRole())) {

            JOptionPane.showMessageDialog(
                    this,
                    "You cannot access this portal with this account.",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Welcome, " + user.getFullName() + "!"
        );

        dispose();

        if ("ADMIN".equals(expectedRole)) {
            new AdminDashboard(user).setVisible(true);
        } else {
            new CustomerDashboard(user).setVisible(true);
        }
    }

    // BANGLADESH LIVE CLOCK
    private void startClock() {

        Timer timer = new Timer(1000, e -> {

            LocalDateTime now = LocalDateTime.now(
                    ZoneId.of("Asia/Dhaka")
            );

            String time = now.format(timeFormatter);
            String date = now.format(dateFormatter);

            clockLabel.setText(
                    date + "   |   " + time + " (BDT)"
            );
        });

        timer.start();
    }

    // FOOTER
    private JPanel createFooter() {

        JPanel footer = new JPanel();

        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(new Color(225, 234, 250));
        footer.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel developer = new JLabel(
                "Developed by Hridoy Kumar Singha"
        );

        developer.setFont(new Font("Arial", Font.BOLD, 14));
        developer.setForeground(adminColor);
        developer.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel links = new JPanel(new FlowLayout(
                FlowLayout.CENTER, 12, 5
        ));

        links.setOpaque(false);

        links.add(createSocialLink(
                "Facebook",
                new Color(24, 119, 242),
                "https://www.facebook.com/hridoyKsingha"
        ));

        links.add(createSocialLink(
                "GitHub",
                new Color(40, 45, 55),
                "https://github.com/hridoyKsingha"
        ));

        links.add(createSocialLink(
                "LinkedIn",
                new Color(10, 102, 194),
                "https://www.linkedin.com/in/hridoy-kumar-singha/"
        ));

        JLabel copyright = new JLabel(
                "© " + Year.now().getValue()
                + " Airline Reservation Management System."
                + " All Rights Reserved."
        );

        copyright.setFont(new Font("Arial", Font.PLAIN, 11));
        copyright.setForeground(new Color(105, 115, 130));
        copyright.setAlignmentX(Component.CENTER_ALIGNMENT);

        footer.add(developer);
        footer.add(links);
        footer.add(copyright);

        return footer;
    }

    // SOCIAL TEXT LINKS
    private JButton createSocialLink(
            String platform,
            Color linkColor,
            String url
    ) {

        JButton link = new JButton(platform);

        link.setFont(new Font("Arial", Font.BOLD, 12));
        link.setForeground(linkColor);

        link.setBorderPainted(false);
        link.setContentAreaFilled(false);
        link.setFocusPainted(false);

        link.setCursor(new Cursor(Cursor.HAND_CURSOR));

        link.addActionListener(e -> openLink(url));

        link.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                link.setText("<html><u>" + platform + "</u></html>");
            }

            @Override
            public void mouseExited(MouseEvent e) {
                link.setText(platform);
            }
        });

        return link;
    }

    // OPEN PROFILE LINKS
    private void openLink(String url) {

        try {

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Desktop browser is not supported."
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to open link: " + e.getMessage()
            );
        }
    }

    // GRADIENT PANEL
    private static class GradientPanel extends JPanel {

        private final Color firstColor;
        private final Color secondColor;

        GradientPanel(Color firstColor, Color secondColor) {

            this.firstColor = firstColor;
            this.secondColor = secondColor;

            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY
            );

            GradientPaint gradient = new GradientPaint(
                    0, 0, firstColor,
                    getWidth(), getHeight(), secondColor
            );

            g2.setPaint(gradient);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // MAIN
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        new com.formdev.flatlaf.FlatLightLaf()
                );

            } catch (Exception e) {

                System.out.println(
                        "FlatLaf could not be loaded."
                );
            }

            new LoginFrame().setVisible(true);
        });
    }
}
