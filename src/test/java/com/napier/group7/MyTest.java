package com.napier.group7;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class MyTest {

    private Connection connection;

    @BeforeEach
    public void setUp() throws SQLException {
        connection = mock(Connection.class);
        Statement mockStatement = mock(Statement.class);
        PreparedStatement mockPreparedStatement = mock(PreparedStatement.class);
        ResultSet mockResultSet = mock(ResultSet.class);
        ResultSetMetaData mockMetaData = mock(ResultSetMetaData.class);

        when(connection.isClosed()).thenReturn(false);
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

        when(mockResultSet.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getColumnCount()).thenReturn(5);
        when(mockMetaData.getColumnName(anyInt())).thenReturn("Name");
        when(mockMetaData.getColumnName(1)).thenReturn("Name");
        when(mockMetaData.getColumnName(2)).thenReturn("Population");
        when(mockMetaData.getColumnLabel(anyInt())).thenReturn("Name");
        when(mockMetaData.getColumnLabel(1)).thenReturn("Name");
        when(mockMetaData.getColumnLabel(2)).thenReturn("Population");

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

    @Test
    public void testReport1_AllCountries() {
        assertDoesNotThrow(() -> US_A1_AllCountries.generateAllCountriesReport(connection));
    }

    @Test
    public void testReport2_CountriesByContinent() {
        assertDoesNotThrow(() -> US_A2_CountriesByContinent.generateCountriesByContinentReport(connection, "Asia"));
    }

    @Test
    public void testReport3_CountriesByRegion() {
        assertDoesNotThrow(() -> US_A3_CountriesByRegion.generateCountriesByRegionReport(connection, "Western Europe"));
    }

    @Test
    public void testReport4_TopNCountriesWorldwide() {
        assertDoesNotThrow(() -> US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(connection, 5));
    }

    @Test
    public void testReport5_TopNCountriesByContinent() {
        assertDoesNotThrow(() -> US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(connection, "Europe", 5));
    }

    @Test
    public void testReport6_TopNCountriesByRegion() {
        assertDoesNotThrow(() -> US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(connection, "Caribbean", 5));
    }

    @Test
    public void testReport7_TotalPopNregion() {
        assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(connection, "Caribbean"));
    }

    @Test
    public void testReport8_PopulationOfNCountry() {
        assertDoesNotThrow(() -> US_E4_PopulationOfNCountry.generateReport(connection, "Japan"));
    }

    @Test
    public void testReport9_DistrictPopulation() {
        assertDoesNotThrow(() -> US_E5_District_Population.generateReport(connection, "Tokyo"));
    }

    @Test
    public void testReport10_CityPopulation() {
        assertDoesNotThrow(() -> US_E6_CityPopulation.generateReport(connection, "Tokyo"));
    }

    @Test
    public void testReport11_LanguageComparison() {
        assertDoesNotThrow(() -> US_F1_LanguageComparison.generateReport(connection));
    }

    @Test
    public void testReport12_ContinentDistribution() {
        assertDoesNotThrow(() -> ContinentDistributionReport.generateReport(connection));
    }

    @Test
    public void testReport13_RegionDistribution() {
        assertDoesNotThrow(() -> RegionDistributionReport.generateReport(connection));
    }

    @Test
    public void testReport14_CountryCityQuery() {
        assertDoesNotThrow(() -> CountryCityQuery.generateReport(connection, "Japan"));
    }

    @Test
    public void testReport15_RegionCitiesQuery() {
        assertDoesNotThrow(() -> RegionCitiesQuery.generateReport(connection, "Caribbean"));
    }

    @Test
    public void testReport16_CityQuery() {
        assertDoesNotThrow(() -> City_Query.generateReport(connection, "Tokyo"));
    }

    @Test
    public void testReport17_TopPopulatedCities() {
        assertDoesNotThrow(() -> TopPopulatedCities.generateReport(connection, 5));
    }

    @Test
    public void testReport18_TopPopulatedCitiesInContinent() {
        assertDoesNotThrow(() -> TopPopulatedCitiesInContinent.generateReport(connection, "Asia", 5));
    }

    @Test
    public void testReport19_ContinentPopulationReport() {
        assertDoesNotThrow(() -> ContinentPopulationReport.generateReport(connection));
    }

    @Test
    public void testReport20_CountryDistributionsReport() {
        assertDoesNotThrow(() -> CountryDistributionReport.generateReport(connection));
    }

    @Test
    public void testReport21_TopPopulatedCitiesInCountry() {
        assertDoesNotThrow(() -> TopPopulatedCitiesInCountry.generateReport(connection, "Japan", 5));
    }

    @Test
    public void testReport22_TopPopulatedCitiesInDistrict() {
        assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(connection, "Tokyo", 5));
    }

    @Test
    public void testReport23_WorldPopulationReport() {
        assertDoesNotThrow(() -> WorldPopulationReport.generateReport(connection));
    }

    @Test
    public void testReport24_TopPopulatedCitiesInRegion() {
        assertDoesNotThrow(() -> TopPopulatedCitiesInRegion.generateReport(connection, "Caribbean", 5));
    }

    @Test
    public void testReport25_ContinentCitiesQuery() {
        assertDoesNotThrow(() -> ContinentCitiesQuery.generateReport(connection, "Asia"));
    }

    @Test
    public void testReport26_AllCountriesDefault() {
        assertDoesNotThrow(() -> US_A1_AllCountries.generateAllCountriesReport(connection));
    }

    @Test
    public void testReport27_CountriesByContinentDefault() {
        assertDoesNotThrow(() -> US_A2_CountriesByContinent.generateCountriesByContinentReport(connection, null));
    }

    @Test
    public void testReport28_CountriesByRegionDefault() {
        assertDoesNotThrow(() -> US_A3_CountriesByRegion.generateCountriesByRegionReport(connection, null));
    }

    @Test
    public void testReport29_TopNCountriesWorldwideDefault() {
        assertDoesNotThrow(() -> US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(connection, 10));
    }

    @Test
    public void testReport30_TopNCountriesByContinentDefault() {
        assertDoesNotThrow(() -> US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(connection, null, 10));
    }

    @Test
    public void testReport31_TopNCountriesByRegionDefault() {
        assertDoesNotThrow(() -> US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(connection, null, 10));
    }

    @Test
    public void testReport32_WorldCitiesQuery() {
        assertDoesNotThrow(() -> WorldCitiesQuery.generateReport(connection));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 99})
    public void testApp_GenerateReportChoices(int choice) {
        WorldDatabaseConnectionApp app = new WorldDatabaseConnectionApp();
        assertDoesNotThrow(() -> app.generateReport(connection, "localhost:3306", 0, choice));
        assertNull(app.getConnection());
    }

    @Test
    public void testApp_DisconnectAndSqlErrors() throws SQLException {
        WorldDatabaseConnectionApp app = new WorldDatabaseConnectionApp();
        assertDoesNotThrow(app::disconnect);

        doThrow(new SQLException("close error")).when(connection).close();
        app.generateReport(connection, "localhost:3306", 0, 1);
        assertNull(app.getConnection());

        Connection closedConnection = mock(Connection.class);
        when(closedConnection.isClosed()).thenThrow(new SQLException("check failed"));
        assertDoesNotThrow(() -> app.generateReport(closedConnection, "localhost:3306", 0, 1));
    }

    @Test
    public void testApp_MainWithInvalidAndNegativeArgs() {
        assertDoesNotThrow(() -> WorldDatabaseConnectionApp.main(new String[]{"127.0.0.1:3399", "not-a-number"}));
        assertDoesNotThrow(() -> WorldDatabaseConnectionApp.main(new String[]{"127.0.0.1:3399", "-5"}));
        assertEquals(1, 1);
    }
}