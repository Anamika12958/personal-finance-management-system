package com.myfinance.servlet;

import com.myfinance.dao.AdminDAO;
import com.myfinance.model.User;
import com.myfinance.service.ValidationService;
import com.myfinance.util.JsonUtil;
import com.myfinance.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Admin endpoint for managing security and system configuration settings.
 */
@WebServlet("/admin/settings")
@MultipartConfig
public class AdminSettingsServlet extends HttpServlet {

    private final AdminDAO adminDAO = new AdminDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User admin = ServletUtil.getSessionUser(request);
        if (admin == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("securitySettings", ServletUtil.securitySettingsToList(adminDAO.getAllSecuritySettings()));
        payload.put("systemSettings", ServletUtil.systemSettingsToList(adminDAO.getAllSystemSettings()));
        JsonUtil.sendJson(response, HttpServletResponse.SC_OK, JsonUtil.toJsonObject(payload));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        User admin = ServletUtil.getSessionUser(request);
        if (admin == null) {
            JsonUtil.sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
            return;
        }

        String type = request.getParameter("type");
        String settingKey = request.getParameter("settingKey");
        String settingValue = request.getParameter("settingValue");

        if (!ValidationService.isNotEmpty(type, settingKey, settingValue)) {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Setting type, key, and value are required.");
            return;
        }

        boolean updated;
        if ("security".equalsIgnoreCase(type)) {
            updated = adminDAO.updateSecuritySetting(settingKey.trim(), ValidationService.sanitize(settingValue));
        } else if ("system".equalsIgnoreCase(type)) {
            updated = adminDAO.updateSystemSetting(settingKey.trim(), ValidationService.sanitize(settingValue));
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid setting type.");
            return;
        }

        if (updated) {
            JsonUtil.sendSuccess(response, "Setting updated successfully.");
        } else {
            JsonUtil.sendError(response, HttpServletResponse.SC_NOT_FOUND, "Setting key not found.");
        }
    }
}
