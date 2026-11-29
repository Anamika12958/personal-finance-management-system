package com.myfinance.dao;

import com.myfinance.model.Budget;
import com.myfinance.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Budget management.
 */
public class BudgetDAO {

    public boolean upsertBudget(Budget budget) {
        String sql = "INSERT INTO budgets (user_id, category, budget_limit, month_year) "
                + "VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE budget_limit = VALUES(budget_limit)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, budget.getUserId());
            ps.setString(2, budget.getCategory());
            ps.setDouble(3, budget.getBudgetLimit());
            ps.setString(4, budget.getMonthYear());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        budget.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException("Error saving budget", e);
        }
    }

    public boolean deleteBudget(int budgetId, int userId) {
        String sql = "DELETE FROM budgets WHERE id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, budgetId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting budget", e);
        }
    }

    public Budget getBudgetByCategory(int userId, String category, String monthYear) {
        String sql = "SELECT id, user_id, category, budget_limit, month_year, created_at "
                + "FROM budgets WHERE user_id = ? AND category = ? AND month_year = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, category);
            ps.setString(3, monthYear);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching budget by category", e);
        }
        return null;
    }

    public List<Budget> getBudgetsByUser(int userId, String monthYear) {
        String sql = "SELECT id, user_id, category, budget_limit, month_year, created_at "
                + "FROM budgets WHERE user_id = ? AND month_year = ? ORDER BY category ASC";
        List<Budget> budgets = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, monthYear);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    budgets.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching budgets for month", e);
        }
        return budgets;
    }

    public List<Budget> getAllBudgetsByUser(int userId) {
        String sql = "SELECT id, user_id, category, budget_limit, month_year, created_at "
                + "FROM budgets WHERE user_id = ? ORDER BY month_year DESC, category ASC";
        List<Budget> budgets = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    budgets.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching all user budgets", e);
        }
        return budgets;
    }

    private Budget mapRow(ResultSet rs) throws SQLException {
        return new Budget(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("category"),
                rs.getDouble("budget_limit"),
                rs.getString("month_year"),
                rs.getTimestamp("created_at"),
                0.0
        );
    }
}
