package com.myfinance.servlet;

import com.myfinance.dao.BudgetDAO;
import com.myfinance.model.Budget;
import com.myfinance.model.User;
import com.myfinance.service.FinanceService;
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
import java.util.List;
import java.util.Map;

/**
 * CRUD endpoint for monthly category budgets.
 */
@WebServlet("/user/budgets")
@MultipartConfig
public class BudgetServlet extends HttpServlet {

    private final BudgetDAO budgetDAO = new BudgetDAO();
    private final FinanceService financeService = new FinanceService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = ServletUtil.getSessionUser(request);
        if (user == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        String monthYear = ServletUtil.resolveMonthYear(request);
        List<Budget> budgets = financeService.getBudgetsWithSpending(user.getId(), monthYear);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("monthYear", monthYear);
        payload.put("budgets", ServletUtil.budgetsToList(budgets));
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

        if ("delete".equalsIgnoreCase(request.getParameter("action"))) {
            handleDelete(request, response, user);
            return;
        }

        String category = request.getParameter("category");
        Double limit = ServletUtil.parseDouble(request.getParameter("budgetLimit"));
        String monthYear = request.getParameter("monthYear");

        if (!ValidationService.isNotEmpty(category, monthYear)
                || !monthYear.trim().matches("^\\d{4}-\\d{2}$")
                || limit == null || !ValidationService.isPositiveAmount(limit)) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Valid category, month (YYYY-MM), and positive budget limit are required.");
            return;
        }

        Budget budget = new Budget();
        budget.setUserId(user.getId());
        budget.setCategory(ValidationService.sanitize(category));
        budget.setBudgetLimit(limit);
        budget.setMonthYear(monthYear.trim());

        if (budgetDAO.upsertBudget(budget)) {
            JsonUtil.sendSuccess(response, "Budget saved successfully.");
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to save budget.");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = ServletUtil.getSessionUser(request);
        if (user == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }
        handleDelete(request, response, user);
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        Integer id = ServletUtil.parseInt(request.getParameter("id"));
        if (id == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Budget ID is required.");
            return;
        }
        if (budgetDAO.deleteBudget(id, user.getId())) {
            JsonUtil.sendSuccess(response, "Budget deleted successfully.");
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, "Budget not found.");
        }
    }
}
