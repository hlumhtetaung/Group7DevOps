package com.napier.group7;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link WorldDatabaseConnectionApp} and the World database reports.
 * Requires a running database instance reachable on the configured host/port.
 */
public class AppIntegrationTest {

    private static final String DB_LOCATION = "localhost:3307";
    private static final String DB_URL =
            "jdbc:mysql://" + DB_LOCATION + "/world?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password";

    // Shared app and database connection across all test methods in this class
    private static WorldDatabaseConnectionApp app;
    private static Connection con;

    @FunctionalInterface
    private interface ThrowingConnectionConsumer {
        void accept(Connection connection) throws Exception;
    }

    /**
     * Opens the database connection once before any @Test method runs.
     */
    @BeforeAll
    static void init() {
        app = new WorldDatabaseConnectionApp();
        // Connect locally on port 3307 (mapped to container port 3306) with a 1000ms retry delay
        app.connect(DB_LOCATION, 1000);
        con = app.getConnection();
        assertNotNull(con, "Expected active database connection to world DB on port 3307");
    }

    /**
     * Closes the database connection once after all @Test methods finish.
     */
    @AfterAll
    static void tearDown() {
        if (app != null) {
            app.disconnect();
        }
    }

    /**
     * Ensures a usable open connection is passed to reports that close their
     * Connection in a finally block, keeping the shared connection healthy for later tests.
     */
    private void runWithSafeConnection(ThrowingConnectionConsumer action) {
        try {
            if (con == null || con.isClosed()) {
                app.connect(DB_LOCATION, 1000);
                con = app.getConnection();
                assertNotNull(con, "Expected reconnected database connection to world DB");
            }
            action.accept(con);
            if (con.isClosed()) {
                app.connect(DB_LOCATION, 1000);
                con = app.getConnection();
            }
        } catch (Exception e) {
            fail("Integration test failed: " + e.getMessage(), e);
        }
    }

    private Connection openStandaloneConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Temporarily replaces System.in with simulated keyboard input so Scanner-based
     * methods can run non-interactively, then restores the original System.in stream.
     */
    private void runWithSimulatedInput(String input, Runnable action) {
        InputStream originalIn = System.in;
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            action.run();
        } finally {
            System.setIn(originalIn);
        }
    }

    /**
     * Verifies core world database tables exist and are populated with rows.
     */
    @Test
    void testWorldDatabaseTablesExistAndHaveRows() throws SQLException {
        runWithSafeConnection(conn -> {
            try (Statement stmt = conn.createStatement()) {
                // Check country table row count
                try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM country")) {
                    assertTrue(rs.next());
                    assertTrue(rs.getInt(1) > 0, "country table should contain rows");
                }

                // Check city table row count
                try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM city")) {
                    assertTrue(rs.next());
                    assertTrue(rs.getInt(1) > 0, "city table should contain rows");
                }

                // Check countrylanguage table row count
                try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM countrylanguage")) {
                    assertTrue(rs.next());
                    assertTrue(rs.getInt(1) > 0, "countrylanguage table should contain rows");
                }
            }
        });
    }

    /**
     * Verifies the all-countries report executes cleanly against the live database.
     */
    @Test
    void testAllCountriesReportExecution() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_A1_AllCountries.generateAllCountriesReport(conn)));
    }

    /**
     * Tests continent filtering with both a valid continent and a non-existent value.
     */
    @Test
    void testCountriesByContinentValidAndUnknown() {
        runWithSafeConnection(conn -> {
            assertDoesNotThrow(() ->
                    US_A2_CountriesByContinent.generateCountriesByContinentReport(conn, "Asia"));
            assertDoesNotThrow(() ->
                    US_A2_CountriesByContinent.generateCountriesByContinentReport(conn, "NonExistentContinent"));
        });
    }

    /**
     * Tests region filtering with both a valid region and an unmatched value.
     */
    @Test
    void testCountriesByRegionValidAndUnknown() {
        runWithSafeConnection(conn -> {
            assertDoesNotThrow(() ->
                    US_A3_CountriesByRegion.generateCountriesByRegionReport(conn, "Southeast Asia"));
            assertDoesNotThrow(() ->
                    US_A3_CountriesByRegion.generateCountriesByRegionReport(conn, "Unknown Region"));
        });
    }

    /**
     * Tests boundary values (normal count, 1, and 0) for top N countries worldwide.
     */
    @Test
    void testTopNCountriesWorldwideBoundaries() {
        runWithSafeConnection(conn -> {
            assertDoesNotThrow(() ->
                    US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(conn, 5));
            assertDoesNotThrow(() ->
                    US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(conn, 1));
            assertDoesNotThrow(() ->
                    US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(conn, 0));
        });
    }

    /**
     * Tests top N country reports scoped to a continent and a region.
     */
    @Test
    void testTopNCountriesByContinentAndRegion() {
        runWithSafeConnection(conn -> {
            assertDoesNotThrow(() ->
                    US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(conn, "Europe", 3));
            assertDoesNotThrow(() ->
                    US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(conn, "Caribbean", 3));
        });
    }

    /**
     * Tests country city queries with a valid country and an unknown one.
     */
    @Test
    void testCountryCityQueryValidAndInvalid() {
        runWithSafeConnection(conn -> {
            assertDoesNotThrow(() -> CountryCityQuery.generateReport(conn, "Japan"));
            assertDoesNotThrow(() -> CountryCityQuery.generateReport(conn, "Atlantis"));
        });
    }

    /**
     * Tests population and top-N city reports against the live world database.
     */
    @Test
    void testPopulationAndTopCityReports() {
        runWithSafeConnection(conn -> {
            assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(openStandaloneConnection(), "Caribbean"));
            assertDoesNotThrow(() -> US_E4_PopulationOfNCountry.generateReport(openStandaloneConnection(), "Japan"));
            assertDoesNotThrow(() -> US_E5_District_Population.generateReport(openStandaloneConnection(), "Tokyo"));
            assertDoesNotThrow(() -> US_E6_CityPopulation.generateReport(openStandaloneConnection(), "Tokyo"));
            assertDoesNotThrow(() -> US_F1_LanguageComparison.generateReport(openStandaloneConnection()));
            assertDoesNotThrow(() -> TopPopulatedCities.generateReport(openStandaloneConnection(), 5));
            assertDoesNotThrow(() -> TopPopulatedCitiesInContinent.generateReport(openStandaloneConnection(), "Asia", 5));
            assertDoesNotThrow(() -> TopPopulatedCitiesInCountry.generateReport(openStandaloneConnection(), "Japan", 5));
            assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(openStandaloneConnection(), "Tokyo", 5));
            assertDoesNotThrow(() -> WorldCitiesQuery.generateReport(openStandaloneConnection()));
            assertDoesNotThrow(() -> WorldPopulationReport.generateReport(openStandaloneConnection()));
        });
    }

    /**
     * Tests menu execution and exit flow in WorldDatabaseConnectionApp. Hehe
     */
    @Test
    void testAppMenuExitFlow() {
        runWithSafeConnection(conn -> {
            String simulatedMenuInput = "\n0\n";
            runWithSimulatedInput(simulatedMenuInput, () -> {
                WorldDatabaseConnectionApp menuApp = new WorldDatabaseConnectionApp();
                assertDoesNotThrow(() -> menuApp.generateReport(conn, DB_LOCATION, 1000));
            });
        });
    }
}