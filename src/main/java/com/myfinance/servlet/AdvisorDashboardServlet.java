package com.myfinance.servlet;

import com.myfinance.dao.AdviceDAO;
import com.myfinance.dao.MessageDAO;
import com.myfinance.dao.UserDAO;
import com.myfinance.model.Budget;
import com.myfinance.model.User;
import com.myfinance.service.FinanceService;
import com.myfinance.util.JsonUtil;
import com.myfinance.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides client overview and financial summaries for the authenticated ADVISOR.
 */
@WebServlet("/advisor/dashboard")
public class AdvisorDashboardServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final AdviceDAO adviceDAO = new AdviceDAO();
    private final MessageDAO messageDAO = new MessageDAO();
    private final FinanceService financeService = new FinanceService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User advisor = ServletUtil.getSessionUser(request);
        if (advisor == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        List<User> clients = userDAO.findUsersByRole("USER");
        String monthYear = ServletUtil.resolveMonthYear(request);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("advisor", ServletUtil.userToMap(advisor));
        payload.put("monthYear", monthYear);
        payload.put("clients", ServletUtil.usersToList(clients));
        payload.put("adviceSent", ServletUtil.adviceToList(adviceDAO.getAdviceByAdvisor(advisor.getId())));
        payload.put("unreadMessagesCount", messageDAO.getUnreadCount(advisor.getId()));

        Integer clientId = ServletUtil.parseInt(request.getParameter("clientId"));
        if (clientId != null) {
            User client = userDAO.findById(clientId);
            if (client != null && "USER".equalsIgnoreCase(client.getRole())) {
                double totalExpenses = financeService.calculateTotalExpenses(client.getId(), monthYear);
                Map<String, Double> categoryTotals = financeService.getExpenseSummary(client.getId(), monthYear);
                List<Budget> budgets = financeService.getBudgetsWithSpending(client.getId(), monthYear);

                Map<String, Object> clientSummary = new LinkedHashMap<>();
                clientSummary.put("client", ServletUtil.userToMap(client));
                clientSummary.put("totalExpenses", totalExpenses);
                clientSummary.put("categoryTotals", categoryTotals);
                clientSummary.put("budgets", ServletUtil.budgetsToList(budgets));
                payload.put("clientSummary", clientSummary);
            }
        }

        JsonUtil.sendJson(response, HttpServletResponse.SC_OK, JsonUtil.toJsonObject(payload));
    }
}
