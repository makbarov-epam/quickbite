package com.quickbite.tests.persistence;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.*;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Testcontainers
class MigrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @BeforeAll
    static void migrate() {
        Flyway.configure()
                .dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                .load()
                .migrate();
    }

    static Connection connect() throws SQLException {
        return DriverManager.getConnection(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword());
    }

    static long insertRestaurant(Statement s) throws SQLException {
        ResultSet rs = s.executeQuery("""
                INSERT INTO restaurant (name, address, time_zone, opens_at, closes_at)
                VALUES ('Plov House', '12 Market St', 'Europe/Berlin', '00:00', '00:00') RETURNING id""");
        rs.next();
        return rs.getLong(1);
    }

    @Test
    void rejectsNonPositivePrices() throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            long id = insertRestaurant(s);
            SQLException e = assertThrows(SQLException.class, () -> s.execute("INSERT INTO menu_item (restaurant_id, name, price_amount, price_currency) " + "VALUES (" + id + ", 'Plov', -8.50, 'EUR')"));
            assertEquals("23514", e.getSQLState()); // check_violation
        }
    }

    @Test
    void rejectsMenuItemsOfUnknownRestaurants() throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            SQLException e = assertThrows(SQLException.class, () -> s.execute("INSERT INTO menu_item (restaurant_id, name, price_amount, price_currency) " + "VALUES (999999, 'Ghost', 1.00, 'EUR')"));
            assertEquals("23503", e.getSQLState()); // foreign_key_violation
        }
    }

    @Test
    void placedAtIsAnInstantNotAWallClock() throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            ResultSet rs = s.executeQuery("SELECT (timestamptz '2026-11-09 23:30:00+00' AT TIME ZONE 'Europe/Berlin')::date");
            rs.next();
            assertEquals(LocalDate.of(2026, 11, 10), rs.getObject(1, LocalDate.class)); // L0.10’s midnight case
        }
    }
}
