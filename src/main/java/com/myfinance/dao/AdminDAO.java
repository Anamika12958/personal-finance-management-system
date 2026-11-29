package com.myfinance.dao;

import com.myfinance.model.Feedback;
import com.myfinance.model.SecuritySetting;
import com.myfinance.model.SystemSetting;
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
 * Data Access Object for Admin settings, feedback, and platform analytics.
 */
public class AdminDAO {

    public List<SecuritySetting> getAllSecuritySettings() {
        String sql = "SELECT id, setting_key, setting_value, description, updated_at "
                + "FROM security_settings ORDER BY setting_key ASC";
        List<SecuritySetting> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new SecuritySetting(
                        rs.getInt("id"),
                        rs.getString("setting_key"),
                        rs.getString("setting_value"),
                        rs.getString("description"),
                        rs.getTimestamp("updated_at")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error loading security settings", e);
        }
        return list;
    }

    public boolean updateSecuritySetting(String key, String value) {
        String sql = "UPDATE security_settings SET setting_value = ? WHERE setting_key = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            ps.setString(2, key);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating security setting", e);
        }
    }

    public List<SystemSetting> getAllSystemSettings() {
        String sql = "SELECT id, setting_key, setting_value, description, updated_at "
                + "FROM system_settings ORDER BY setting_key ASC";
        List<SystemSetting> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new SystemSetting(
                        rs.getInt("id"),
                        rs.getString("setting_key"),
                        rs.getString("setting_value"),
                        rs.getString("description"),
                        rs.getTimestamp("updated_at")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error loading system settings", e);
        }
        return list;
    }

    public boolean updateSystemSetting(String key, String value) {
        String sql = "UPDATE system_settings SET setting_value = ? WHERE setting_key = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            ps.setString(2, key);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating system setting", e);
        }
    }

    public boolean submitFeedback(Feedback feedback) {
        String sql = "INSERT INTO feedback (user_id, subject, content, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, feedback.getUserId());
            ps.setString(2, feedback.getSubject());
            ps.setString(3, feedback.getContent());
            ps.setString(4, feedback.getStatus() != null ? feedback.getStatus() : "PENDING");

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        feedback.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException("Error submitting feedback", e);
        }
    }

    public List<Feedback> getAllFeedback() {
        String sql = "SELECT f.id, f.user_id, f.subject, f.content, f.status, f.created_at, u.full_name AS user_name "
                + "FROM feedback f JOIN users u ON f.user_id = u.id ORDER BY f.created_at DESC";
        List<Feedback> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapFeedback(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching all feedback", e);
        }
        return list;
    }

    public List<Feedback> getFeedbackByUser(int userId) {
        String sql = "SELECT f.id, f.user_id, f.subject, f.content, f.status, f.created_at, u.full_name AS user_name "
                + "FROM feedback f JOIN users u ON f.user_id = u.id WHERE f.user_id = ? ORDER BY f.created_at DESC";
        List<Feedback> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapFeedback(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching user feedback", e);
        }
        return list;
    }

    public boolean updateFeedbackStatus(int feedbackId, String status) {
        String sql = "UPDATE feedback SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, feedbackId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating feedback status", e);
        }
    }

    public Map<String, Object> getPlatformStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        String userSql = "SELECT COUNT(*) AS total_users, "
                + "SUM(CASE WHEN active = TRUE THEN 1 ELSE 0 END) AS active_users, "
                + "SUM(CASE WHEN UPPER(role) = 'ADVISOR' THEN 1 ELSE 0 END) AS total_advisors "
                + "FROM users";
        String expSql = "SELECT COUNT(*) AS expense_count, COALESCE(SUM(amount), 0) AS expense_total FROM expenses";
        String fbSql = "SELECT COUNT(*) AS pending_feedback FROM feedback WHERE UPPER(status) = 'PENDING'";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(userSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("totalUsers", rs.getInt("total_users"));
                    stats.put("activeUsers", rs.getInt("active_users"));
                    stats.put("totalAdvisors", rs.getInt("total_advisors"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(expSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("totalExpensesCount", rs.getInt("expense_count"));
                    stats.put("totalExpensesAmount", rs.getDouble("expense_total"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(fbSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("pendingFeedbackCount", rs.getInt("pending_feedback"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error loading platform stats", e);
        }
        return stats;
    }

    private Feedback mapFeedback(ResultSet rs) throws SQLException {
        return new Feedback(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("subject"),
                rs.getString("content"),
                rs.getString("status"),
                rs.getTimestamp("created_at"),
                rs.getString("user_name")
        );
    }
}
