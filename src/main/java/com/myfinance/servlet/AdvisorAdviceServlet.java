package com.myfinance.servlet;

import com.myfinance.dao.AdviceDAO;
import com.myfinance.model.Advice;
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
 * Allows financial advisors to create, list, and delete advice for clients.
 */
@WebServlet("/advisor/advice")
@MultipartConfig
public class AdvisorAdviceServlet extends HttpServlet {

    private final AdviceDAO adviceDAO = new AdviceDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User advisor = ServletUtil.getSessionUser(request);
        if (advisor == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("advice", ServletUtil.adviceToList(adviceDAO.getAdviceByAdvisor(advisor.getId())));
        JsonUtil.sendJson(response, HttpServletResponse.SC_OK, JsonUtil.toJsonObject(payload));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        User advisor = ServletUtil.getSessionUser(request);
        if (advisor == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        if ("delete".equalsIgnoreCase(request.getParameter("action"))) {
            Integer adviceId = ServletUtil.parseInt(request.getParameter("adviceId"));
            if (adviceId == null) {
                JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Advice ID is required.");
                return;
            }
            if (adviceDAO.deleteAdvice(adviceId, advisor.getId())) {
                JsonUtil.sendSuccess(response, "Advice deleted.");
            } else {
                JsonUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, "Advice not found.");
            }
            return;
        }

        Integer userId = ServletUtil.parseInt(request.getParameter("userId"));
        String title = request.getParameter("title");
        String content = request.getParameter("content");

        if (userId == null || !ValidationService.isNotEmpty(title, content)) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Client, title, and advice content are required.");
            return;
        }

        Advice advice = new Advice();
        advice.setUserId(userId);
        advice.setAdvisorId(advisor.getId());
        advice.setTitle(ValidationService.sanitize(title));
        advice.setContent(ValidationService.sanitize(content));
        advice.setRead(false);

        if (adviceDAO.createAdvice(advice)) {
            JsonUtil.sendSuccess(response, "Financial advice sent to client.");
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to send advice.");
        }
    }
}
