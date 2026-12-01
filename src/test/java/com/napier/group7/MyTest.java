package com.napier.group7;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class MyTest {

    private Connection connection;
    private Statement mockStatement;
    private PreparedStatement mockPreparedStatement;
    private ResultSet mockResultSet;
    private ResultSetMetaData mockMetaData;

    private void runWithSimulatedInput(String input, Runnable action) {
        InputStream originalIn = System.in;
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            action.run();
        } finally {
            System.setIn(originalIn);
        }
    }

    @BeforeEach
    public void setUp() throws Exception {
        // Mock connection for isolated testing
        connection = Mockito.mock(Connection.class);

        // Initialize additional mocks to prevent NullPointerExceptions during execution
        mockStatement = mock(Statement.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);
        mockMetaData = mock(ResultSetMetaData.class);

        when(connection.isClosed()).thenReturn(false);

        // Stub connection to return mocked statements
        when(connection.createStatement()).thenReturn(mockStatement);
        when(connection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);

        // Reset row counter on each query execution so multi-query reports still get rows
        AtomicInteger rowCounter = new AtomicInteger(0);
        when(mockStatement.executeQuery(anyString())).thenAnswer(inv -> {
            rowCounter.set(0);
            return mockResultSet;
        });
        when(mockPreparedStatement.executeQuery()).thenAnswer(inv -> {
            rowCounter.set(0);
            return mockResultSet;
        });
        when(mockResultSet.next()).thenAnswer(inv -> rowCounter.getAndIncrement() < 2);

        when(mockStatement.executeUpdate(anyString())).thenReturn(1);
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        // Stub ResultSet metadata (helps prevent errors if reports inspect columns dynamically)
        when(mockResultSet.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getColumnCount()).thenReturn(5);
        when(mockMetaData.getColumnName(Mockito.anyInt())).thenReturn("Name");

        // Country and city table columns
        when(mockResultSet.getString("Code")).thenReturn("JPN", "FRA", "CUB");
        when(mockResultSet.getString("CountryCode")).thenReturn("JPN", "FRA", "CUB");
        when(mockResultSet.getString("Name")).thenReturn("Japan", "France", "Cuba");
        when(mockResultSet.getString("CityName")).thenReturn("Tokyo", "Paris", "Havana");
        when(mockResultSet.getString("CountryName")).thenReturn("Japan", "France", "Cuba");
        when(mockResultSet.getString("Continent")).thenReturn("Asia", "Europe", "North America");
        when(mockResultSet.getString("Region")).thenReturn("Eastern Asia", "Western Europe", "Caribbean");

        // Population and aggregate stubs
        when(mockResultSet.getInt("Population")).thenReturn(125960000, 67390000, 11326616);
        when(mockResultSet.getLong("Population")).thenReturn(125960000L, 67390000L, 11326616L);
        when(mockResultSet.getLong("TotalPopulation")).thenReturn(1500000000L, 750000000L, 40000000L);
        when(mockResultSet.getLong("Total_Population")).thenReturn(125960000L, 67390000L, 11326616L);
        when(mockResultSet.getLong("UrbanPopulation")).thenReturn(900000000L, 500000000L, 25000000L);
        when(mockResultSet.getLong("RuralPopulation")).thenReturn(600000000L, 250000000L, 15000000L);
        when(mockResultSet.getLong("TotalSpeakers")).thenReturn(1300000000L, 400000000L, 350000000L);
        when(mockResultSet.getLong("WorldPopulation")).thenReturn(6000000000L);

        // Capital, district, language, and percentage columns
        when(mockResultSet.getString("Capital")).thenReturn("Tokyo", "Paris", "Havana");
        when(mockResultSet.getString("Country")).thenReturn("Japan", "France", "Cuba");
        when(mockResultSet.getString("District")).thenReturn("Tokyo", "Île-de-France", "La Habana");
        when(mockResultSet.getString("Language")).thenReturn("Japanese", "French", "Spanish");
        when(mockResultSet.getDouble("Percentage")).thenReturn(99.0, 92.0, 100.0);
        when(mockResultSet.getDouble("UrbanPercentage")).thenReturn(60.0, 66.67, 62.5);
        when(mockResultSet.getDouble("RuralPercentage")).thenReturn(40.0, 33.33, 37.5);
        when(mockResultSet.getDouble("WorldPercentage")).thenReturn(21.67, 6.67, 5.83);
    }

    @AfterEach
    public void tearDown() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (Exception ignored) {}
        }
    }

    // --- Connection Validation Test ---
    @Test
    public void testConnectionNotNull() {
        assertNotNull(connection, "Database connection mock should be initialized.");
    }

    // --- Cases 1 to 6: Parameterized Report Methods ---

    @Test
    public void testCase1_AllCountries() {
        assertDoesNotThrow(() -> US_A1_AllCountries.generateAllCountriesReport(connection));
    }

    @Test
    public void testCase2_CountriesByContinent() {
        assertDoesNotThrow(() -> US_A2_CountriesByContinent.generateCountriesByContinentReport(connection, "Asia"));
    }

    @Test
    public void testCase3_CountriesByRegion() {
        assertDoesNotThrow(() -> US_A3_CountriesByRegion.generateCountriesByRegionReport(connection, "Western Europe"));
    }

    @Test
    public void testCase4_TopNCountriesWorldwide() {
        assertDoesNotThrow(() -> US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(connection, 5));
    }

    @Test
    public void testCase5_TopNCountriesByContinent() {
        assertDoesNotThrow(() -> US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(connection, "Europe", 5));
    }

    @Test
    public void testCase6_TopNCountriesByRegion() {
        assertDoesNotThrow(() -> US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(connection, "Caribbean", 5));
    }

    // --- Cases 7 to 23: Report Method Invocations ---

    @Test
    public void testCase7_TotalPopNregion() {
        assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(connection, "Caribbean"), "Case 7 execution check");
    }

    @Test
    public void testCase8_PopulationOfNCountry() {
        assertDoesNotThrow(() -> US_E4_PopulationOfNCountry.generateReport(connection, "Japan"), "Case 8 execution check");
    }

    @Test
    public void testCase9_DistrictPopulation() {
        assertDoesNotThrow(() -> US_E5_District_Population.generateReport(connection, "Tokyo"), "Case 9 execution check");
    }

    @Test
    public void testCase10_CityPopulation() {
        assertDoesNotThrow(() -> US_E6_CityPopulation.generateReport(connection, "Tokyo"), "Case 10 execution check");
    }

    @Test
    public void testCase11_LanguageComparison() {
        assertDoesNotThrow(() -> US_F1_LanguageComparison.generateReport(connection), "Case 11 execution check");
    }

    @Test
    public void testCase12_ContinentDistribution() {
        assertDoesNotThrow(() -> ContinentDistributionReport.generateReport(connection), "Case 12 execution check");
    }

    @Test
    public void testCase13_RegionDistribution() {
        assertDoesNotThrow(() -> RegionDistributionReport.generateReport(connection), "Case 13 execution check");
    }

    @Test
    public void testCase14_CountryCityQuery() {
        assertDoesNotThrow(() -> CountryCityQuery.generateReport(connection, "Japan"), "Case 14 execution check");
    }

    @Test
    public void testCase15_RegionCitiesQuery() {
        assertDoesNotThrow(() -> RegionCitiesQuery.generateReport(connection, "Caribbean"), "Case 15 execution check");
    }

    @Test
    public void testCase16_CityQuery() {
        assertDoesNotThrow(() -> City_Query.generateReport(connection, "Tokyo"), "Case 16 execution check");
    }

    @Test
    public void testCase17_TopPopulatedCities() {
        assertDoesNotThrow(() -> TopPopulatedCities.generateReport(connection, 5), "Case 17 execution check");
    }

    @Test
    public void testCase18_TopPopulatedCitiesInContinent() {
        assertDoesNotThrow(() -> TopPopulatedCitiesInContinent.generateReport(connection, "Asia", 5), "Case 18 execution check");
    }

    @Test
    public void testCase19_ContinentPopulationReport() {
        assertDoesNotThrow(() -> ContinentPopulationReport.generateReport(connection), "Case 19 execution check");
    }

    @Test
    public void testCase20_CountryDistributionsReport() {
        assertDoesNotThrow(() -> CountryDistributionReport.generateReport(connection), "Case 20 execution check");
    }

    @Test
    public void testCase21_TopPopulatedCitiesInCountry() {
        assertDoesNotThrow(() -> TopPopulatedCitiesInCountry.generateReport(connection, "Japan", 5), "Case 21 execution check");
    }

    @Test
    public void testCase22_TopPopulatedCitiesInDistrict() {
        assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(connection, "Tokyo", 5), "Case 22 execution check");
    }

    @Test
    public void testCase23_WorldPopulationReport() {
        assertDoesNotThrow(() -> WorldPopulationReport.generateReport(connection), "Case 23 execution check");
    }

    // --- Empty ResultSets, SQL Errors, Close Errors, Scanner Fallbacks, and App Menu ---

    @Test
    public void testEmptyResultSets() throws SQLException {
        when(mockResultSet.next()).thenReturn(false);

        assertDoesNotThrow(() -> {
            US_E3_TotalPopNregion.generateReport(connection, "Caribbean");
            US_E4_PopulationOfNCountry.generateReport(connection, "Japan");
            US_E5_District_Population.generateReport(connection, "Tokyo");
            US_E6_CityPopulation.generateReport(connection, "Tokyo");
            TopPopulatedCities.generateReport(connection, 5);
            TopPopulatedCitiesInDistrict.generateReport(connection, "Tokyo", 5);
            WorldCitiesQuery.generateReport(connection);
        });
    }

    @Test
    public void testSqlExceptionsAndCloseFailure() throws Exception {
        when(mockStatement.executeQuery(anyString())).thenThrow(new SQLException("Statement failed"));
        when(mockPreparedStatement.executeQuery()).thenThrow(new SQLException("PreparedStatement failed"));
        doThrow(new SQLException("Close failed")).when(connection).close();

        assertDoesNotThrow(() -> {
            US_E3_TotalPopNregion.generateReport(connection, "Caribbean");
            US_E4_PopulationOfNCountry.generateReport(connection, "Japan");
            US_E5_District_Population.generateReport(connection, "Tokyo");
            US_E6_CityPopulation.generateReport(connection, "Tokyo");
            US_F1_LanguageComparison.generateReport(connection);
            TopPopulatedCities.generateReport(connection, 5);
            TopPopulatedCitiesInDistrict.generateReport(connection, "Tokyo", 5);
            WorldCitiesQuery.generateReport(connection);
            WorldPopulationReport.generateReport(connection);
        });
    }

    @Test
    public void testScannerFallbackBranches() {
        runWithSimulatedInput("Tokyo\n5\n", () ->
                assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(connection, "", 0)));

        runWithSimulatedInput("Caribbean\n", () ->
                assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(connection, "")));
    }

    @Test
    public void testAppMenuAndValidationBranches() {
        String simulatedMenu = "\nabc\n99\n1\n7\n11\n17\n23\n0\n";
        runWithSimulatedInput(simulatedMenu, () -> {
            WorldDatabaseConnectionApp app = new WorldDatabaseConnectionApp();
            assertDoesNotThrow(() -> app.disconnect());
            assertDoesNotThrow(() -> app.generateReport(connection, "localhost:3307", 0));
        });
    }
}