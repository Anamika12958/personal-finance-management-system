package com.myfinance.servlet;

import com.myfinance.dao.AdminDAO;
import com.myfinance.model.User;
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
 * Admin endpoint for viewing and updating user feedback statuses.
 */
@WebServlet("/admin/feedback")
@MultipartConfig
public class AdminFeedbackServlet extends HttpServlet {

    private static final Set<String> VALID_STATUSES = Set.of("PENDING", "REVIEWED", "RESOLVED");
    private final AdminDAO adminDAO = new AdminDAO();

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
        payload.put("feedback", ServletUtil.feedbackToList(adminDAO.getAllFeedback()));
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

        Integer feedbackId = ServletUtil.parseInt(request.getParameter("feedbackId"));
        String status = request.getParameter("status");

        if (feedbackId == null || !ValidationService.isNotEmpty(status)
                || !VALID_STATUSES.contains(status.trim().toUpperCase())) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Valid feedback ID and status (PENDING, REVIEWED, RESOLVED) are required.");
            return;
        }

        if (adminDAO.updateFeedbackStatus(feedbackId, status.trim().toUpperCase())) {
            JsonUtil.sendSuccess(response, "Feedback status updated.");
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, "Feedback not found.");
        }
    }
}
