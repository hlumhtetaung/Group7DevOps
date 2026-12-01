package com.napier.group7;

import java.sql.*;

public class US_E5_District_Population {

    private static final String URL =
            "jdbc:mysql://db:3306/world?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "password";
    private static final String DEFAULT_DISTRICT = "California";

    public static void generateReport(Connection con, String selectedDistrict) throws SQLException {
        int retries = 10;

        // Establish database connection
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
                    return;
                }
            }
        }

        if (con == null) {
            System.out.println("Connection Failed.");
            return;
        }

        // Display available districts
        String districtQuery =
                "SELECT DISTINCT District FROM city " +
                        "WHERE District IS NOT NULL AND District <> '' " +
                        "ORDER BY District";

        try (Connection connection = con;
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(districtQuery)) {

            System.out.println("\nAvailable Districts:");

            while (rs.next()) {
                System.out.println(rs.getString("District"));
            }

            // Use default district if not provided
            if (selectedDistrict == null || selectedDistrict.trim().isEmpty()) {
                selectedDistrict = DEFAULT_DISTRICT;
            } else {
                selectedDistrict = selectedDistrict.trim();
            }

            // Calculate total population of the selected district
            String populationQuery =
                    "SELECT District, SUM(Population) AS Total_Population " +
                            "FROM city " +
                            "WHERE District = ? " +
                            "GROUP BY District";

            try (PreparedStatement pstmt =
                         connection.prepareStatement(populationQuery)) {

                pstmt.setString(1, selectedDistrict);

                try (ResultSet rsFinal = pstmt.executeQuery()) {

                    if (rsFinal.next()) {
                        String district = rsFinal.getString("District");
                        long totalPopulation =
                                rsFinal.getLong("Total_Population");

                        System.out.println("\nDistrict: " + district);
                        System.out.println(
                                "Total Population: " + totalPopulation);
                    } else {
                        System.out.println(
                                "No data found for district: "
                                        + selectedDistrict);
                    }
                }
            } catch (SQLException e) {
                System.out.println("Query failed: " + e.getMessage());
            }

        } catch (SQLException e) {
            System.out.println("Database operation failed: " + e.getMessage());
        }
    }
}