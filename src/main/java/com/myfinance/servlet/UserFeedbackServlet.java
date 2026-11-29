package com.myfinance.servlet;

import com.myfinance.dao.AdminDAO;
import com.myfinance.model.Feedback;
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

/**
 * Allows users to submit and view their platform feedback.
 */
@WebServlet("/user/feedback")
@MultipartConfig
public class UserFeedbackServlet extends HttpServlet {

    private final AdminDAO adminDAO = new AdminDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = ServletUtil.getSessionUser(request);
        if (user == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("feedback", ServletUtil.feedbackToList(adminDAO.getFeedbackByUser(user.getId())));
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

        String subject = request.getParameter("subject");
        String content = request.getParameter("content");

        if (!ValidationService.isNotEmpty(subject, content)) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Subject and feedback content are required.");
            return;
        }

        Feedback feedback = new Feedback();
        feedback.setUserId(user.getId());
        feedback.setSubject(ValidationService.sanitize(subject));
        feedback.setContent(ValidationService.sanitize(content));
        feedback.setStatus("PENDING");

        if (adminDAO.submitFeedback(feedback)) {
            JsonUtil.sendSuccess(response, "Thank you! Your feedback has been submitted.");
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to submit feedback.");
        }
    }
}
