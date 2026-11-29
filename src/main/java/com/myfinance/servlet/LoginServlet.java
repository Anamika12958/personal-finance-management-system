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
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles user authentication and session creation.
 */
@WebServlet("/login")
@MultipartConfig
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (!ValidationService.isValidEmail(email) || password == null || password.isEmpty()) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Please enter a valid email and password.");
            return;
        }

        User user = userDAO.findByEmail(email.trim().toLowerCase());
        if (user == null || !PasswordService.checkPassword(password, user.getPasswordHash())) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid email or password.");
            return;
        }

        if (!user.isActive()) {
            JsonUtil.sendError(response, HttpServletResponse.SC_FORBIDDEN,
                    "Your account is currently deactivated. Please contact an administrator.");
            return;
        }

        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute("user", user);
        session.setMaxInactiveInterval(30 * 60);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("id", user.getId());
        payload.put("fullName", user.getFullName());
        payload.put("email", user.getEmail());
        payload.put("role", user.getRole().toUpperCase());

        JsonUtil.sendJson(response, HttpServletResponse.SC_OK, JsonUtil.toJsonObject(payload));
    }
}
