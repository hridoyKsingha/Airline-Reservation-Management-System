
package com.airline.service;

import com.airline.dao.UserDAO;
import com.airline.model.User;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public boolean register(String name, String email,
                            String password, String phone) {

        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || password == null || password.length() < 8) {
            return false;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            return false;
        }

        if (password.length() > 72) {
            return false;
        }

        User user = new User();

        user.setFullName(name.trim());
        user.setEmail(email.trim());
        user.setPassword(password);
        user.setPhone(phone == null ? "" : phone.trim());
        user.setRole("CUSTOMER");

        return userDAO.register(user);
    }

    public User login(String email, String password) {

        if (email == null || email.isBlank()
                || password == null || password.isBlank()
                || password.length() > 72) {
            return null;
        }

        return userDAO.login(email.trim(), password);
    }
}
