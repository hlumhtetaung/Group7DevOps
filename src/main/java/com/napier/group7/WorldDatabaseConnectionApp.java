package com.napier.group7;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class WorldDatabaseConnectionApp {

    private static final String DEFAULT_HOST = getEnv("DB_HOST", "localhost");
    private static final String DEFAULT_PORT = getEnv("DB_PORT", "3307");
    private static final String USER = getEnv("DB_USER", "root");
    private static final String PASSWORD = getEnv("DB_PASSWORD", "password");

    private Connection con;

    private static String getEnv(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isEmpty()) ? fallback : value;
    }

    public Connection getConnection() {
        return con;
    }

    public void connect(String location, int delayMillis) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("Could not load SQL driver");
            return;
        }

        String url = "jdbc:mysql://" + location
                + "/world?useSSL=false&allowPublicKeyRetrieval=true";

        int retries = 10;
        for (int i = 0; i < retries; i++) {
            System.out.println("Connecting to " + location + ", attempt " + (i + 1));
            try {
                if (i > 0 || delayMillis > 0) {
                    Thread.sleep(delayMillis);
                }
                this.con = DriverManager.getConnection(url, USER, PASSWORD);
                System.out.println("Connected successfully!");
                return;
            } catch (SQLException e) {
                System.out.println("Failed: " + e.getMessage());
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public void disconnect() {
        if (con != null) {
            try {
                con.close();
                con = null;
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                System.out.println("Error closing database connection.");
            }
        }
    }

    public void generateReport(Connection connection, String location, int delayMillis) {
        try {
            if (connection == null || connection.isClosed()) {
                String targetLocation = (location == null || location.trim().isEmpty())
                        ? DEFAULT_HOST + ":" + DEFAULT_PORT
                        : location.trim();
                int delay = Math.max(0, delayMillis);
                connect(targetLocation, delay);
                connection = this.con;
            } else {
                this.con = connection;
            }
        } catch (SQLException e) {
            System.out.println("Database connection check failed: " + e.getMessage());
            return;
        }

        if (connection == null) {
            System.out.println("Could not connect to the database.");
            return;
        }

        try (Scanner scanner = new Scanner(System.in)) {

            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM country")) {

                if (rs.next()) {
                    System.out.println("Countries in database: " + rs.getInt(1));
                }
            }

            int choice;
            if (scanner.hasNextLine()) {
                scanner.nextLine(); // Eliminate leftover newline
            }

            do {
                System.out.println("\nWORLD DATABASE REPORTING SYSTEM");
                System.out.println("1. All Countries");
                System.out.println("2. Countries by Continent");
                System.out.println("3. Countries by Region");
                System.out.println("4. Top N Countries Worldwide");
                System.out.println("5. Top N Countries by Continent");
                System.out.println("6. Top N Countries by Region");
                System.out.println("7. Total Population in Region");
                System.out.println("8. Population of N Country");
                System.out.println("9. District Population");
                System.out.println("10. City Population");
                System.out.println("11. Language Comparison");
                System.out.println("12. Continent Distribution");
                System.out.println("13. Region Distribution");
                System.out.println("14. Country-City Query");
                System.out.println("15. Region Cities Query");
                System.out.println("16. City Query");
                System.out.println("17. Top Populated Cities");
                System.out.println("18. Top Populated Cities in Continent");
                System.out.println("19. Continent Population Report");
                System.out.println("20. Country Distributions Report");
                System.out.println("21. Top Populated Cities in Country");
                System.out.println("22. Top Populated Cities in District");
                System.out.println("23. World Population Report");
                System.out.println("0. Exit");

                System.out.print("\nEnter your choice: ");

                while (!scanner.hasNextInt()) {
                    if (!scanner.hasNext()) {
                        choice = 0;
                        break;
                    }
                    System.out.println("Please enter a valid number.");
                    scanner.next();
                    System.out.print("Enter your choice: ");
                }

                if (!scanner.hasNextInt()) {
                    choice = 0;
                } else {
                    choice = scanner.nextInt();
                }

                switch (choice) {
                    case 1:
                        US_A1_AllCountries.generateAllCountriesReport(connection);
                        break;
                    case 2: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter continent: ");
                        String continent = scanner.hasNextLine() ? scanner.nextLine() : "";
                        US_A2_CountriesByContinent
                                .generateCountriesByContinentReport(connection, continent);
                        break;
                    }
                    case 3: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter region: ");
                        String region = scanner.hasNextLine() ? scanner.nextLine() : "";
                        US_A3_CountriesByRegion
                                .generateCountriesByRegionReport(connection, region);
                        break;
                    }
                    case 4: {
                        System.out.print("Enter the number of countries: ");
                        int n = scanner.hasNextInt() ? scanner.nextInt() : 10;
                        US_A4_TopNCountriesWorldwide
                                .generateTopNCountriesWorldwide(connection, n);
                        break;
                    }
                    case 5: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter continent: ");
                        String continent = scanner.hasNextLine() ? scanner.nextLine() : "";
                        System.out.print("Enter the number of countries: ");
                        int n = scanner.hasNextInt() ? scanner.nextInt() : 10;
                        US_A5_TopNCountriesByContinent
                                .generateTopNCountriesByContinentReport(connection, continent, n);
                        break;
                    }
                    case 6: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter region: ");
                        String region = scanner.hasNextLine() ? scanner.nextLine() : "";
                        System.out.print("Enter the number of countries: ");
                        int n = scanner.hasNextInt() ? scanner.nextInt() : 10;
                        US_A6_TopNCountriesByRegion
                                .generateTopNCountriesByRegionReport(connection, region, n);
                        break;
                    }
                    case 7: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter region: ");
                        String region = scanner.hasNextLine() ? scanner.nextLine() : "";
                        US_E3_TotalPopNregion.generateReport(connection, region);
                        break;
                    }
                    case 8: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter country: ");
                        String country = scanner.hasNextLine() ? scanner.nextLine() : "";
                        try {
                            US_E4_PopulationOfNCountry.generateReport(connection, country);
                        } catch (SQLException e) {
                            System.out.println("Report failed: " + e.getMessage());
                        }
                        break;
                    }
                    case 9: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter district: ");
                        String district = scanner.hasNextLine() ? scanner.nextLine() : "";
                        try {
                            US_E5_District_Population.generateReport(connection, district);
                        } catch (SQLException e) {
                            System.out.println("Report failed: " + e.getMessage());
                        }
                        break;
                    }
                    case 10: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter city: ");
                        String city = scanner.hasNextLine() ? scanner.nextLine() : "";
                        try {
                            US_E6_CityPopulation.generateReport(connection, city);
                        } catch (SQLException e) {
                            System.out.println("Report failed: " + e.getMessage());
                        }
                        break;
                    }
                    case 11:
                        US_F1_LanguageComparison.generateReport(connection);
                        break;
                    case 12:
                        ContinentDistributionReport.generateReport(connection);
                        break;
                    case 13:
                        RegionDistributionReport.generateReport(connection);
                        break;
                    case 14: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter country: ");
                        String country = scanner.hasNextLine() ? scanner.nextLine() : "";
                        CountryCityQuery.generateReport(connection, country);
                        break;
                    }
                    case 15: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter region: ");
                        String region = scanner.hasNextLine() ? scanner.nextLine() : "";
                        RegionCitiesQuery.generateReport(connection, region);
                        break;
                    }
                    case 16: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter city: ");
                        String city = scanner.hasNextLine() ? scanner.nextLine() : "";
                        City_Query.generateReport(connection, city);
                        break;
                    }
                    case 17: {
                        System.out.print("Enter N: ");
                        int n = scanner.hasNextInt() ? scanner.nextInt() : 10;
                        TopPopulatedCities.generateReport(connection, n);
                        break;
                    }
                    case 18: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter continent: ");
                        String continent = scanner.hasNextLine() ? scanner.nextLine() : "";
                        System.out.print("Enter N: ");
                        int n = scanner.hasNextInt() ? scanner.nextInt() : 10;
                        TopPopulatedCitiesInContinent.generateReport(connection, continent, n);
                        break;
                    }
                    case 19:
                        ContinentPopulationReport.generateReport(connection);
                        break;
                    case 20:
                        CountryDistributionReport.generateReport(connection);
                        break;
                    case 21: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter country: ");
                        String country = scanner.hasNextLine() ? scanner.nextLine() : "";
                        System.out.print("Enter N: ");
                        int n = scanner.hasNextInt() ? scanner.nextInt() : 10;
                        TopPopulatedCitiesInCountry.generateReport(connection, country, n);
                        break;
                    }
                    case 22: {
                        if (scanner.hasNextLine()) scanner.nextLine();
                        System.out.print("Enter district: ");
                        String district = scanner.hasNextLine() ? scanner.nextLine() : "";
                        System.out.print("Enter N: ");
                        int n = scanner.hasNextInt() ? scanner.nextInt() : 10;
                        TopPopulatedCitiesInDistrict.generateReport(connection, district, n);
                        break;
                    }
                    case 23:
                        WorldPopulationReport.generateReport(connection);
                        break;
                    case 0:
                        System.out.println("Exiting application...");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }

            } while (choice != 0);

        } catch (SQLException e) {
            System.out.println("Database query failed: " + e.getMessage());

        } finally {
            disconnect();
        }
    }
}