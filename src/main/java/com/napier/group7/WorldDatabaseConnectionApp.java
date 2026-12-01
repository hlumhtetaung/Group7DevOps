package com.napier.group7;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class WorldDatabaseConnectionApp {

    private static final String DEFAULT_HOST = getEnv("DB_HOST", "db");
    private static final String DEFAULT_PORT = getEnv("DB_PORT", "3306");
    private static final String USER = getEnv("DB_USER", "root");
    private static final String PASSWORD = getEnv("DB_PASSWORD", "password");

    private static final int SELECTED_REPORT = 1;
    private static final int DEFAULT_TOP_N = 10;
    private static final String DEFAULT_CONTINENT = "Asia";
    private static final String DEFAULT_REGION = "Southeast Asia";
    private static final String DEFAULT_COUNTRY = "United Kingdom";
    private static final String DEFAULT_DISTRICT = "California";
    private static final String DEFAULT_CITY = "London";

    private Connection con;

    private static String getEnv(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isEmpty()) ? fallback : value;
    }

    public static void main(String[] args) {
        WorldDatabaseConnectionApp app = new WorldDatabaseConnectionApp();
        String location = args != null && args.length > 0 && !args[0].isBlank()
                ? args[0].trim()
                : DEFAULT_HOST + ":" + DEFAULT_PORT;
        int delayMillis = 1000;
        if (args != null && args.length > 1) {
            try {
                delayMillis = Math.max(0, Integer.parseInt(args[1]));
            } catch (NumberFormatException ignored) {
                delayMillis = 1000;
            }
        }
        app.generateReport(null, location, delayMillis);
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
                + "/world?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=5000&socketTimeout=5000";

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

        try {
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM country")) {
                if (rs.next()) {
                    System.out.println("Countries in database: " + rs.getInt(1));
                }
            }

            System.out.println("\nWORLD DATABASE REPORTING SYSTEM");
            System.out.println("Selected report option: " + SELECTED_REPORT);

            switch (SELECTED_REPORT) {
                case 1:
                    US_A1_AllCountries.generateAllCountriesReport(connection);
                    break;
                case 2:
                    US_A2_CountriesByContinent
                            .generateCountriesByContinentReport(connection, DEFAULT_CONTINENT);
                    break;
                case 3:
                    US_A3_CountriesByRegion
                            .generateCountriesByRegionReport(connection, DEFAULT_REGION);
                    break;
                case 4:
                    US_A4_TopNCountriesWorldwide
                            .generateTopNCountriesWorldwide(connection, DEFAULT_TOP_N);
                    break;
                case 5:
                    US_A5_TopNCountriesByContinent
                            .generateTopNCountriesByContinentReport(
                                    connection, DEFAULT_CONTINENT, DEFAULT_TOP_N);
                    break;
                case 6:
                    US_A6_TopNCountriesByRegion
                            .generateTopNCountriesByRegionReport(
                                    connection, DEFAULT_REGION, DEFAULT_TOP_N);
                    break;
                case 7:
                    US_E3_TotalPopNregion.generateReport(connection, DEFAULT_REGION);
                    break;
                case 8:
                    try {
                        US_E4_PopulationOfNCountry.generateReport(connection, DEFAULT_COUNTRY);
                    } catch (SQLException e) {
                        System.out.println("Report failed: " + e.getMessage());
                    }
                    break;
                case 9:
                    try {
                        US_E5_District_Population.generateReport(connection, DEFAULT_DISTRICT);
                    } catch (SQLException e) {
                        System.out.println("Report failed: " + e.getMessage());
                    }
                    break;
                case 10:
                    try {
                        US_E6_CityPopulation.generateReport(connection, DEFAULT_CITY);
                    } catch (SQLException e) {
                        System.out.println("Report failed: " + e.getMessage());
                    }
                    break;
                case 11:
                    US_F1_LanguageComparison.generateReport(connection);
                    break;
                case 12:
                    ContinentDistributionReport.generateReport(connection);
                    break;
                case 13:
                    RegionDistributionReport.generateReport(connection);
                    break;
                case 14:
                    CountryCityQuery.generateReport(connection, DEFAULT_COUNTRY);
                    break;
                case 15:
                    RegionCitiesQuery.generateReport(connection, DEFAULT_REGION);
                    break;
                case 16:
                    City_Query.generateReport(connection, DEFAULT_CITY);
                    break;
                case 17:
                    TopPopulatedCities.generateReport(connection, DEFAULT_TOP_N);
                    break;
                case 18:
                    TopPopulatedCitiesInContinent
                            .generateReport(connection, DEFAULT_CONTINENT, DEFAULT_TOP_N);
                    break;
                case 19:
                    ContinentPopulationReport.generateReport(connection);
                    break;
                case 20:
                    CountryDistributionReport.generateReport(connection);
                    break;
                case 21:
                    TopPopulatedCitiesInCountry
                            .generateReport(connection, DEFAULT_COUNTRY, DEFAULT_TOP_N);
                    break;
                case 22:
                    TopPopulatedCitiesInDistrict
                            .generateReport(connection, DEFAULT_DISTRICT, DEFAULT_TOP_N);
                    break;
                case 23:
                    WorldPopulationReport.generateReport(connection);
                    break;
                case 0:
                    System.out.println("Exiting application...");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }

        } catch (SQLException e) {
            System.out.println("Database query failed: " + e.getMessage());

        } finally {
            disconnect();
        }
    }
}