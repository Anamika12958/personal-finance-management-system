package com.myfinance.servlet;

import com.myfinance.dao.AdviceDAO;
import com.myfinance.dao.ExpenseDAO;
import com.myfinance.dao.MessageDAO;
import com.myfinance.model.Advice;
import com.myfinance.model.Budget;
import com.myfinance.model.Expense;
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
 * Provides aggregated dashboard data for the authenticated USER.
 */
@WebServlet("/user/dashboard")
public class UserDashboardServlet extends HttpServlet {

    private final FinanceService financeService = new FinanceService();
    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private final AdviceDAO adviceDAO = new AdviceDAO();
    private final MessageDAO messageDAO = new MessageDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = ServletUtil.getSessionUser(request);
        if (user == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        String monthYear = ServletUtil.resolveMonthYear(request);
        double totalExpenses = financeService.calculateTotalExpenses(user.getId(), monthYear);
        Map<String, Double> categoryTotals = financeService.getExpenseSummary(user.getId(), monthYear);
        List<Budget> budgets = financeService.getBudgetsWithSpending(user.getId(), monthYear);
        List<Expense> expenses = expenseDAO.getExpensesByUserAndMonth(user.getId(), monthYear);
        List<Advice> adviceList = adviceDAO.getAdviceForUser(user.getId());
        long unreadAdvice = adviceList.stream().filter(a -> !a.isRead()).count();
        int unreadMessages = messageDAO.getUnreadCount(user.getId());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("monthYear", monthYear);
        payload.put("user", ServletUtil.userToMap(user));
        payload.put("totalExpenses", totalExpenses);
        payload.put("remainingIncome", user.getIncome() - totalExpenses);
        payload.put("categoryTotals", categoryTotals);
        payload.put("budgets", ServletUtil.budgetsToList(budgets));
        payload.put("recentExpenses", ServletUtil.expensesToList(expenses));
        payload.put("unreadAdviceCount", unreadAdvice);
        payload.put("unreadMessagesCount", unreadMessages);

        JsonUtil.sendJson(response, HttpServletResponse.SC_OK, JsonUtil.toJsonObject(payload));
    }
}
