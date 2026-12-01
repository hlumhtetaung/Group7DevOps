package com.napier.group7;

import java.sql.*;

public class US_E3_TotalPopNregion {

    private static final String URL = "jdbc:mysql://db:3306/world?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "password";
    private static final String DEFAULT_REGION = "Southeast Asia";

    public static void generateReport(Connection con, String selectedRegion) {
        int retries = 10;

        // Establish connection
        for (int i = 1; i <= retries; i++) {
            System.out.println("Connecting to database, attempt " + i);
            try {
                if (con != null && !con.isClosed()) {
                    System.out.println("Connected successfully.");
                    break;
                }
                con = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connected successfully.");
                break;
            } catch (SQLException e) {
                System.out.println("Failed: " + e.getMessage());
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        if (con == null) {
            System.out.println("Could not connect to the database.");
            return;
        }

        // Display regions in the database
        String region_query = "SELECT Region FROM country GROUP BY Region";
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(region_query)) {
            while (rs.next()) {
                System.out.println("- " + rs.getString("Region"));
            }
        } catch (SQLException e) {
            System.out.println("Failed to retrieve regions: " + e.getMessage());
        }

        // Define the region for the query if not provided
        if (selectedRegion == null || selectedRegion.trim().isEmpty()) {
            selectedRegion = DEFAULT_REGION;
        } else {
            selectedRegion = selectedRegion.trim();
        }

        // Execute the query using a PreparedStatement
        String query = "SELECT Region, SUM(Population) AS TotalPopulation FROM country WHERE Region = ? GROUP BY Region";

        try (PreparedStatement pstmt = con.prepareStatement(query)) {
            pstmt.setString(1, selectedRegion);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String region = rs.getString("Region");
                    long totalPopulation = rs.getLong("TotalPopulation");
                    System.out.println("Region: " + region);
                    System.out.println("Total Population: " + totalPopulation);
                } else {
                    System.out.println("No data found for region: " + selectedRegion);
                }
            }
        } catch (SQLException e) {
            System.out.println("Query failed: " + e.getMessage());
        } finally {
            try {
                con.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                System.out.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}