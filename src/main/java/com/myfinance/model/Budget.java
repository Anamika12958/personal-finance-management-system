package com.myfinance.model;

import java.sql.Timestamp;

public class Budget {
    private int id;
    private int userId;
    private String category;
    private double budgetLimit;
    private String monthYear;
    private Timestamp createdAt;
    // Transient field for display only, not stored in DB
    private double spent;

    public Budget() {
    }

    public Budget(int id, int userId, String category, double budgetLimit, String monthYear,
                  Timestamp createdAt, double spent) {
        this.id = id;
        this.userId = userId;
        this.category = category;
        this.budgetLimit = budgetLimit;
        this.monthYear = monthYear;
        this.createdAt = createdAt;
        this.spent = spent;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getBudgetLimit() {
        return budgetLimit;
    }

    public void setBudgetLimit(double budgetLimit) {
        this.budgetLimit = budgetLimit;
    }

    public String getMonthYear() {
        return monthYear;
    }

    public void setMonthYear(String monthYear) {
        this.monthYear = monthYear;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public double getSpent() {
        return spent;
    }

    public void setSpent(double spent) {
        this.spent = spent;
    }

    @Override
    public String toString() {
        return "Budget{" +
                "id=" + id +
                ", userId=" + userId +
                ", category='" + category + '\'' +
                ", budgetLimit=" + budgetLimit +
                ", monthYear='" + monthYear + '\'' +
                ", createdAt=" + createdAt +
                ", spent=" + spent +
                '}';
    }
}
