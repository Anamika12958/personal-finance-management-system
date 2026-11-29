package com.myfinance.dao;

import com.myfinance.model.Advice;
import com.myfinance.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for financial Advice records.
 */
public class AdviceDAO {

    public boolean createAdvice(Advice advice) {
        String sql = "INSERT INTO advice (user_id, advisor_id, title, content, is_read) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, advice.getUserId());
            ps.setInt(2, advice.getAdvisorId());
            ps.setString(3, advice.getTitle());
            ps.setString(4, advice.getContent());
            ps.setBoolean(5, advice.isRead());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        advice.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException("Error creating advice", e);
        }
    }

    public List<Advice> getAdviceForUser(int userId) {
        String sql = "SELECT a.id, a.user_id, a.advisor_id, a.title, a.content, a.created_at, a.is_read, "
                + "u.full_name AS user_name, adv.full_name AS advisor_name "
                + "FROM advice a "
                + "JOIN users u ON a.user_id = u.id "
                + "JOIN users adv ON a.advisor_id = adv.id "
                + "WHERE a.user_id = ? ORDER BY a.created_at DESC";
        List<Advice> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching advice for user", e);
        }
        return list;
    }

    public List<Advice> getAdviceByAdvisor(int advisorId) {
        String sql = "SELECT a.id, a.user_id, a.advisor_id, a.title, a.content, a.created_at, a.is_read, "
                + "u.full_name AS user_name, adv.full_name AS advisor_name "
                + "FROM advice a "
                + "JOIN users u ON a.user_id = u.id "
                + "JOIN users adv ON a.advisor_id = adv.id "
                + "WHERE a.advisor_id = ? ORDER BY a.created_at DESC";
        List<Advice> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, advisorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching advice by advisor", e);
        }
        return list;
    }

    public boolean markAsRead(int adviceId, int userId) {
        String sql = "UPDATE advice SET is_read = TRUE WHERE id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, adviceId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error marking advice as read", e);
        }
    }

    public boolean deleteAdvice(int adviceId, int advisorId) {
        String sql = "DELETE FROM advice WHERE id = ? AND advisor_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, adviceId);
            ps.setInt(2, advisorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting advice", e);
        }
    }

    private Advice mapRow(ResultSet rs) throws SQLException {
        return new Advice(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getInt("advisor_id"),
                rs.getString("title"),
                rs.getString("content"),
                rs.getTimestamp("created_at"),
                rs.getBoolean("is_read"),
                rs.getString("user_name"),
                rs.getString("advisor_name")
        );
    }
}
