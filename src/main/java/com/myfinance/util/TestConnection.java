
package com.myfinance.util;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConnection {

    public static void main(String[] args) {
        System.out.println("Starting database connection test...");

        try (Connection connection = DBConnection.getConnection()) {
            System.out.println("SUCCESS: Database connected!");

        } catch (SQLException e) {
            System.out.println("FAILED: Database connection error!");
            System.out.println("Reason: " + e.getMessage());
        }
    }
}