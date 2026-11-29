package com.myfinance.servlet;

import com.myfinance.dao.MessageDAO;
import com.myfinance.dao.UserDAO;
import com.myfinance.model.Message;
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
 * Messaging endpoint for users to communicate with financial advisors.
 */
@WebServlet("/user/messages")
@MultipartConfig
public class UserMessageServlet extends HttpServlet {

    private final MessageDAO messageDAO = new MessageDAO();
    private final UserDAO userDAO = new UserDAO();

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
        payload.put("inbox", ServletUtil.messagesToList(messageDAO.getInboxMessages(user.getId())));
        payload.put("sent", ServletUtil.messagesToList(messageDAO.getSentMessages(user.getId())));
        payload.put("advisors", ServletUtil.usersToList(userDAO.findUsersByRole("ADVISOR")));
        payload.put("unreadCount", messageDAO.getUnreadCount(user.getId()));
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

        if ("markRead".equalsIgnoreCase(request.getParameter("action"))) {
            Integer messageId = ServletUtil.parseInt(request.getParameter("messageId"));
            if (messageId == null) {
                JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Message ID is required.");
                return;
            }
            if (messageDAO.markAsRead(messageId, user.getId())) {
                JsonUtil.sendSuccess(response, "Message marked as read.");
            } else {
                JsonUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, "Message not found.");
            }
            return;
        }

        Integer receiverId = ServletUtil.parseInt(request.getParameter("receiverId"));
        String subject = request.getParameter("subject");
        String content = request.getParameter("content");

        if (receiverId == null || !ValidationService.isNotEmpty(subject, content)) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Recipient, subject, and message content are required.");
            return;
        }

        Message msg = new Message();
        msg.setSenderId(user.getId());
        msg.setReceiverId(receiverId);
        msg.setSubject(ValidationService.sanitize(subject));
        msg.setContent(ValidationService.sanitize(content));
        msg.setRead(false);

        if (messageDAO.sendMessage(msg)) {
            JsonUtil.sendSuccess(response, "Message sent successfully.");
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to send message.");
        }
    }
}
