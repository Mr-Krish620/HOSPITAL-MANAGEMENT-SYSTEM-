
package com.hospital;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/hospital_management";

    private static final String USER = "root";

    private static final String PASSWORD =
            System.getenv("HOSPITAL_DB_PASSWORD");

    public static Connection getConnection() {

        // Check whether the environment variable exists
        if (PASSWORD == null || PASSWORD.isBlank()) {
            System.err.println(
                    "Database Error: HOSPITAL_DB_PASSWORD environment variable is not set."
            );
            return null;
        }

        try {
            Connection con = DriverManager.getConnection(
                    URL, USER, PASSWORD
            );

            System.out.println("MySQL Connected Successfully!");

            return con;

        } catch (SQLException e) {

            System.err.println("MySQL Connection Failed!");
            System.err.println("Reason: " + e.getMessage());

            return null;
        }
    }
}
