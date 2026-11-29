package com.myfinance.model;

import java.sql.Timestamp;

public class Advice {
    private int id;
    private int userId;
    private int advisorId;
    private String title;
    private String content;
    private Timestamp createdAt;
    private boolean read;
    // Transient fields for display only, not stored in DB
    private String userName;
    private String advisorName;

    public Advice() {
    }

    public Advice(int id, int userId, int advisorId, String title, String content,
                  Timestamp createdAt, boolean read, String userName, String advisorName) {
        this.id = id;
        this.userId = userId;
        this.advisorId = advisorId;
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
        this.read = read;
        this.userName = userName;
        this.advisorName = advisorName;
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

    public int getAdvisorId() {
        return advisorId;
    }

    public void setAdvisorId(int advisorId) {
        this.advisorId = advisorId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getAdvisorName() {
        return advisorName;
    }

    public void setAdvisorName(String advisorName) {
        this.advisorName = advisorName;
    }

    @Override
    public String toString() {
        return "Advice{" +
                "id=" + id +
                ", userId=" + userId +
                ", advisorId=" + advisorId +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", createdAt=" + createdAt +
                ", read=" + read +
                ", userName='" + userName + '\'' +
                ", advisorName='" + advisorName + '\'' +
                '}';
    }
}
