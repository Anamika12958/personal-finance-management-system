
package com.myfinance.servlet;

import com.myfinance.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (fullName == null || email == null || password == null
                || fullName.trim().isEmpty()
                || email.trim().isEmpty()
                || password.isEmpty()) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Please fill in all fields.");
            return;
        }

        String sql = "INSERT INTO users (full_name, email, password) "
                   + "VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, fullName.trim());
            statement.setString(2, email.trim());
            statement.setString(3, password);

            statement.executeUpdate();

            response.getWriter().println(
                    "Registration successful! You can now log in.");

        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                response.setStatus(HttpServletResponse.SC_CONFLICT);
                response.getWriter().println(
                        "This email may already be registered.");
            } else {
                getServletContext().log(
                        "Registration failed.", e);
                response.setStatus(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().println(
                        "Registration failed. Please try again.");
            }
        }
    }
}