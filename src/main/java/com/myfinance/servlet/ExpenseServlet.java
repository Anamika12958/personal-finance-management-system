package com.myfinance.servlet;

import com.myfinance.dao.ExpenseDAO;
import com.myfinance.model.Expense;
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
import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * CRUD endpoint for user expenses.
 */
@WebServlet("/user/expenses")
@MultipartConfig
public class ExpenseServlet extends HttpServlet {

    private final ExpenseDAO expenseDAO = new ExpenseDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = ServletUtil.getSessionUser(request);
        if (user == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        String month = request.getParameter("month");
        List<Expense> expenses = (month != null && month.matches("^\\d{4}-\\d{2}$"))
                ? expenseDAO.getExpensesByUserAndMonth(user.getId(), month)
                : expenseDAO.getExpensesByUser(user.getId());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("expenses", ServletUtil.expensesToList(expenses));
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
        if ("delete".equalsIgnoreCase(action)) {
            handleDelete(request, response, user);
            return;
        }

        String category = request.getParameter("category");
        Double amount = ServletUtil.parseDouble(request.getParameter("amount"));
        String dateStr = request.getParameter("expenseDate");
        String description = request.getParameter("description");

        if (!ValidationService.isNotEmpty(category, dateStr) || amount == null || !ValidationService.isPositiveAmount(amount)) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Category, valid date, and positive amount are required.");
            return;
        }

        Date expenseDate;
        try {
            expenseDate = Date.valueOf(dateStr.trim());
        } catch (IllegalArgumentException e) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid date format (expected YYYY-MM-DD).");
            return;
        }

        Expense expense = new Expense();
        expense.setUserId(user.getId());
        expense.setCategory(ValidationService.sanitize(category));
        expense.setAmount(amount);
        expense.setExpenseDate(expenseDate);
        expense.setDescription(description != null ? ValidationService.sanitize(description) : "");

        if ("update".equalsIgnoreCase(action)) {
            Integer id = ServletUtil.parseInt(request.getParameter("id"));
            if (id == null) {
                JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Expense ID is required for update.");
                return;
            }
            expense.setId(id);
            if (expenseDAO.updateExpense(expense)) {
                JsonUtil.sendSuccess(response, "Expense updated successfully.");
            } else {
                JsonUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, "Expense not found.");
            }
            return;
        }

        if (expenseDAO.addExpense(expense)) {
            JsonUtil.sendSuccess(response, "Expense added successfully.");
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to add expense.");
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
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Expense ID is required.");
            return;
        }
        if (expenseDAO.deleteExpense(id, user.getId())) {
            JsonUtil.sendSuccess(response, "Expense deleted successfully.");
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, "Expense not found.");
        }
    }
}
