package com.myfinance.dao;

import com.myfinance.model.Expense;
import com.myfinance.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for Expense CRUD and aggregation queries.
 */
public class ExpenseDAO {

    public boolean addExpense(Expense expense) {
        String sql = "INSERT INTO expenses (user_id, category, amount, expense_date, description) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, expense.getUserId());
            ps.setString(2, expense.getCategory());
            ps.setDouble(3, expense.getAmount());
            ps.setDate(4, expense.getExpenseDate());
            ps.setString(5, expense.getDescription());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        expense.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException("Error adding expense", e);
        }
    }

    public boolean updateExpense(Expense expense) {
        String sql = "UPDATE expenses SET category = ?, amount = ?, expense_date = ?, description = ? "
                + "WHERE id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, expense.getCategory());
            ps.setDouble(2, expense.getAmount());
            ps.setDate(3, expense.getExpenseDate());
            ps.setString(4, expense.getDescription());
            ps.setInt(5, expense.getId());
            ps.setInt(6, expense.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating expense", e);
        }
    }

    public boolean deleteExpense(int expenseId, int userId) {
        String sql = "DELETE FROM expenses WHERE id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, expenseId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting expense", e);
        }
    }

    public List<Expense> getExpensesByUser(int userId) {
        String sql = "SELECT id, user_id, category, amount, expense_date, description, created_at "
                + "FROM expenses WHERE user_id = ? ORDER BY expense_date DESC, id DESC";
        List<Expense> expenses = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    expenses.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching user expenses", e);
        }
        return expenses;
    }

    public List<Expense> getExpensesByUserAndMonth(int userId, String monthYear) {
        String sql = "SELECT id, user_id, category, amount, expense_date, description, created_at "
                + "FROM expenses WHERE user_id = ? AND DATE_FORMAT(expense_date, '%Y-%m') = ? "
                + "ORDER BY expense_date DESC, id DESC";
        List<Expense> expenses = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, monthYear);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    expenses.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching monthly expenses", e);
        }
        return expenses;
    }

    public Map<String, Double> getCategoryTotals(int userId, String monthYear) {
        String sql = "SELECT category, SUM(amount) AS total "
                + "FROM expenses WHERE user_id = ? AND DATE_FORMAT(expense_date, '%Y-%m') = ? "
                + "GROUP BY category ORDER BY total DESC";
        Map<String, Double> totals = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, monthYear);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    totals.put(rs.getString("category"), rs.getDouble("total"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error calculating category totals", e);
        }
        return totals;
    }

    public double getTotalExpenses(int userId, String monthYear) {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total "
                + "FROM expenses WHERE user_id = ? AND DATE_FORMAT(expense_date, '%Y-%m') = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, monthYear);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error calculating total expenses", e);
        }
        return 0.0;
    }

    private Expense mapRow(ResultSet rs) throws SQLException {
        return new Expense(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("category"),
                rs.getDouble("amount"),
                rs.getDate("expense_date"),
                rs.getString("description"),
                rs.getTimestamp("created_at")
        );
    }
}
