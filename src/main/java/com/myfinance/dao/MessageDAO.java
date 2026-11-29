package com.myfinance.dao;

import com.myfinance.model.Message;
import com.myfinance.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for user-advisor messaging.
 */
public class MessageDAO {

    public boolean sendMessage(Message message) {
        String sql = "INSERT INTO messages (sender_id, receiver_id, subject, content, is_read) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, message.getSenderId());
            ps.setInt(2, message.getReceiverId());
            ps.setString(3, message.getSubject());
            ps.setString(4, message.getContent());
            ps.setBoolean(5, message.isRead());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        message.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException("Error sending message", e);
        }
    }

    public List<Message> getInboxMessages(int userId) {
        String sql = "SELECT m.id, m.sender_id, m.receiver_id, m.subject, m.content, m.created_at, m.is_read, "
                + "s.full_name AS sender_name, r.full_name AS receiver_name "
                + "FROM messages m "
                + "JOIN users s ON m.sender_id = s.id "
                + "JOIN users r ON m.receiver_id = r.id "
                + "WHERE m.receiver_id = ? ORDER BY m.created_at DESC";
        return queryMessages(sql, userId);
    }

    public List<Message> getSentMessages(int userId) {
        String sql = "SELECT m.id, m.sender_id, m.receiver_id, m.subject, m.content, m.created_at, m.is_read, "
                + "s.full_name AS sender_name, r.full_name AS receiver_name "
                + "FROM messages m "
                + "JOIN users s ON m.sender_id = s.id "
                + "JOIN users r ON m.receiver_id = r.id "
                + "WHERE m.sender_id = ? ORDER BY m.created_at DESC";
        return queryMessages(sql, userId);
    }

    public boolean markAsRead(int messageId, int receiverId) {
        String sql = "UPDATE messages SET is_read = TRUE WHERE id = ? AND receiver_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, messageId);
            ps.setInt(2, receiverId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error marking message as read", e);
        }
    }

    public int getUnreadCount(int userId) {
        String sql = "SELECT COUNT(*) FROM messages WHERE receiver_id = ? AND is_read = FALSE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting unread messages", e);
        }
        return 0;
    }

    private List<Message> queryMessages(String sql, int userId) {
        List<Message> messages = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    messages.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching messages", e);
        }
        return messages;
    }

    private Message mapRow(ResultSet rs) throws SQLException {
        return new Message(
                rs.getInt("id"),
                rs.getInt("sender_id"),
                rs.getInt("receiver_id"),
                rs.getString("subject"),
                rs.getString("content"),
                rs.getTimestamp("created_at"),
                rs.getBoolean("is_read"),
                rs.getString("sender_name"),
                rs.getString("receiver_name")
        );
    }
}
