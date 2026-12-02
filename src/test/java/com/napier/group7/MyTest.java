package com.napier.group7;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
        // Set up a default 2-row mock connection before each test
        connection = createPopulatedConnection(2, false);
    }

    // Creates a mock JDBC connection with sample data for statements, prepared statements, and result sets
    private Connection createPopulatedConnection(int rowCount, boolean nullCapital) throws SQLException {
        Connection con = mock(Connection.class);
        Statement mockStatement = mock(Statement.class);
        PreparedStatement mockPreparedStatement = mock(PreparedStatement.class);
        ResultSet mockResultSet = mock(ResultSet.class);
        ResultSetMetaData mockMetaData = mock(ResultSetMetaData.class);

        when(con.isClosed()).thenReturn(false);
        when(con.createStatement()).thenReturn(mockStatement);
        when(con.prepareStatement(anyString())).thenReturn(mockPreparedStatement);

        // Reset the row counter on every query execution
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

        // Mock result set metadata (used by US_E4_PopulationOfNCountry and similar dynamic queries)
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

        // Default column-index return values
        when(mockResultSet.getInt(anyInt())).thenReturn(239);
        when(mockResultSet.getLong(anyInt())).thenReturn(125960000L);
        when(mockResultSet.getDouble(anyInt())).thenReturn(60.0);

        // Sample arrays cycled by row index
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

        // Map string getters to column names and aliases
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

        // Optionally return null for Capital to test "N/A" handling in country reports
        if (nullCapital) {
            when(mockResultSet.getString("Capital")).thenReturn(null);
        } else {
            when(mockResultSet.getString("Capital")).thenAnswer(inv -> cities[Math.max(0, rowCounter.get() - 1) % cities.length]);
        }

        // Map numeric getters to column names and aliases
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

    // Creates a connection where statement and prepared statement queries throw SQLException
    private Connection createFailingQueryConnection() throws SQLException {
        Connection con = mock(Connection.class);
        Statement mockStatement = mock(Statement.class);
        PreparedStatement mockPreparedStatement = mock(PreparedStatement.class);
        ResultSetMetaData mockMetaData = mock(ResultSetMetaData.class);
        ResultSet mockResultSet = mock(ResultSet.class);

        when(con.isClosed()).thenReturn(false);
        when(con.createStatement()).thenReturn(mockStatement);
        when(con.prepareStatement(anyString())).thenReturn(mockPreparedStatement);

        // Provide metadata on the ResultSet in case a caller inspects metadata before executing a query
        when(mockResultSet.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getColumnCount()).thenReturn(2);
        when(mockMetaData.getColumnName(anyInt())).thenReturn("Name");

        when(mockStatement.executeQuery(anyString())).thenThrow(new SQLException("statement failed"));
        when(mockPreparedStatement.executeQuery()).thenThrow(new SQLException("prepared query failed"));
        return con;
    }

    // Creates a populated connection that throws SQLException when close() is called
    private Connection createCloseFailingConnection() throws SQLException {
        Connection con = createPopulatedConnection(1, false);
        doThrow(new SQLException("close failed")).when(con).close();
        return con;
    }

    // Creates a connection whose isClosed() throws on the first check and succeeds on retry, with full metadata
    private Connection createRetryThenSuccessConnection() throws SQLException {
        Connection con = mock(Connection.class);
        Statement mockStatement = mock(Statement.class);
        PreparedStatement mockPreparedStatement = mock(PreparedStatement.class);
        ResultSet mockResultSet = mock(ResultSet.class);
        ResultSetMetaData mockMetaData = mock(ResultSetMetaData.class);

        when(con.isClosed())
                .thenThrow(new SQLException("transient closed check failure"))
                .thenReturn(false);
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
        when(mockResultSet.next()).thenAnswer(inv -> rowCounter.getAndIncrement() < 1);

        when(mockResultSet.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getColumnCount()).thenReturn(2);
        when(mockMetaData.getColumnName(anyInt())).thenReturn("Name");

        when(mockResultSet.getString(anyString())).thenReturn("Tokyo");
        when(mockResultSet.getInt(anyString())).thenReturn(1000000);
        when(mockResultSet.getLong(anyString())).thenReturn(1000000L);
        when(mockResultSet.getDouble(anyString())).thenReturn(50.0);
        return con;
    }

    @Test
    public void testCapitalCityPrinter() throws SQLException {
        // Multiple rows
        ResultSet rs = mock(ResultSet.class);
        when(rs.next()).thenReturn(true, true, false);
        when(rs.getString("Name")).thenReturn("Tokyo", "Paris");
        when(rs.getString("Country")).thenReturn("Japan", "France");
        when(rs.getLong("Population")).thenReturn(7980236L, 2125246L);
        assertEquals(2, CapitalCityPrinter.printCapitalCities(rs));

        // Empty result set
        ResultSet emptyRs = mock(ResultSet.class);
        when(emptyRs.next()).thenReturn(false);
        assertEquals(0, CapitalCityPrinter.printCapitalCities(emptyRs));

        // SQLException while iterating
        ResultSet throwingRs = mock(ResultSet.class);
        when(throwingRs.next()).thenThrow(new SQLException("rs failed"));
        assertThrows(SQLException.class, () -> CapitalCityPrinter.printCapitalCities(throwingRs));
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
        // Test populated, default/blank/trimmed inputs, empty results, query error, and close error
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
        // Region list succeeds, but the prepared population query throws SQLException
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
        // Verify retry loop handles repeated DriverManager failures gracefully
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
    public void testCapitalCityReports_AllBranches() throws SQLException {
        // US-C1
        assertDoesNotThrow(() -> US_C1_AllCapitalCities.generateAllCapitalCitiesReport(connection));
        assertDoesNotThrow(() -> US_C1_AllCapitalCities.generateAllCapitalCitiesReport(null));
        assertDoesNotThrow(() -> US_C1_AllCapitalCities.generateAllCapitalCitiesReport(createPopulatedConnection(0, false)));
        assertDoesNotThrow(() -> US_C1_AllCapitalCities.generateAllCapitalCitiesReport(createFailingQueryConnection()));

        // US-C2
        assertDoesNotThrow(() -> US_C2_CapitalCitiesByContinent.generateCapitalCitiesByContinentReport(connection, "Asia"));
        assertDoesNotThrow(() -> US_C2_CapitalCitiesByContinent.generateCapitalCitiesByContinentReport(null, "Asia"));
        assertDoesNotThrow(() -> US_C2_CapitalCitiesByContinent.generateCapitalCitiesByContinentReport(connection, null));
        assertDoesNotThrow(() -> US_C2_CapitalCitiesByContinent.generateCapitalCitiesByContinentReport(connection, "   "));
        assertDoesNotThrow(() -> US_C2_CapitalCitiesByContinent.generateCapitalCitiesByContinentReport(createPopulatedConnection(0, false), "Antarctica"));
        assertDoesNotThrow(() -> US_C2_CapitalCitiesByContinent.generateCapitalCitiesByContinentReport(createFailingQueryConnection(), "Asia"));

        // US-C3
        assertDoesNotThrow(() -> US_C3_CapitalCitiesByRegion.generateCapitalCitiesByRegionReport(connection, "Caribbean"));
        assertDoesNotThrow(() -> US_C3_CapitalCitiesByRegion.generateCapitalCitiesByRegionReport(null, "Caribbean"));
        assertDoesNotThrow(() -> US_C3_CapitalCitiesByRegion.generateCapitalCitiesByRegionReport(connection, null));
        assertDoesNotThrow(() -> US_C3_CapitalCitiesByRegion.generateCapitalCitiesByRegionReport(connection, "  "));
        assertDoesNotThrow(() -> US_C3_CapitalCitiesByRegion.generateCapitalCitiesByRegionReport(createPopulatedConnection(0, false), "UnknownRegion"));
        assertDoesNotThrow(() -> US_C3_CapitalCitiesByRegion.generateCapitalCitiesByRegionReport(createFailingQueryConnection(), "Caribbean"));

        // US-C4
        assertDoesNotThrow(() -> US_C4_TopNCapitalCitiesWorldwide.generateTopNCapitalCitiesWorldwide(connection, 5));
        assertDoesNotThrow(() -> US_C4_TopNCapitalCitiesWorldwide.generateTopNCapitalCitiesWorldwide(null, 5));
        assertDoesNotThrow(() -> US_C4_TopNCapitalCitiesWorldwide.generateTopNCapitalCitiesWorldwide(connection, 0));
        assertDoesNotThrow(() -> US_C4_TopNCapitalCitiesWorldwide.generateTopNCapitalCitiesWorldwide(connection, -1));
        assertDoesNotThrow(() -> US_C4_TopNCapitalCitiesWorldwide.generateTopNCapitalCitiesWorldwide(createPopulatedConnection(0, false), 5));
        assertDoesNotThrow(() -> US_C4_TopNCapitalCitiesWorldwide.generateTopNCapitalCitiesWorldwide(createFailingQueryConnection(), 5));

        // US-C5
        assertDoesNotThrow(() -> US_C5_TopNCapitalCitiesByContinent.generateTopNCapitalCitiesByContinentReport(connection, "Europe", 5));
        assertDoesNotThrow(() -> US_C5_TopNCapitalCitiesByContinent.generateTopNCapitalCitiesByContinentReport(null, "Europe", 5));
        assertDoesNotThrow(() -> US_C5_TopNCapitalCitiesByContinent.generateTopNCapitalCitiesByContinentReport(connection, null, 5));
        assertDoesNotThrow(() -> US_C5_TopNCapitalCitiesByContinent.generateTopNCapitalCitiesByContinentReport(connection, " ", 5));
        assertDoesNotThrow(() -> US_C5_TopNCapitalCitiesByContinent.generateTopNCapitalCitiesByContinentReport(connection, "Europe", 0));
        assertDoesNotThrow(() -> US_C5_TopNCapitalCitiesByContinent.generateTopNCapitalCitiesByContinentReport(connection, "Europe", -2));
        assertDoesNotThrow(() -> US_C5_TopNCapitalCitiesByContinent.generateTopNCapitalCitiesByContinentReport(createPopulatedConnection(0, false), "Antarctica", 5));
        assertDoesNotThrow(() -> US_C5_TopNCapitalCitiesByContinent.generateTopNCapitalCitiesByContinentReport(createFailingQueryConnection(), "Europe", 5));

        // US-C6
        assertDoesNotThrow(() -> US_C6_TopNCapitalCitiesByRegion.generateTopNCapitalCitiesByRegionReport(connection, "Caribbean", 5));
        assertDoesNotThrow(() -> US_C6_TopNCapitalCitiesByRegion.generateTopNCapitalCitiesByRegionReport(null, "Caribbean", 5));
        assertDoesNotThrow(() -> US_C6_TopNCapitalCitiesByRegion.generateTopNCapitalCitiesByRegionReport(connection, null, 5));
        assertDoesNotThrow(() -> US_C6_TopNCapitalCitiesByRegion.generateTopNCapitalCitiesByRegionReport(connection, "", 5));
        assertDoesNotThrow(() -> US_C6_TopNCapitalCitiesByRegion.generateTopNCapitalCitiesByRegionReport(connection, "Caribbean", 0));
        assertDoesNotThrow(() -> US_C6_TopNCapitalCitiesByRegion.generateTopNCapitalCitiesByRegionReport(connection, "Caribbean", -2));
        assertDoesNotThrow(() -> US_C6_TopNCapitalCitiesByRegion.generateTopNCapitalCitiesByRegionReport(createPopulatedConnection(0, false), "UnknownRegion", 5));
        assertDoesNotThrow(() -> US_C6_TopNCapitalCitiesByRegion.generateTopNCapitalCitiesByRegionReport(createFailingQueryConnection(), "Caribbean", 5));
    }

    @Test
    public void testProvidedReports_DefaultsAndNonPositiveLimits() throws SQLException {
        // Test null/blank/trimmed inputs, default fallbacks, and zero/negative top-N values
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
        // Verify null connections, blank filters, null capitals, and empty results across US-A1 to US-A6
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
        // Test behavior when queries return 0 rows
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
        // Query failures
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

        // Connection close failures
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
        // Stub DriverManager so reports with a null connection fall back to a mock connection
        Connection fallbackCon = createPopulatedConnection(1, false);
        try (MockedStatic<DriverManager> driverManager = mockStatic(DriverManager.class)) {
            driverManager.when(() -> DriverManager.getConnection(anyString(), anyString(), anyString()))
                    .thenReturn(fallbackCon);
            driverManager.when(() -> DriverManager.getConnection(anyString()))
                    .thenReturn(fallbackCon);
            driverManager.when(() -> DriverManager.getConnection(anyString(), any()))
                    .thenReturn(fallbackCon);

            // Reports with built-in DriverManager retry/fallback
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

            // US_A1 through US_A6 and US_C1 through US_C6 guard against null connections and return early
            assertDoesNotThrow(() -> US_A2_CountriesByContinent.generateCountriesByContinentReport(null, "Asia"));
            assertDoesNotThrow(() -> US_A3_CountriesByRegion.generateCountriesByRegionReport(null, "Caribbean"));
            assertDoesNotThrow(() -> US_A4_TopNCountriesWorldwide.generateTopNCountriesWorldwide(null, 5));
            assertDoesNotThrow(() -> US_A5_TopNCountriesByContinent.generateTopNCountriesByContinentReport(null, "Europe", 5));
            assertDoesNotThrow(() -> US_A6_TopNCountriesByRegion.generateTopNCountriesByRegionReport(null, "Caribbean", 5));
            assertDoesNotThrow(() -> US_C1_AllCapitalCities.generateAllCapitalCitiesReport(null));
            assertDoesNotThrow(() -> US_C2_CapitalCitiesByContinent.generateCapitalCitiesByContinentReport(null, "Asia"));
            assertDoesNotThrow(() -> US_C3_CapitalCitiesByRegion.generateCapitalCitiesByRegionReport(null, "Caribbean"));
            assertDoesNotThrow(() -> US_C4_TopNCapitalCitiesWorldwide.generateTopNCapitalCitiesWorldwide(null, 5));
            assertDoesNotThrow(() -> US_C5_TopNCapitalCitiesByContinent.generateTopNCapitalCitiesByContinentReport(null, "Europe", 5));
            assertDoesNotThrow(() -> US_C6_TopNCapitalCitiesByRegion.generateTopNCapitalCitiesByRegionReport(null, "Caribbean", 5));
        }
    }

    @Test
    public void testRetrySuccessAfterTransientException() throws SQLException {
        // Verify connection retry succeeds after a transient SQLException on isClosed()
        assertDoesNotThrow(() -> City_Query.generateReport(createRetryThenSuccessConnection(), "Tokyo"));
        assertDoesNotThrow(() -> ContinentCitiesQuery.generateReport(createRetryThenSuccessConnection(), "Asia"));
        assertDoesNotThrow(() -> ContinentDistributionReport.generateReport(createRetryThenSuccessConnection()));
        assertDoesNotThrow(() -> ContinentPopulationReport.generateReport(createRetryThenSuccessConnection()));
        assertDoesNotThrow(() -> CountryCityQuery.generateReport(createRetryThenSuccessConnection(), "Japan"));
        assertDoesNotThrow(() -> CountryDistributionReport.generateReport(createRetryThenSuccessConnection()));
        assertDoesNotThrow(() -> RegionCitiesQuery.generateReport(createRetryThenSuccessConnection(), "Caribbean"));
        assertDoesNotThrow(() -> RegionDistributionReport.generateReport(createRetryThenSuccessConnection()));
        assertDoesNotThrow(() -> TopPopulatedCities.generateReport(createRetryThenSuccessConnection(), 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInContinent.generateReport(createRetryThenSuccessConnection(), "Asia", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInCountry.generateReport(createRetryThenSuccessConnection(), "Japan", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInDistrict.generateReport(createRetryThenSuccessConnection(), "Tokyo", 5));
        assertDoesNotThrow(() -> TopPopulatedCitiesInRegion.generateReport(createRetryThenSuccessConnection(), "Caribbean", 5));
        assertDoesNotThrow(() -> US_E3_TotalPopNregion.generateReport(createRetryThenSuccessConnection(), "Caribbean"));
        assertDoesNotThrow(() -> US_E4_PopulationOfNCountry.generateReport(createRetryThenSuccessConnection(), "Japan"));
        assertDoesNotThrow(() -> US_E5_District_Population.generateReport(createRetryThenSuccessConnection(), "Tokyo"));
        assertDoesNotThrow(() -> US_E6_CityPopulation.generateReport(createRetryThenSuccessConnection(), "Tokyo"));
        assertDoesNotThrow(() -> US_F1_LanguageComparison.generateReport(createRetryThenSuccessConnection()));
        assertDoesNotThrow(() -> WorldCitiesQuery.generateReport(createRetryThenSuccessConnection()));
        assertDoesNotThrow(() -> WorldPopulationReport.generateReport(createRetryThenSuccessConnection()));
    }

    @Test
    public void testWorldDatabaseConnectionApp() throws SQLException {
        WorldDatabaseConnectionApp app = new WorldDatabaseConnectionApp();
        assertNull(app.getConnection());

        // Exercise report options 0 through 23 plus an invalid option
        for (int option = 0; option <= 23; option++) {
            int choice = option;
            assertDoesNotThrow(() -> app.generateReport(createPopulatedConnection(1, false), "db:3306", 0, choice));
        }
        assertDoesNotThrow(() -> app.generateReport(createPopulatedConnection(1, false), "", 0, 99));

        // Connection check, query, and disconnect failure paths
        Connection failingCheckCon = mock(Connection.class);
        when(failingCheckCon.isClosed()).thenThrow(new SQLException("check failed"));
        assertDoesNotThrow(() -> app.generateReport(failingCheckCon, "db:3306", 0, 1));
        assertDoesNotThrow(() -> app.generateReport(createFailingQueryConnection(), "db:3306", 0, 1));
        assertDoesNotThrow(() -> app.generateReport(createCloseFailingConnection(), "db:3306", 0, 1));
        assertDoesNotThrow(app::disconnect);

        // DriverManager fallback and main() argument parsing
        try (MockedStatic<DriverManager> driverManager = mockStatic(DriverManager.class)) {
            Connection fallbackCon = createPopulatedConnection(1, false);
            driverManager.when(() -> DriverManager.getConnection(anyString(), anyString(), anyString()))
                    .thenReturn(fallbackCon);
            assertDoesNotThrow(() -> app.generateReport(null, "db:3306", 0, 1));
            assertDoesNotThrow(() -> WorldDatabaseConnectionApp.main(new String[]{"db:3306", "0"}));
            assertDoesNotThrow(() -> WorldDatabaseConnectionApp.main(new String[]{"", "invalid"}));
            assertDoesNotThrow(() -> WorldDatabaseConnectionApp.main(null));
        }
    }
}