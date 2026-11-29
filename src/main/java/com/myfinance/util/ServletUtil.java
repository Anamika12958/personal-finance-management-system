package com.myfinance.util;

import com.myfinance.model.Advice;
import com.myfinance.model.Budget;
import com.myfinance.model.Expense;
import com.myfinance.model.Feedback;
import com.myfinance.model.Message;
import com.myfinance.model.SecuritySetting;
import com.myfinance.model.SystemSetting;
import com.myfinance.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared helpers for session extraction and model-to-map serialization.
 */
public final class ServletUtil {

    private ServletUtil() {
    }

    public static User getSessionUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (User) session.getAttribute("user") : null;
    }

    public static String resolveMonthYear(HttpServletRequest request) {
        String month = request.getParameter("month");
        if (month != null && month.matches("^\\d{4}-\\d{2}$")) {
            return month;
        }
        return YearMonth.now().toString();
    }

    public static Integer parseInt(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Double parseDouble(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Map<String, Object> userToMap(User u) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", u.getId());
        map.put("fullName", u.getFullName());
        map.put("email", u.getEmail());
        map.put("role", u.getRole());
        map.put("phone", u.getPhone());
        map.put("income", u.getIncome());
        map.put("active", u.isActive());
        map.put("createdAt", u.getCreatedAt() != null ? u.getCreatedAt().toString() : null);
        return map;
    }

    public static List<Map<String, Object>> usersToList(List<User> users) {
        List<Map<String, Object>> list = new ArrayList<>(users.size());
        for (User u : users) {
            list.add(userToMap(u));
        }
        return list;
    }

    public static Map<String, Object> expenseToMap(Expense e) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", e.getId());
        map.put("userId", e.getUserId());
        map.put("category", e.getCategory());
        map.put("amount", e.getAmount());
        map.put("expenseDate", e.getExpenseDate() != null ? e.getExpenseDate().toString() : null);
        map.put("description", e.getDescription());
        map.put("createdAt", e.getCreatedAt() != null ? e.getCreatedAt().toString() : null);
        return map;
    }

    public static List<Map<String, Object>> expensesToList(List<Expense> expenses) {
        List<Map<String, Object>> list = new ArrayList<>(expenses.size());
        for (Expense e : expenses) {
            list.add(expenseToMap(e));
        }
        return list;
    }

    public static Map<String, Object> budgetToMap(Budget b) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", b.getId());
        map.put("userId", b.getUserId());
        map.put("category", b.getCategory());
        map.put("budgetLimit", b.getBudgetLimit());
        map.put("monthYear", b.getMonthYear());
        map.put("spent", b.getSpent());
        map.put("remaining", b.getBudgetLimit() - b.getSpent());
        return map;
    }

    public static List<Map<String, Object>> budgetsToList(List<Budget> budgets) {
        List<Map<String, Object>> list = new ArrayList<>(budgets.size());
        for (Budget b : budgets) {
            list.add(budgetToMap(b));
        }
        return list;
    }

    public static Map<String, Object> adviceToMap(Advice a) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", a.getId());
        map.put("userId", a.getUserId());
        map.put("advisorId", a.getAdvisorId());
        map.put("title", a.getTitle());
        map.put("content", a.getContent());
        map.put("read", a.isRead());
        map.put("userName", a.getUserName());
        map.put("advisorName", a.getAdvisorName());
        map.put("createdAt", a.getCreatedAt() != null ? a.getCreatedAt().toString() : null);
        return map;
    }

    public static List<Map<String, Object>> adviceToList(List<Advice> list) {
        List<Map<String, Object>> out = new ArrayList<>(list.size());
        for (Advice a : list) {
            out.add(adviceToMap(a));
        }
        return out;
    }

    public static Map<String, Object> messageToMap(Message m) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", m.getId());
        map.put("senderId", m.getSenderId());
        map.put("receiverId", m.getReceiverId());
        map.put("subject", m.getSubject());
        map.put("content", m.getContent());
        map.put("read", m.isRead());
        map.put("senderName", m.getSenderName());
        map.put("receiverName", m.getReceiverName());
        map.put("createdAt", m.getCreatedAt() != null ? m.getCreatedAt().toString() : null);
        return map;
    }

    public static List<Map<String, Object>> messagesToList(List<Message> list) {
        List<Map<String, Object>> out = new ArrayList<>(list.size());
        for (Message m : list) {
            out.add(messageToMap(m));
        }
        return out;
    }

    public static Map<String, Object> feedbackToMap(Feedback f) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", f.getId());
        map.put("userId", f.getUserId());
        map.put("subject", f.getSubject());
        map.put("content", f.getContent());
        map.put("status", f.getStatus());
        map.put("userName", f.getUserName());
        map.put("createdAt", f.getCreatedAt() != null ? f.getCreatedAt().toString() : null);
        return map;
    }

    public static List<Map<String, Object>> feedbackToList(List<Feedback> list) {
        List<Map<String, Object>> out = new ArrayList<>(list.size());
        for (Feedback f : list) {
            out.add(feedbackToMap(f));
        }
        return out;
    }

    public static List<Map<String, Object>> securitySettingsToList(List<SecuritySetting> list) {
        List<Map<String, Object>> out = new ArrayList<>(list.size());
        for (SecuritySetting s : list) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", s.getId());
            map.put("settingKey", s.getSettingKey());
            map.put("settingValue", s.getSettingValue());
            map.put("description", s.getDescription());
            map.put("updatedAt", s.getUpdatedAt() != null ? s.getUpdatedAt().toString() : null);
            out.add(map);
        }
        return out;
    }

    public static List<Map<String, Object>> systemSettingsToList(List<SystemSetting> list) {
        List<Map<String, Object>> out = new ArrayList<>(list.size());
        for (SystemSetting s : list) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", s.getId());
            map.put("settingKey", s.getSettingKey());
            map.put("settingValue", s.getSettingValue());
            map.put("description", s.getDescription());
            map.put("updatedAt", s.getUpdatedAt() != null ? s.getUpdatedAt().toString() : null);
            out.add(map);
        }
        return out;
    }
}
