
package com.airline.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

import com.airline.model.User;
import com.airline.util.DBConnection;

public class UserDAO {

    public boolean register(User user) {

        String sql = "INSERT INTO users (full_name, email, password, phone, role) VALUES (?, ?, ?, ?, ?)";

        String hashedPassword = BCrypt.hashpw(
                user.getPassword(),
                BCrypt.gensalt(12)
        );

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, hashedPassword);
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getRole());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Registration Error: " + e.getMessage());
            return false;
        }
    }

    public User login(String email, String password) {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedPassword = rs.getString("password");

                    boolean passwordMatched = false;

                    // Check BCrypt hashed password
                    if (storedPassword != null
                            && storedPassword.startsWith("$2")) {

                        try {
                            passwordMatched = BCrypt.checkpw(
                                    password,
                                    storedPassword
                            );
                        } catch (IllegalArgumentException e) {
                            passwordMatched = false;
                        }

                    } else {

                        // Support old plain-text password once
                        if (password.equals(storedPassword)) {

                            passwordMatched = true;

                            String newHash = BCrypt.hashpw(
                                    password,
                                    BCrypt.gensalt(12)
                            );

                            try (PreparedStatement update = con.prepareStatement(
                                    "UPDATE users SET password = ? WHERE user_id = ?")) {

                                update.setString(1, newHash);
                                update.setInt(2, rs.getInt("user_id"));
                                update.executeUpdate();
                            }
                        }
                    }

                    if (passwordMatched) {

                        User user = new User();

                        user.setUserId(rs.getInt("user_id"));
                        user.setFullName(rs.getString("full_name"));
                        user.setEmail(rs.getString("email"));
                        user.setPassword(null);
                        user.setPhone(rs.getString("phone"));
                        user.setRole(rs.getString("role"));

                        return user;
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Login Error: " + e.getMessage());
        }

        return null;
    }

    public User getUserById(int userId) {

        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    User user = new User();

                    user.setUserId(rs.getInt("user_id"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setPhone(rs.getString("phone"));
                    user.setRole(rs.getString("role"));

                    return user;
                }
            }

        } catch (SQLException e) {
            System.out.println("User Search Error: " + e.getMessage());
        }

        return null;
    }
}
