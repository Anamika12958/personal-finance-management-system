package com.myfinance.filter;

import com.myfinance.model.User;
import com.myfinance.util.JsonUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Role-based access control filter for /admin/*, /advisor/*, and /user/* routes.
 */
@WebFilter(urlPatterns = {"/admin/*", "/advisor/*", "/user/*"})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // no-op
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        String path = httpRequest.getServletPath();
        boolean isPageRequest = path.endsWith(".html") || path.endsWith(".jsp");

        if (user == null || !user.isActive()) {
            if (session != null && user != null && !user.isActive()) {
                session.invalidate();
            }
            if (isPageRequest) {
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/login.html");
            } else {
                JsonUtil.sendError(httpResponse, HttpServletResponse.SC_UNAUTHORIZED,
                        "Authentication required. Please log in.");
            }
            return;
        }

        String requiredRole = null;
        if (path.startsWith("/admin")) {
            requiredRole = "ADMIN";
        } else if (path.startsWith("/advisor")) {
            requiredRole = "ADVISOR";
        } else if (path.startsWith("/user")) {
            requiredRole = "USER";
        }

        if (requiredRole != null && !requiredRole.equalsIgnoreCase(user.getRole())) {
            if (isPageRequest) {
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "You do not have permission to access this resource.");
            } else {
                JsonUtil.sendError(httpResponse, HttpServletResponse.SC_FORBIDDEN,
                        "Access denied for role: " + user.getRole());
            }
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // no-op
    }
}
