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
import static org.mockito.ArgumentMatchers.any;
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
        when(mockMetaData.getColumnCount()).thenReturn(6);
        when(mockMetaData.getColumnName(anyInt())).thenReturn("Name");
        when(mockMetaData.getColumnName(1)).thenReturn("Code");
        when(mockMetaData.getColumnName(2)).thenReturn("Name");
        when(mockMetaData.getColumnName(3)).thenReturn("Population");
        when(mockMetaData.getColumnLabel(anyInt())).thenReturn("Name");
        when(mockMetaData.getColumnLabel(1)).thenReturn("Code");
        when(mockMetaData.getColumnLabel(2)).thenReturn("Name");
        when(mockMetaData.getColumnLabel(3)).thenReturn("Population");

        when(mockResultSet.getInt(anyInt())).thenReturn(239);
        when(mockResultSet.getLong(anyInt())).thenReturn(125960000L);
        when(mockResultSet.getDouble(anyInt())).thenReturn(60.0);

        String[] codes = {"JPN", "FRA", "CUB"};
        String[] names = {"Japan", "France", "Cuba"};
        String[] cities = {"Tokyo", "Paris", "Havana"};
        String[] continents = {"Asia", "Europe", "North America"};
        String[] regions = {"Eastern Asia", "Western Europe", "Caribbean"};
        String[] districts = {"Tokyo", "Île-de-France", "La Habana"};
        String[] languages = {"Japanese", "French", "Spanish"};
        int[] intPops = {125960000, 67390000, 11326616};
        long[] longPops = {125960000L, 67390000L, 11326616L};
        long[] totalPops = {1500000000L, 750000000L, 40000000L};
        long[] urbanPops = {900000000L, 500000000L, 25000000L};
        long[] ruralPops = {600000000L, 250000000L, 15000000L};
        long[] speakers = {1300000000L, 400000000L, 350000000L};
        double[] percentages = {99.0, 92.0, 100.0};
        double[] urbanPct = {60.0, 66.67, 62.5};
        double[] ruralPct = {40.0, 33.33, 37.5};
        double[] worldPct = {21.67, 6.67, 5.83};

        when(mockResultSet.getString("Code")).thenAnswer(inv -> codes[Math.max(0, rowCounter.get() - 1) % codes.length]);
        when(mockResultSet.getString("CountryCode")).thenAnswer(inv -> codes[Math.max(0, rowCounter.get() - 1) % codes.length]);
        when(mockResultSet.getString("Name")).thenAnswer(inv -> names[Math.max(0, rowCounter.get() - 1) % names.length]);
        when(mockResultSet.getString("CityName")).thenAnswer(inv -> cities[Math.max(0, rowCounter.get() - 1) % cities.length]);
        when(mockResultSet.getString("CountryName")).thenAnswer(inv -> names[Math.max(0, rowCounter.get() - 1) % names.length]);
        when(mockResultSet.getString("Country")).thenAnswer(inv -> names[Math.max(0, rowCounter.get() - 1) % names.length]);
        when(mockResultSet.getString("Continent")).thenAnswer(inv -> continents[Math.max(0, rowCounter.get() - 1) % continents.length]);
        when(mockResultSet.getString("Region")).thenAnswer(inv -> regions[Math.max(0, rowCounter.get() - 1) % regions.length]);
        when(mockResultSet.getString("District")).thenAnswer(inv -> districts[Math.max(0, rowCounter.get() - 1) % districts.length]);
        when(mockResultSet.getString("Language")).thenAnswer(inv -> languages[Math.max(0, rowCounter.get() - 1) % languages.length]);

        if (nullCapital) {
            when(mockResultSet.getString("Capital")).thenReturn(null);
        } else {
            when(mockResultSet.getString("Capital")).thenAnswer(inv -> cities[Math.max(0, rowCounter.get() - 1) % cities.length]);
        }

        when(mockResultSet.getInt("Population")).thenAnswer(inv -> intPops[Math.max(0, rowCounter.get() - 1) % intPops.length]);
        when(mockResultSet.getLong("Population")).thenAnswer(inv -> longPops[Math.max(0, rowCounter.get() - 1) % longPops.length]);
        when(mockResultSet.getLong("TotalPopulation")).thenAnswer(inv -> totalPops[Math.max(0, rowCounter.get() - 1) % totalPops.length]);
        when(mockResultSet.getLong("Total_Population")).thenAnswer(inv -> longPops[Math.max(0, rowCounter.get() - 1) % longPops.length]);
        when(mockResultSet.getLong("UrbanPopulation")).thenAnswer(inv -> urbanPops[Math.max(0, rowCounter.get() - 1) % urbanPops.length]);
        when(mockResultSet.getLong("RuralPopulation")).thenAnswer(inv -> ruralPops[Math.max(0, rowCounter.get() - 1) % ruralPops.length]);
        when(mockResultSet.getLong("TotalSpeakers")).thenAnswer(inv -> speakers[Math.max(0, rowCounter.get() - 1) % speakers.length]);
        when(mockResultSet.getLong("WorldPopulation")).thenReturn(6000000000L);

        when(mockResultSet.getDouble("Percentage")).thenAnswer(inv -> percentages[Math.max(0, rowCounter.get() - 1) % percentages.length]);
        when(mockResultSet.getDouble("UrbanPercentage")).thenAnswer(inv -> urbanPct[Math.max(0, rowCounter.get() - 1) % urbanPct.length]);
        when(mockResultSet.getDouble("RuralPercentage")).thenAnswer(inv -> ruralPct[Math.max(0, rowCounter.get() - 1) % ruralPct.length]);
        when(mockResultSet.getDouble("WorldPercentage")).thenAnswer(inv -> worldPct[Math.max(0, rowCounter.get() - 1) % worldPct.length]);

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
    public void testReport7_TotalPopNregion() throws SQLException {
        assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(connection, "Caribbean"));
        assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(createPopulatedConnection(1, false), null));
        assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(createPopulatedConnection(1, false), "   "));
        assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(createPopulatedConnection(1, false), "  Caribbean  "));
        assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(createPopulatedConnection(0, false), "UnknownRegion"));
        assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(createFailingQueryConnection(), "Caribbean"));
        assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(createCloseFailingConnection(), "Caribbean"));
    }

    @Test
    public void testUS_E3_PreparedStatementQueryFailure() throws SQLException {
        Connection con = mock(Connection.class);
        Statement stmt = mock(Statement.class);
        PreparedStatement pstmt = mock(PreparedStatement.class);
        ResultSet regionRs = mock(ResultSet.class);

        when(con.isClosed()).thenReturn(false);
        when(con.createStatement()).thenReturn(stmt);
        when(stmt.executeQuery(anyString())).thenReturn(regionRs);
        when(regionRs.next()).thenReturn(false);

        when(con.prepareStatement(anyString())).thenReturn(pstmt);
        when(pstmt.executeQuery()).thenThrow(new SQLException("prepared query failed"));

        assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(con, "Caribbean"));
    }

    @Test
    public void testUS_E3_DriverManagerRetryAndNullConnection() {
        SQLException dbDown = new SQLException("db down");
        try (MockedStatic<DriverManager> driverManager = mockStatic(DriverManager.class)) {
            driverManager.when(() -> DriverManager.getConnection(anyString(), anyString(), anyString()))
                    .thenThrow(dbDown);

            assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(null, "Caribbean"));
        }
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
        assertDoesNotThrow(() -> ContinentCitiesQuery.generateReport(createCloseFailingConnection(), "Asia"));
        assertDoesNotThrow(() -> ContinentDistributionReport.generateReport(createCloseFailingConnection()));
        assertDoesNotThrow(() -> ContinentPopulationReport.generateReport(createCloseFailingConnection()));
        assertDoesNotThrow(() -> CountryCityQuery.generateReport(createCloseFailingConnection(), "Japan"));
        assertDoesNotThrow(() -> CountryDistributionReport.generateReport(createCloseFailingConnection()));
        assertDoesNotThrow(() -> RegionCitiesQuery.generateReport(createCloseFailingConnection(), "Caribbean"));
        assertDoesNotThrow(() -> RegionDistributionReport.generateReport(createCloseFailingConnection()));
        assertDoesNotThrow(() -> TopPopulatedCities.generateReport(createCloseFailingConnection(), 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInContinent.generateReport(createCloseFailingConnection(), "Asia", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInCountry.generateReport(createCloseFailingConnection(), "Japan", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(createCloseFailingConnection(), "Tokyo", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInRegion.generateReport(createCloseFailingConnection(), "Caribbean", 5));
        assertDoesNotThrow(() -> US_A1_AllCountries.generateAllCountriesReport(createCloseFailingConnection()));
        assertDoesNotThrow(() -> US_A2_CountriesByContinent.generateCountriesByContinentReport(createCloseFailingConnection(), "Asia"));
        assertDoesNotThrow(() -> US_A3_CountriesByRegion.generateCountriesByRegionReport(createCloseFailingConnection(), "Caribbean"));
        assertDoesNotThrow(() -> US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(createCloseFailingConnection(), 5));
        assertDoesNotThrow(() -> US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(createCloseFailingConnection(), "Europe", 5));
        assertDoesNotThrow(() -> US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(createCloseFailingConnection(), "Caribbean", 5));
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
            driverManager.when(() -> DriverManager.getConnection(anyString()))
                    .thenReturn(fallbackCon);
            driverManager.when(() -> DriverManager.getConnection(anyString(), any()))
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
            assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(null, "Caribbean"));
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

        Connection closeErrorCon = createPopulatedConnection(1, false);
        doThrow(new SQLException("close error")).when(closeErrorCon).close();
        app.generateReport(closeErrorCon, "localhost:3306", 0, 1);
        assertSame(closeErrorCon, app.getConnection());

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
}