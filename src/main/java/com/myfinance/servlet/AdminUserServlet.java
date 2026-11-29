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
import java.util.Set;

/**
 * Admin user management endpoint (list, create, update role/status, delete).
 */
@WebServlet("/admin/users")
@MultipartConfig
public class AdminUserServlet extends HttpServlet {

    private static final Set<String> VALID_ROLES = Set.of("ADMIN", "ADVISOR", "USER");
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User admin = ServletUtil.getSessionUser(request);
        if (admin == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("users", ServletUtil.usersToList(userDAO.findAllUsers()));
        JsonUtil.sendJson(response, HttpServletResponse.SC_OK, JsonUtil.toJsonObject(payload));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        User admin = ServletUtil.getSessionUser(request);
        if (admin == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        String action = request.getParameter("action");

        if ("create".equalsIgnoreCase(action)) {
            String fullName = request.getParameter("fullName");
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String role = request.getParameter("role");

            if (!ValidationService.isNotEmpty(fullName, email, password, role)
                    || !ValidationService.isValidEmail(email)
                    || !ValidationService.isValidPassword(password)) {
                JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                        "Valid name, email, password (8+ chars), and role are required.");
                return;
            }
            String normalizedRole = role.trim().toUpperCase();
            if (!VALID_ROLES.contains(normalizedRole)) {
                JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid role.");
                return;
            }
            if (userDAO.findByEmail(email.trim().toLowerCase()) != null) {
                JsonUtil.sendError(response, HttpServletResponse.SC_CONFLICT, "Email is already registered.");
                return;
            }

            User newUser = new User();
            newUser.setFullName(ValidationService.sanitize(fullName));
            newUser.setEmail(email.trim().toLowerCase());
            newUser.setPasswordHash(PasswordService.hashPassword(password));
            newUser.setRole(normalizedRole);
            newUser.setActive(true);

            if (userDAO.createUser(newUser)) {
                JsonUtil.sendSuccess(response, "User created successfully.");
            } else {
                JsonUtil.sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to create user.");
            }
            return;
        }

        if ("delete".equalsIgnoreCase(action)) {
            Integer userId = ServletUtil.parseInt(request.getParameter("userId"));
            if (userId == null) {
                JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "User ID is required.");
                return;
            }
            if (userId == admin.getId()) {
                JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "You cannot delete your own account.");
                return;
            }
            if (userDAO.deleteUser(userId)) {
                JsonUtil.sendSuccess(response, "User deleted successfully.");
            } else {
                JsonUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, "User not found.");
            }
            return;
        }

        Integer userId = ServletUtil.parseInt(request.getParameter("userId"));
        String role = request.getParameter("role");
        boolean active = Boolean.parseBoolean(request.getParameter("active"));

        if (userId == null || !ValidationService.isNotEmpty(role) || !VALID_ROLES.contains(role.trim().toUpperCase())) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Valid user ID and role are required.");
            return;
        }
        if (userId == admin.getId() && !active) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "You cannot deactivate your own account.");
            return;
        }

        if (userDAO.updateUserRoleAndStatus(userId, role.trim().toUpperCase(), active)) {
            JsonUtil.sendSuccess(response, "User updated successfully.");
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, "User not found.");
        }
    }
}
