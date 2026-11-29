package com.myfinance.model;

import java.sql.Timestamp;

public class Feedback {
    private int id;
    private int userId;
    private String subject;
    private String content;
    private String status;
    private Timestamp createdAt;
    // Transient field for display only, not stored in DB
    private String userName;

    public Feedback() {
    }

    public Feedback(int id, int userId, String subject, String content, String status,
                    Timestamp createdAt, String userName) {
        this.id = id;
        this.userId = userId;
        this.subject = subject;
        this.content = content;
        this.status = status;
        this.createdAt = createdAt;
        this.userName = userName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    @Override
    public String toString() {
        return "Feedback{" +
                "id=" + id +
                ", userId=" + userId +
                ", subject='" + subject + '\'' +
                ", content='" + content + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                ", userName='" + userName + '\'' +
                '}';
    }
}
