package com.napier.group7;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class TopPopulatedCitiesInContinent {

    // Local test settings. The port matches docker-compose.yml (3307).
    private static final String URL =
            "jdbc:mysql://localhost:3307/world?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "password";

    public static void generateReport(Connection con, String continent, int n) {
        int retries = 10;

        for (int i = 1; i <= retries; i++) {
            System.out.println("Connecting to database, attempt " + i);
            try {
                if (con != null && !con.isClosed()) {
                    System.out.println("Connected");
                    break;
                }
                con = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connected");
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
            System.out.println("Could not connect to the database");
            return;
        }

        Scanner scanner = null;

        // Get continent from parameter if provided, otherwise prompt user
        if (continent == null || continent.trim().isEmpty()) {
            scanner = new Scanner(System.in);
            System.out.print("Enter the continent name (e.g., Asia, Europe, Africa): ");
            continent = scanner.nextLine().trim();
        } else {
            continent = continent.trim();
        }

        // Get N from parameter if positive, otherwise prompt user
        if (n <= 0) {
            n = 10; // Default fallback
            if (scanner == null) {
                scanner = new Scanner(System.in);
            }
            System.out.print("Enter the number of top populated cities to view (N): ");
            if (scanner.hasNextInt()) {
                n = scanner.nextInt();
            }
        }

        // SQL query joining city and country, filtering by continent, ordered by population descending
        String sql = "SELECT city.Name AS CityName, country.Name AS CountryName, country.Continent, city.District, city.Population " +
                "FROM city " +
                "JOIN country ON city.CountryCode = country.Code " +
                "WHERE country.Continent = ? " +
                "ORDER BY city.Population DESC " +
                "LIMIT ?";

        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, continent);
            pstmt.setInt(2, n);

            try (ResultSet rs = pstmt.executeQuery()) {
                System.out.println("\nTop " + n + " Populated Cities in " + continent + ":");
                System.out.println("------------------------------------------------------------------------------------------------------------------");
                System.out.printf("%-25s | %-25s | %-20s | %-15s | %s%n", "City", "Country", "District", "Continent", "Population");
                System.out.println("------------------------------------------------------------------------------------------------------------------");

                boolean hasResults = false;
                while (rs.next()) {
                    hasResults = true;
                    String cityName = rs.getString("CityName");
                    String countryName = rs.getString("CountryName");
                    String district = rs.getString("District");
                    String cont = rs.getString("Continent");
                    int population = rs.getInt("Population");

                    System.out.printf("%-25s | %-25s | %-20s | %-15s | %,d%n", cityName, countryName, district, cont, population);
                }

                if (!hasResults) {
                    System.out.println("No cities found for the continent: " + continent);
                }
                System.out.println("------------------------------------------------------------------------------------------------------------------");
            }
        } catch (SQLException e) {
            System.out.println("Query failed: " + e.getMessage());
        } finally {
            try {
                con.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                System.out.println("Error closing connection");
            }
        }
    }
}