package com.napier.group7;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

public class AppIntegrationTest {

    private static final String DB_LOCATION = "localhost:3307";
    private static final String DB_URL =
            "jdbc:mysql://" + DB_LOCATION + "/world?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password";

    private static WorldDatabaseConnectionApp app;
    private static Connection con;

    @FunctionalInterface
    private interface ThrowingConnectionConsumer {
        void accept(Connection connection) throws Exception;
    }

    @BeforeAll
    static void init() {
        app = new WorldDatabaseConnectionApp();
        app.connect(DB_LOCATION, 1000);
        con = app.getConnection();
        assertNotNull(con, "Expected active database connection to world DB on port 3307");
    }

    @AfterAll
    static void tearDown() {
        if (app != null) {
            app.disconnect();
        }
    }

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

    @Test
    void testReport1_AllCountries() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_A1_AllCountries.generateAllCountriesReport(conn)));
    }

    @Test
    void testReport2_CountriesByContinent() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_A2_CountriesByContinent.generateCountriesByContinentReport(conn, "Asia")));
    }

    @Test
    void testReport3_CountriesByRegion() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_A3_CountriesByRegion.generateCountriesByRegionReport(conn, "Western Europe")));
    }

    @Test
    void testReport4_TopNCountriesWorldwide() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(conn, 5)));
    }

    @Test
    void testReport5_TopNCountriesByContinent() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(conn, "Europe", 5)));
    }

    @Test
    void testReport6_TopNCountriesByRegion() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(conn, "Caribbean", 5)));
    }

    @Test
    void testReport7_TotalPopNregion() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(openStandaloneConnection(), "Caribbean")));
    }

    @Test
    void testReport8_PopulationOfNCountry() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_E4_PopulationOfNCountry.generateReport(openStandaloneConnection(), "Japan")));
    }

    @Test
    void testReport9_DistrictPopulation() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_E5_District_Population.generateReport(openStandaloneConnection(), "Tokyo")));
    }

    @Test
    void testReport10_CityPopulation() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_E6_CityPopulation.generateReport(openStandaloneConnection(), "Tokyo")));
    }

    @Test
    void testReport11_LanguageComparison() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_F1_LanguageComparison.generateReport(openStandaloneConnection())));
    }

    @Test
    void testReport12_ContinentDistribution() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> ContinentDistributionReport.generateReport(conn)));
    }

    @Test
    void testReport13_RegionDistribution() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> RegionDistributionReport.generateReport(conn)));
    }

    @Test
    void testReport14_CountryCityQuery() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> CountryCityQuery.generateReport(conn, "Japan")));
    }

    @Test
    void testReport15_RegionCitiesQuery() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> RegionCitiesQuery.generateReport(conn, "Caribbean")));
    }

    @Test
    void testReport16_CityQuery() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> City_Query.generateReport(conn, "Tokyo")));
    }

    @Test
    void testReport17_TopPopulatedCities() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> TopPopulatedCities.generateReport(openStandaloneConnection(), 5)));
    }

    @Test
    void testReport18_TopPopulatedCitiesInContinent() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> TopPopulatedCitiesInContinent.generateReport(openStandaloneConnection(), "Asia", 5)));
    }

    @Test
    void testReport19_ContinentPopulationReport() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> ContinentPopulationReport.generateReport(conn)));
    }

    @Test
    void testReport20_CountryDistributionsReport() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> CountryDistributionReport.generateReport(conn)));
    }

    @Test
    void testReport21_TopPopulatedCitiesInCountry() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> TopPopulatedCitiesInCountry.generateReport(openStandaloneConnection(), "Japan", 5)));
    }

    @Test
    void testReport22_TopPopulatedCitiesInDistrict() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(openStandaloneConnection(), "Tokyo", 5)));
    }

    @Test
    void testReport23_WorldPopulationReport() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> WorldPopulationReport.generateReport(openStandaloneConnection())));
    }

    @Test
    void testReport24_TopPopulatedCitiesInRegion() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> TopPopulatedCitiesInRegion.generateReport(openStandaloneConnection(), "Caribbean", 5)));
    }

    @Test
    void testReport25_ContinentCitiesQuery() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> ContinentCitiesQuery.generateReport(openStandaloneConnection(), "Asia")));
    }

    @Test
    void testReport26_AllCountriesDefault() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_A1_AllCountries.generateAllCountriesReport(conn)));
    }

    @Test
    void testReport27_CountriesByContinentDefault() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_A2_CountriesByContinent.generateCountriesByContinentReport(conn, null)));
    }

    @Test
    void testReport28_CountriesByRegionDefault() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_A3_CountriesByRegion.generateCountriesByRegionReport(conn, null)));
    }

    @Test
    void testReport29_TopNCountriesWorldwideDefault() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(conn, 10)));
    }

    @Test
    void testReport30_TopNCountriesByContinentDefault() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(conn, null, 10)));
    }

    @Test
    void testReport31_TopNCountriesByRegionDefault() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(conn, null, 10)));
    }

    @Test
    void testReport32_WorldCitiesQuery() {
        runWithSafeConnection(conn ->
                assertDoesNotThrow(() -> WorldCitiesQuery.generateReport(openStandaloneConnection())));
    }
}