package com.napier.group7;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

public class MyTest {

    private Connection connection;

    @BeforeEach
    public void setUp() throws SQLException {
        connection = createPopulatedConnection(2, false);
    }

    private Connection createPopulatedConnection(int rowCount, boolean nullCapital) throws SQLException {
        Connection con = mock(Connection.class);
        Statement mockStatement = mock(Statement.class);
        PreparedStatement mockPreparedStatement = mock(PreparedStatement.class);
        ResultSet mockResultSet = mock(ResultSet.class);
        ResultSetMetaData mockMetaData = mock(ResultSetMetaData.class);

        when(con.isClosed()).thenReturn(false);
        when(con.createStatement()).thenReturn(mockStatement);
        when(con.prepareStatement(anyString())).thenReturn(mockPreparedStatement);

        AtomicInteger rowCounter = new AtomicInteger(0);
        when(mockStatement.executeQuery(anyString())).thenAnswer(inv -> {
            rowCounter.set(0);
            return mockResultSet;
        });
        when(mockPreparedStatement.executeQuery()).thenAnswer(inv -> {
            rowCounter.set(0);
            return mockResultSet;
        });
        when(mockResultSet.next()).thenAnswer(inv -> rowCounter.getAndIncrement() < rowCount);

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

        if (nullCapital) {
            when(mockResultSet.getString("Capital")).thenReturn(null);
        } else {
            when(mockResultSet.getString("Capital")).thenReturn("Tokyo", "Paris", "Havana");
        }
        when(mockResultSet.getString("Country")).thenReturn("Japan", "France", "Cuba");
        when(mockResultSet.getString("District")).thenReturn("Tokyo", "Île-de-France", "La Habana");
        when(mockResultSet.getString("Language")).thenReturn("Japanese", "French", "Spanish");
        when(mockResultSet.getDouble("Percentage")).thenReturn(99.0, 92.0, 100.0);
        when(mockResultSet.getDouble("UrbanPercentage")).thenReturn(60.0, 66.67, 62.5);
        when(mockResultSet.getDouble("RuralPercentage")).thenReturn(40.0, 33.33, 37.5);
        when(mockResultSet.getDouble("WorldPercentage")).thenReturn(21.67, 6.67, 5.83);

        return con;
    }

    private Connection createFailingQueryConnection() throws SQLException {
        Connection con = mock(Connection.class);
        Statement mockStatement = mock(Statement.class);
        PreparedStatement mockPreparedStatement = mock(PreparedStatement.class);

        when(con.isClosed()).thenReturn(false);
        when(con.createStatement()).thenReturn(mockStatement);
        when(con.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockStatement.executeQuery(anyString())).thenThrow(new SQLException("statement failed"));
        when(mockPreparedStatement.executeQuery()).thenThrow(new SQLException("prepared query failed"));
        return con;
    }

    private Connection createCloseFailingConnection() throws SQLException {
        Connection con = createPopulatedConnection(1, false);
        doThrow(new SQLException("close failed")).when(con).close();
        return con;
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

    @Test
    public void testProvidedReports_DefaultsAndNonPositiveLimits() throws SQLException {
        assertDoesNotThrow(() -> City_Query.generateReport(createPopulatedConnection(1, false), null));
        assertDoesNotThrow(() -> City_Query.generateReport(createPopulatedConnection(1, false), "  California  "));

        assertDoesNotThrow(() -> ContinentCitiesQuery.generateReport(createPopulatedConnection(1, false), ""));
        assertDoesNotThrow(() -> ContinentCitiesQuery.generateReport(createPopulatedConnection(1, false), "  Europe  "));

        assertDoesNotThrow(() -> CountryCityQuery.generateReport(createPopulatedConnection(1, false), null));
        assertDoesNotThrow(() -> CountryCityQuery.generateReport(createPopulatedConnection(1, false), "  GBR  "));

        assertDoesNotThrow(() -> RegionCitiesQuery.generateReport(createPopulatedConnection(1, false), "   "));
        assertDoesNotThrow(() -> RegionCitiesQuery.generateReport(createPopulatedConnection(1, false), "  Southeast Asia  "));

        assertDoesNotThrow(() -> TopPopulatedCities.generateReport(createPopulatedConnection(1, false), 0));
        assertDoesNotThrow(() -> TopPopulatedCities.generateReport(createPopulatedConnection(1, false), -3));

        assertDoesNotThrow(() -> TopPopulatedCitiesInContinent.generateReport(createPopulatedConnection(1, false), null, 0));
        assertDoesNotThrow(() -> TopPopulatedCitiesInContinent.generateReport(createPopulatedConnection(1, false), "  Asia  ", -1));

        assertDoesNotThrow(() -> TopPopulatedCitiesInCountry.generateReport(createPopulatedConnection(1, false), null, 0));
        assertDoesNotThrow(() -> TopPopulatedCitiesInCountry.generateReport(createPopulatedConnection(1, false), "  Japan  ", -2));

        assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(createPopulatedConnection(1, false), "", 0));
        assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(createPopulatedConnection(1, false), "  California  ", -1));

        assertDoesNotThrow(() -> TopPopulatedCitiesInRegion.generateReport(createPopulatedConnection(1, false), null, 0));
        assertDoesNotThrow(() -> TopPopulatedCitiesInRegion.generateReport(createPopulatedConnection(1, false), "  Southeast Asia  ", -1));

        assertDoesNotThrow(() -> US_E4_PopulationOfNCountry.generateReport(createPopulatedConnection(1, false), null));
        assertDoesNotThrow(() -> US_E4_PopulationOfNCountry.generateReport(createPopulatedConnection(1, false), "  Japan  "));

        assertDoesNotThrow(() -> US_E5_District_Population.generateReport(createPopulatedConnection(1, false), ""));
        assertDoesNotThrow(() -> US_E5_District_Population.generateReport(createPopulatedConnection(1, false), "  Tokyo  "));

        assertDoesNotThrow(() -> US_E6_CityPopulation.generateReport(createPopulatedConnection(1, false), null));
        assertDoesNotThrow(() -> US_E6_CityPopulation.generateReport(createPopulatedConnection(1, false), "  London  "));
        assertDoesNotThrow(() -> US_E6_CityPopulation.generateReport(createPopulatedConnection(2, false), "Springfield"));
    }

    @Test
    public void testCountryReports_NullInputsAndNullCapitals() throws SQLException {
        assertDoesNotThrow(() -> US_A1_AllCountries.generateAllCountriesReport(createPopulatedConnection(1, true)));

        assertDoesNotThrow(() -> US_A2_CountriesByContinent.generateCountriesByContinentReport(null, "Asia"));
        assertDoesNotThrow(() -> US_A2_CountriesByContinent.generateCountriesByContinentReport(connection, "   "));
        assertDoesNotThrow(() -> US_A2_CountriesByContinent.generateCountriesByContinentReport(createPopulatedConnection(1, true), "Asia"));
        assertDoesNotThrow(() -> US_A2_CountriesByContinent.generateCountriesByContinentReport(createPopulatedConnection(0, false), "Antarctica"));

        assertDoesNotThrow(() -> US_A3_CountriesByRegion.generateCountriesByRegionReport(null, "Caribbean"));
        assertDoesNotThrow(() -> US_A3_CountriesByRegion.generateCountriesByRegionReport(connection, "   "));
        assertDoesNotThrow(() -> US_A3_CountriesByRegion.generateCountriesByRegionReport(createPopulatedConnection(1, true), "  Caribbean  "));
        assertDoesNotThrow(() -> US_A3_CountriesByRegion.generateCountriesByRegionReport(createPopulatedConnection(0, false), "UnknownRegion"));

        assertDoesNotThrow(() -> US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(null, 5));
        assertDoesNotThrow(() -> US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(connection, 0));
        assertDoesNotThrow(() -> US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(createPopulatedConnection(1, true), 5));

        assertDoesNotThrow(() -> US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(null, "Europe", 5));
        assertDoesNotThrow(() -> US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(connection, "", 5));
        assertDoesNotThrow(() -> US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(connection, "Europe", 0));
        assertDoesNotThrow(() -> US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(createPopulatedConnection(1, true), "  Europe  ", 5));
        assertDoesNotThrow(() -> US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(createPopulatedConnection(0, false), "Antarctica", 5));

        assertDoesNotThrow(() -> US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(null, "Caribbean", 5));
        assertDoesNotThrow(() -> US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(connection, "", 5));
        assertDoesNotThrow(() -> US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(connection, "Caribbean", -1));
        assertDoesNotThrow(() -> US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(createPopulatedConnection(1, true), "  Caribbean  ", 5));
        assertDoesNotThrow(() -> US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(createPopulatedConnection(0, false), "UnknownRegion", 5));
    }

    @Test
    public void testProvidedReports_EmptyResultSets() throws SQLException {
        assertDoesNotThrow(() -> City_Query.generateReport(createPopulatedConnection(0, false), "UnknownDistrict"));
        assertDoesNotThrow(() -> ContinentCitiesQuery.generateReport(createPopulatedConnection(0, false), "Antarctica"));
        assertDoesNotThrow(() -> ContinentDistributionReport.generateReport(createPopulatedConnection(0, false)));
        assertDoesNotThrow(() -> ContinentPopulationReport.generateReport(createPopulatedConnection(0, false)));
        assertDoesNotThrow(() -> CountryCityQuery.generateReport(createPopulatedConnection(0, false), "Atlantis"));
        assertDoesNotThrow(() -> CountryDistributionReport.generateReport(createPopulatedConnection(0, false)));
        assertDoesNotThrow(() -> RegionCitiesQuery.generateReport(createPopulatedConnection(0, false), "UnknownRegion"));
        assertDoesNotThrow(() -> RegionDistributionReport.generateReport(createPopulatedConnection(0, false)));
        assertDoesNotThrow(() -> TopPopulatedCities.generateReport(createPopulatedConnection(0, false), 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInContinent.generateReport(createPopulatedConnection(0, false), "Asia", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInCountry.generateReport(createPopulatedConnection(0, false), "Atlantis", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(createPopulatedConnection(0, false), "UnknownDistrict", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInRegion.generateReport(createPopulatedConnection(0, false), "UnknownRegion", 5));
        assertDoesNotThrow(() -> US_E4_PopulationOfNCountry.generateReport(createPopulatedConnection(0, false), "Atlantis"));
        assertDoesNotThrow(() -> US_E5_District_Population.generateReport(createPopulatedConnection(0, false), "UnknownDistrict"));
        assertDoesNotThrow(() -> US_E6_CityPopulation.generateReport(createPopulatedConnection(0, false), "AtlantisCity"));
        assertDoesNotThrow(() -> US_F1_LanguageComparison.generateReport(createPopulatedConnection(0, false)));
        assertDoesNotThrow(() -> WorldCitiesQuery.generateReport(createPopulatedConnection(0, false)));
        assertDoesNotThrow(() -> WorldPopulationReport.generateReport(createPopulatedConnection(0, false)));
    }

    @Test
    public void testProvidedReports_SqlExceptionsOnQueryAndClose() throws SQLException {
        assertDoesNotThrow(() -> City_Query.generateReport(createFailingQueryConnection(), "Tokyo"));
        assertDoesNotThrow(() -> ContinentCitiesQuery.generateReport(createFailingQueryConnection(), "Asia"));
        assertDoesNotThrow(() -> ContinentDistributionReport.generateReport(createFailingQueryConnection()));
        assertDoesNotThrow(() -> ContinentPopulationReport.generateReport(createFailingQueryConnection()));
        assertDoesNotThrow(() -> CountryCityQuery.generateReport(createFailingQueryConnection(), "Japan"));
        assertDoesNotThrow(() -> CountryDistributionReport.generateReport(createFailingQueryConnection()));
        assertDoesNotThrow(() -> RegionCitiesQuery.generateReport(createFailingQueryConnection(), "Caribbean"));
        assertDoesNotThrow(() -> RegionDistributionReport.generateReport(createFailingQueryConnection()));
        assertDoesNotThrow(() -> TopPopulatedCities.generateReport(createFailingQueryConnection(), 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInContinent.generateReport(createFailingQueryConnection(), "Asia", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInCountry.generateReport(createFailingQueryConnection(), "Japan", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(createFailingQueryConnection(), "Tokyo", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInRegion.generateReport(createFailingQueryConnection(), "Caribbean", 5));
        assertDoesNotThrow(() -> US_A1_AllCountries.generateAllCountriesReport(createFailingQueryConnection()));
        assertDoesNotThrow(() -> US_A2_CountriesByContinent.generateCountriesByContinentReport(createFailingQueryConnection(), "Asia"));
        assertDoesNotThrow(() -> US_A3_CountriesByRegion.generateCountriesByRegionReport(createFailingQueryConnection(), "Caribbean"));
        assertDoesNotThrow(() -> US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(createFailingQueryConnection(), 5));
        assertDoesNotThrow(() -> US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(createFailingQueryConnection(), "Europe", 5));
        assertDoesNotThrow(() -> US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(createFailingQueryConnection(), "Caribbean", 5));
        assertThrows(SQLException.class, () -> US_E4_PopulationOfNCountry.generateReport(createFailingQueryConnection(), "Japan"));
        assertDoesNotThrow(() -> US_E5_District_Population.generateReport(createFailingQueryConnection(), "Tokyo"));
        assertDoesNotThrow(() -> US_E6_CityPopulation.generateReport(createFailingQueryConnection(), "Tokyo"));
        assertDoesNotThrow(() -> US_F1_LanguageComparison.generateReport(createFailingQueryConnection()));
        assertDoesNotThrow(() -> WorldCitiesQuery.generateReport(createFailingQueryConnection()));
        assertDoesNotThrow(() -> WorldPopulationReport.generateReport(createFailingQueryConnection()));

        assertDoesNotThrow(() -> City_Query.generateReport(createCloseFailingConnection(), "Tokyo"));
        assertDoesNotThrow(() -> ContinentDistributionReport.generateReport(createCloseFailingConnection()));
        assertDoesNotThrow(() -> ContinentPopulationReport.generateReport(createCloseFailingConnection()));
        assertDoesNotThrow(() -> CountryDistributionReport.generateReport(createCloseFailingConnection()));
        assertDoesNotThrow(() -> RegionDistributionReport.generateReport(createCloseFailingConnection()));
        assertDoesNotThrow(() -> TopPopulatedCitiesInCountry.generateReport(createCloseFailingConnection(), "Japan", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(createCloseFailingConnection(), "Tokyo", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInRegion.generateReport(createCloseFailingConnection(), "Caribbean", 5));
        assertThrows(SQLException.class, () -> US_E4_PopulationOfNCountry.generateReport(createCloseFailingConnection(), "Japan"));
        assertDoesNotThrow(() -> US_E5_District_Population.generateReport(createCloseFailingConnection(), "Tokyo"));
        assertDoesNotThrow(() -> US_E6_CityPopulation.generateReport(createCloseFailingConnection(), "Tokyo"));
        assertDoesNotThrow(() -> US_F1_LanguageComparison.generateReport(createCloseFailingConnection()));
        assertDoesNotThrow(() -> WorldCitiesQuery.generateReport(createCloseFailingConnection()));
        assertDoesNotThrow(() -> WorldPopulationReport.generateReport(createCloseFailingConnection()));
    }

    @Test
    public void testDriverManagerFallback_WhenConnectionIsNullOrClosed() throws SQLException {
        Connection fallbackCon = createPopulatedConnection(1, false);
        try (MockedStatic<DriverManager> driverManager = mockStatic(DriverManager.class)) {
            driverManager.when(() -> DriverManager.getConnection(anyString(), anyString(), anyString()))
                    .thenReturn(fallbackCon);

            assertDoesNotThrow(() -> City_Query.generateReport(null, "Tokyo"));
            assertDoesNotThrow(() -> ContinentCitiesQuery.generateReport(null, "Asia"));
            assertDoesNotThrow(() -> ContinentDistributionReport.generateReport(null));
            assertDoesNotThrow(() -> ContinentPopulationReport.generateReport(null));
            assertDoesNotThrow(() -> CountryCityQuery.generateReport(null, "Japan"));
            assertDoesNotThrow(() -> CountryDistributionReport.generateReport(null));
            assertDoesNotThrow(() -> RegionCitiesQuery.generateReport(null, "Caribbean"));
            assertDoesNotThrow(() -> RegionDistributionReport.generateReport(null));
            assertDoesNotThrow(() -> TopPopulatedCities.generateReport(null, 5));
            assertDoesNotThrow(() -> TopPopulatedCitiesInContinent.generateReport(null, "Asia", 5));
            assertDoesNotThrow(() -> TopPopulatedCitiesInCountry.generateReport(null, "Japan", 5));
            assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(null, "Tokyo", 5));
            assertDoesNotThrow(() -> TopPopulatedCitiesInRegion.generateReport(null, "Caribbean", 5));
            assertDoesNotThrow(() -> US_E4_PopulationOfNCountry.generateReport(null, "Japan"));
            assertDoesNotThrow(() -> US_E5_District_Population.generateReport(null, "Tokyo"));
            assertDoesNotThrow(() -> US_E6_CityPopulation.generateReport(null, "Tokyo"));
            assertDoesNotThrow(() -> US_F1_LanguageComparison.generateReport(null));
            assertDoesNotThrow(() -> WorldCitiesQuery.generateReport(null));
            assertDoesNotThrow(() -> WorldPopulationReport.generateReport(null));
        }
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
        assertNull(app.getConnection());

        doThrow(new SQLException("close error")).when(connection).close();
        app.generateReport(connection, "localhost:3306", 0, 1);
        assertSame(connection, app.getConnection());

        Connection closedConnection = mock(Connection.class);
        when(closedConnection.isClosed()).thenThrow(new SQLException("check failed"));
        assertDoesNotThrow(() -> app.generateReport(closedConnection, "localhost:3306", 0, 1));

        Connection fallbackCon = createPopulatedConnection(1, false);
        try (MockedStatic<DriverManager> driverManager = mockStatic(DriverManager.class)) {
            driverManager.when(() -> DriverManager.getConnection(anyString()))
                    .thenReturn(fallbackCon);
            WorldDatabaseConnectionApp connectedApp = new WorldDatabaseConnectionApp();
            assertDoesNotThrow(() -> connectedApp.generateReport(null, "", 1, 1));
            assertNull(connectedApp.getConnection());
        }

        WorldDatabaseConnectionApp failedConnectApp = new WorldDatabaseConnectionApp();
        assertDoesNotThrow(() -> failedConnectApp.generateReport(null, "127.0.0.1:3399", 0, 1));
        assertNull(failedConnectApp.getConnection());
    }

    @Test
    public void testApp_MainVariants() {
        assertDoesNotThrow(() -> WorldDatabaseConnectionApp.main(new String[]{}));
        assertDoesNotThrow(() -> WorldDatabaseConnectionApp.main(new String[]{"127.0.0.1:3399", "not-a-number"}));
        assertDoesNotThrow(() -> WorldDatabaseConnectionApp.main(new String[]{"127.0.0.1:3399", "-5"}));
        assertDoesNotThrow(() -> WorldDatabaseConnectionApp.main(new String[]{"127.0.0.1:3399", "0"}));
    }

    // --- Cases 24 to 26: Capital city reports (US-C1 to US-C3) ---

    @Test
    public void testCase24_AllCapitalCities() {
        assertDoesNotThrow(() -> US_C1_AllCapitalCities.generateAllCapitalCitiesReport(connection));
    }

    @Test
    public void testCase25_CapitalCitiesByContinent() {
        assertDoesNotThrow(() -> US_C2_CapitalCitiesByContinent.generateCapitalCitiesByContinentReport(connection, "Asia"));
    }

    @Test
    public void testCase26_CapitalCitiesByRegion() {
        assertDoesNotThrow(() -> US_C3_CapitalCitiesByRegion.generateCapitalCitiesByRegionReport(connection, "Caribbean"));
    }

    // --- Cases 27 to 29: Top N capital city reports (US-C4 to US-C6) ---

    @Test
    public void testCase27_TopNCapitalCitiesWorldwide() {
        assertDoesNotThrow(() -> US_C4_TopNCapitalCitiesWorldwide.generateTopNCapitalCitiesWorldwide(connection, 5));
    }

    @Test
    public void testCase28_TopNCapitalCitiesByContinent() {
        assertDoesNotThrow(() -> US_C5_TopNCapitalCitiesByContinent.generateTopNCapitalCitiesByContinentReport(connection, "Europe", 5));
    }

    @Test
    public void testCase29_TopNCapitalCitiesByRegion() {
        assertDoesNotThrow(() -> US_C6_TopNCapitalCitiesByRegion.generateTopNCapitalCitiesByRegionReport(connection, "Caribbean", 5));
    }
}