package com.myfinance.servlet;

import com.myfinance.dao.UserDAO;
import com.myfinance.model.User;
import com.myfinance.service.PasswordService;
import com.myfinance.service.ValidationService;
import com.myfinance.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Handles new user registration with BCrypt password hashing.
 */
@WebServlet("/register")
@MultipartConfig
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (!ValidationService.isNotEmpty(fullName, email, password)) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Please fill in all required fields.");
            return;
        }

        if (!ValidationService.isValidEmail(email)) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Please enter a valid email address.");
            return;
        }

        if (!ValidationService.isValidPassword(password)) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Password must be at least 8 characters long.");
            return;
        }

        String normalizedEmail = email.trim().toLowerCase();
        if (userDAO.findByEmail(normalizedEmail) != null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_CONFLICT,
                    "This email is already registered.");
            return;
        }

        User newUser = new User();
        newUser.setFullName(ValidationService.sanitize(fullName));
        newUser.setEmail(normalizedEmail);
        newUser.setPasswordHash(PasswordService.hashPassword(password));
        newUser.setRole("USER");
        newUser.setIncome(0.0);
        newUser.setActive(true);

        if (userDAO.createUser(newUser)) {
            JsonUtil.sendSuccess(response, "Registration successful! Redirecting to login...");
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Registration failed. Please try again.");
        }
    }
}
