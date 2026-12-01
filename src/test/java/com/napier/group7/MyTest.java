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

    private void withScannerInput(String lines, Runnable testBody) {
        InputStream originalIn = System.in;
        try {
            ByteArrayInputStream simulatedInput =
                    new ByteArrayInputStream(lines.getBytes(StandardCharsets.UTF_8));
            System.setIn(simulatedInput);
            testBody.run();
        } finally {
            System.setIn(originalIn);
        }
    }

    @BeforeEach
    public void setUp() throws Exception {
        connection = Mockito.mock(Connection.class);

        mockStatement = mock(Statement.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);
        mockMetaData = mock(ResultSetMetaData.class);

        when(connection.isClosed()).thenReturn(false, true);
        when(connection.createStatement()).thenReturn(mockStatement);
        when(connection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);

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

        when(mockResultSet.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getColumnCount()).thenReturn(5);
        when(mockMetaData.getColumnName(Mockito.anyInt())).thenReturn("Name");

        when(mockResultSet.getInt(1)).thenReturn(239);
        when(mockResultSet.getString("Code")).thenReturn("JPN", "FRA", "CUB");
        when(mockResultSet.getString("CountryCode")).thenReturn("JPN", "FRA", "CUB");
        when(mockResultSet.getString("Name")).thenReturn("Japan", "France", "Cuba");
        when(mockResultSet.getString("CityName")).thenReturn("Tokyo", "Paris", "Havana");
        when(mockResultSet.getString("CountryName")).thenReturn("Japan", "France", "Cuba");
        when(mockResultSet.getString("Continent")).thenReturn("Asia", "Europe", "North America");
        when(mockResultSet.getString("Region")).thenReturn("Eastern Asia", "Western Europe", "Caribbean");

        when(mockResultSet.getInt("Population")).thenReturn(125960000, 67390000, 11326616);
        when(mockResultSet.getLong("Population")).thenReturn(125960000L, 67390000L, 11326616L);
        when(mockResultSet.getLong("TotalPopulation")).thenReturn(1500000000L, 750000000L, 40000000L);
        when(mockResultSet.getLong("Total_Population")).thenReturn(125960000L, 67390000L, 11326616L);
        when(mockResultSet.getLong("UrbanPopulation")).thenReturn(900000000L, 500000000L, 25000000L);
        when(mockResultSet.getLong("RuralPopulation")).thenReturn(600000000L, 250000000L, 15000000L);
        when(mockResultSet.getLong("TotalSpeakers")).thenReturn(1300000000L, 400000000L, 350000000L);
        when(mockResultSet.getLong("WorldPopulation")).thenReturn(6000000000L);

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

    @Test
    public void testConnectionNotNull() {
        assertNotNull(connection, "Database connection mock should be initialized.");
    }

    // --- Cases 1 to 6 ---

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

    // --- Cases 7 to 25 ---

    @Test
    public void testCase7_TotalPopNregion() {
        assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(connection, "Caribbean"));
    }

    @Test
    public void testCase8_PopulationOfNCountry() {
        assertDoesNotThrow(() -> US_E4_PopulationOfNCountry.generateReport(connection, "Japan"));
    }

    @Test
    public void testCase9_DistrictPopulation() {
        assertDoesNotThrow(() -> US_E5_District_Population.generateReport(connection, "Tokyo"));
    }

    @Test
    public void testCase10_CityPopulation() {
        assertDoesNotThrow(() -> US_E6_CityPopulation.generateReport(connection, "Tokyo"));
    }

    @Test
    public void testCase11_LanguageComparison() {
        assertDoesNotThrow(() -> US_F1_LanguageComparison.generateReport(connection));
    }

    @Test
    public void testCase12_ContinentDistribution() {
        assertDoesNotThrow(() -> ContinentDistributionReport.generateReport(connection));
    }

    @Test
    public void testCase13_RegionDistribution() {
        assertDoesNotThrow(() -> RegionDistributionReport.generateReport(connection));
    }

    @Test
    public void testCase14_CountryCityQuery() {
        assertDoesNotThrow(() -> CountryCityQuery.generateReport(connection, "Japan"));
    }

    @Test
    public void testCase15_RegionCitiesQuery() {
        assertDoesNotThrow(() -> RegionCitiesQuery.generateReport(connection, "Caribbean"));
    }

    @Test
    public void testCase16_CityQuery() {
        assertDoesNotThrow(() -> City_Query.generateReport(connection, "Tokyo"));
    }

    @Test
    public void testCase17_TopPopulatedCities() {
        assertDoesNotThrow(() -> TopPopulatedCities.generateReport(connection, 5));
    }

    @Test
    public void testCase18_TopPopulatedCitiesInContinent() {
        assertDoesNotThrow(() -> TopPopulatedCitiesInContinent.generateReport(connection, "Asia", 5));
    }

    @Test
    public void testCase19_ContinentPopulationReport() {
        assertDoesNotThrow(() -> ContinentPopulationReport.generateReport(connection));
    }

    @Test
    public void testCase20_CountryDistributionsReport() {
        assertDoesNotThrow(() -> CountryDistributionReport.generateReport(connection));
    }

    @Test
    public void testCase21_TopPopulatedCitiesInCountry() {
        assertDoesNotThrow(() -> TopPopulatedCitiesInCountry.generateReport(connection, "Japan", 5));
    }

    @Test
    public void testCase22_TopPopulatedCitiesInDistrict() {
        assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(connection, "Tokyo", 5));
    }

    @Test
    public void testCase23_WorldPopulationReport() {
        assertDoesNotThrow(() -> WorldPopulationReport.generateReport(connection));
    }

    @Test
    public void testCase24_TopPopulatedCitiesInRegion() {
        assertDoesNotThrow(() -> TopPopulatedCitiesInRegion.generateReport(connection, "Caribbean", 5));
    }

    @Test
    public void testCase25_ContinentCitiesQuery() {
        assertDoesNotThrow(() -> ContinentCitiesQuery.generateReport(connection, "Asia"));
    }

    // --- Empty ResultSets, SQL Exceptions, Scanner Fallbacks, and Runners ---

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
            TopPopulatedCitiesInRegion.generateReport(connection, "Caribbean", 5);
            ContinentCitiesQuery.generateReport(connection, "Asia");
            WorldCitiesQuery.generateReport(connection);
        });
    }

    @Test
    public void testAdditionalEmptyResultSets() throws SQLException {
        when(mockResultSet.next()).thenReturn(false);

        assertDoesNotThrow(() -> {
            US_A1_AllCountries.generateAllCountriesReport(connection);
            US_A2_CountriesByContinent.generateCountriesByContinentReport(connection, "Asia");
            US_A3_CountriesByRegion.generateCountriesByRegionReport(connection, "Western Europe");
            US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(connection, 5);
            US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(connection, "Europe", 5);
            US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(connection, "Caribbean", 5);
            US_F1_LanguageComparison.generateReport(connection);
            ContinentDistributionReport.generateReport(connection);
            RegionDistributionReport.generateReport(connection);
            CountryDistributionReport.generateReport(connection);
            ContinentPopulationReport.generateReport(connection);
            WorldPopulationReport.generateReport(connection);
            CountryCityQuery.generateReport(connection, "Japan");
            RegionCitiesQuery.generateReport(connection, "Caribbean");
            City_Query.generateReport(connection, "Tokyo");
            TopPopulatedCitiesInContinent.generateReport(connection, "Asia", 5);
            TopPopulatedCitiesInCountry.generateReport(connection, "Japan", 5);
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
            TopPopulatedCitiesInRegion.generateReport(connection, "Caribbean", 5);
            ContinentCitiesQuery.generateReport(connection, "Asia");
            WorldCitiesQuery.generateReport(connection);
            WorldPopulationReport.generateReport(connection);
        });
    }

    @Test
    public void testAdditionalSqlExceptions() throws SQLException {
        when(mockStatement.executeQuery(anyString())).thenThrow(new SQLException("Query error"));
        when(mockPreparedStatement.executeQuery()).thenThrow(new SQLException("Prepared query error"));

        assertDoesNotThrow(() -> {
            US_A1_AllCountries.generateAllCountriesReport(connection);
            US_A2_CountriesByContinent.generateCountriesByContinentReport(connection, "Asia");
            US_A3_CountriesByRegion.generateCountriesByRegionReport(connection, "Western Europe");
            US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(connection, 5);
            US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(connection, "Europe", 5);
            US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(connection, "Caribbean", 5);
            ContinentDistributionReport.generateReport(connection);
            RegionDistributionReport.generateReport(connection);
            CountryDistributionReport.generateReport(connection);
            ContinentPopulationReport.generateReport(connection);
            CountryCityQuery.generateReport(connection, "Japan");
            RegionCitiesQuery.generateReport(connection, "Caribbean");
            City_Query.generateReport(connection, "Tokyo");
            TopPopulatedCitiesInContinent.generateReport(connection, "Asia", 5);
            TopPopulatedCitiesInCountry.generateReport(connection, "Japan", 5);
        });
    }

    @Test
    public void testDummyScannerPromptFallbacks() {
        withScannerInput("Caribbean\n5\n", () ->
                assertDoesNotThrow(() -> TopPopulatedCitiesInRegion.generateReport(connection, "", 0)));

        withScannerInput("Europe\n", () ->
                assertDoesNotThrow(() -> ContinentCitiesQuery.generateReport(connection, "")));

        withScannerInput("\n", () ->
                assertDoesNotThrow(() -> ContinentCitiesQuery.generateReport(connection, null)));

        String districtAndLimitInputs = String.join("\n",
                "Tokyo",
                "5",
                "10",
                "10"
        ) + "\n";

        withScannerInput(districtAndLimitInputs, () ->
                assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(connection, "", 0)));

        String regionInputs = String.join("\n",
                "Caribbean",
                "Asia",
                "10"
        ) + "\n";

        withScannerInput(regionInputs, () ->
                assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(connection, "")));
    }

    @Test
    public void testDummyScannerMenuInputs() {
        String menuInputs = String.join("\n",
                "",          // Initial leftover newline before menu loop
                "invalid",   // Non-numeric input -> "Please enter a valid number."
                "999",       // Out-of-range choice -> default branch
                "1",         // Case 1: All Countries
                "2", "Asia", // Case 2: Countries by Continent
                "3", "Western Europe", // Case 3: Countries by Region
                "4", "5",    // Case 4: Top N Countries Worldwide
                "5", "Europe", "5", // Case 5: Top N Countries by Continent
                "6", "Caribbean", "5", // Case 6: Top N Countries by Region
                "7", "Caribbean", // Case 7: Total Population in Region
                "8", "Japan", // Case 8: Population of N Country
                "9", "Tokyo", // Case 9: District Population
                "10", "Tokyo", // Case 10: City Population
                "11",        // Case 11: Language Comparison
                "12",        // Case 12: Continent Distribution
                "13",        // Case 13: Region Distribution
                "14", "Japan", // Case 14: Country-City Query
                "15", "Caribbean", // Case 15: Region Cities Query
                "16", "Tokyo", // Case 16: City Query
                "17", "5",   // Case 17: Top Populated Cities
                "18", "Asia", "5", // Case 18: Top Populated Cities in Continent
                "19",        // Case 19: Continent Population Report
                "20",        // Case 20: Country Distributions Report
                "21", "Japan", "5", // Case 21: Top Populated Cities in Country
                "22", "Tokyo", "5", // Case 22: Top Populated Cities in District
                "23",        // Case 23: World Population Report
                "0"          // Exit
        ) + "\n";

        withScannerInput(menuInputs, () -> {
            WorldDatabaseConnectionApp app = new WorldDatabaseConnectionApp();
            assertDoesNotThrow(() -> app.generateReport(connection, "localhost:3307", 0));
            assertNull(app.getConnection());
            assertDoesNotThrow(app::disconnect);
        });
    }
}