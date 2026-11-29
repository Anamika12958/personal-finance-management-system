package com.myfinance.servlet;

import com.myfinance.dao.AdviceDAO;
import com.myfinance.model.Advice;
import com.myfinance.model.User;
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
import java.util.List;
import java.util.Map;

/**
 * Allows users to view financial advice from advisors and mark advice as read.
 */
@WebServlet("/user/advice")
@MultipartConfig
public class UserAdviceServlet extends HttpServlet {

    private final AdviceDAO adviceDAO = new AdviceDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = ServletUtil.getSessionUser(request);
        if (user == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        List<Advice> adviceList = adviceDAO.getAdviceForUser(user.getId());
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("advice", ServletUtil.adviceToList(adviceList));
        JsonUtil.sendJson(response, HttpServletResponse.SC_OK, JsonUtil.toJsonObject(payload));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = ServletUtil.getSessionUser(request);
        if (user == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        Integer adviceId = ServletUtil.parseInt(request.getParameter("adviceId"));
        if (adviceId == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Advice ID is required.");
            return;
        }

        if (adviceDAO.markAsRead(adviceId, user.getId())) {
            JsonUtil.sendSuccess(response, "Advice marked as read.");
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, "Advice not found.");
        }
    }
}
