package com.trainingcenter.db;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseConnectionTest {

    @Test
    public void testConnectionIsHealthy() throws Exception {
        DatabaseConnection db = DatabaseConnection.getInstance();
        Assertions.assertTrue(db.isHealthy(), "Database connection should be healthy");
    }

    @Test
    public void testSelectOne() throws Exception {
        DatabaseConnection db = DatabaseConnection.getInstance();
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT 1")) {

            Assertions.assertTrue(rs.next(), "SELECT 1 should return a row");
            int val = rs.getInt(1);
            Assertions.assertEquals(1, val, "SELECT 1 should return 1");
        }
    }

    @AfterAll
    public static void tearDown() {
        DatabaseConnection.getInstance().close();
    }
}