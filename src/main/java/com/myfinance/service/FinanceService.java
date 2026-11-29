package com.myfinance.service;

import com.myfinance.dao.BudgetDAO;
import com.myfinance.dao.ExpenseDAO;
import com.myfinance.model.Budget;

import java.util.List;
import java.util.Map;

public class FinanceService {

    private final ExpenseDAO expenseDAO;
    private final BudgetDAO budgetDAO;

    public FinanceService() {
        this.expenseDAO = new ExpenseDAO();
        this.budgetDAO = new BudgetDAO();
    }

    /**
     * Calculates the remaining budget for a given category in a specific month.
     *
     * @param userId    the user's ID
     * @param category  the budget category
     * @param monthYear the month-year string (e.g. "2026-11")
     * @return remaining budget amount (budgetLimit - spent)
     */
    public double calculateBudgetRemaining(int userId, String category, String monthYear) {
        Budget budget = budgetDAO.getBudgetByCategory(userId, category, monthYear);
        if (budget == null) {
            return 0.0;
        }
        Map<String, Double> totals = expenseDAO.getCategoryTotals(userId, monthYear);
        double spent = totals.getOrDefault(category, 0.0);
        return budget.getBudgetLimit() - spent;
    }

    /**
     * Returns a map of category -> total expense amount for the given month.
     */
    public Map<String, Double> getExpenseSummary(int userId, String monthYear) {
        return expenseDAO.getCategoryTotals(userId, monthYear);
    }

    /**
     * Calculates the total expenses for a user in a given month.
     */
    public double calculateTotalExpenses(int userId, String monthYear) {
        return expenseDAO.getTotalExpenses(userId, monthYear);
    }

    /**
     * Gets all budgets for a user in a given month, with the spent field
     * populated from actual expense totals.
     */
    public List<Budget> getBudgetsWithSpending(int userId, String monthYear) {
        List<Budget> budgets = budgetDAO.getBudgetsByUser(userId, monthYear);
        Map<String, Double> totals = expenseDAO.getCategoryTotals(userId, monthYear);

        for (Budget b : budgets) {
            double spent = totals.getOrDefault(b.getCategory(), 0.0);
            b.setSpent(spent);
        }
        return budgets;
    }
}
