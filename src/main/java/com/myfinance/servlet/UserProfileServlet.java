package com.myfinance.servlet;

import com.myfinance.dao.UserDAO;
import com.myfinance.model.User;
import com.myfinance.service.PasswordService;
import com.myfinance.service.ValidationService;
import com.myfinance.util.JsonUtil;
import com.myfinance.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manages the authenticated user's profile and password updates.
 */
@WebServlet("/user/profile")
@MultipartConfig
public class UserProfileServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = ServletUtil.getSessionUser(request);
        if (user == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        User freshUser = userDAO.findById(user.getId());
        if (freshUser != null) {
            request.getSession(false).setAttribute("user", freshUser);
            user = freshUser;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("user", ServletUtil.userToMap(user));
        JsonUtil.sendJson(response, HttpServletResponse.SC_OK, JsonUtil.toJsonObject(payload));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        User user = ServletUtil.getSessionUser(request);
        if (user == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        String action = request.getParameter("action");
        if ("password".equalsIgnoreCase(action)) {
            String currentPassword = request.getParameter("currentPassword");
            String newPassword = request.getParameter("newPassword");

            if (!PasswordService.checkPassword(currentPassword, user.getPasswordHash())) {
                JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Current password is incorrect.");
                return;
            }
            if (!ValidationService.isValidPassword(newPassword)) {
                JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                        "New password must be at least 8 characters long.");
                return;
            }
            String newHash = PasswordService.hashPassword(newPassword);
            if (userDAO.updatePassword(user.getId(), newHash)) {
                user.setPasswordHash(newHash);
                JsonUtil.sendSuccess(response, "Password updated successfully.");
            } else {
                JsonUtil.sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to update password.");
            }
            return;
        }

        String fullName = request.getParameter("fullName");
        String phone = request.getParameter("phone");
        Double income = ServletUtil.parseDouble(request.getParameter("income"));

        if (!ValidationService.isNotEmpty(fullName) || income == null || income < 0) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Full name and non-negative income are required.");
            return;
        }

        user.setFullName(ValidationService.sanitize(fullName));
        user.setPhone(phone != null ? ValidationService.sanitize(phone) : "");
        user.setIncome(income);

        if (userDAO.updateProfile(user)) {
            request.getSession(false).setAttribute("user", user);
            JsonUtil.sendSuccess(response, "Profile updated successfully.");
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to update profile.");
        }
    }
}
