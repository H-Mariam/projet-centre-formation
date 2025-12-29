package com.trainingcenter.dao;

import com.trainingcenter.db.DatabaseConnection;
import com.trainingcenter.model.TimeSlot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for TimeSlot entity
 */
public class TimeSlotDAO {
    private static final Logger logger = LoggerFactory.getLogger(TimeSlotDAO.class);
    private final DatabaseConnection dbConnection;

    public TimeSlotDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public TimeSlot getById(int id) throws SQLException {
        String sql = "SELECT * FROM time_slots WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTimeSlot(rs);
                }
            }
        }
        return null;
    }

    public List<TimeSlot> getAll() throws SQLException {
        String sql = "SELECT * FROM time_slots ORDER BY " +
                    "FIELD(day_of_week, 'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'), " +
                    "start_time";
        List<TimeSlot> timeSlots = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                timeSlots.add(mapResultSetToTimeSlot(rs));
            }
        }
        
        logger.info("Retrieved {} time slots", timeSlots.size());
        return timeSlots;
    }

    public List<TimeSlot> getByDay(TimeSlot.DayOfWeek day) throws SQLException {
        String sql = "SELECT * FROM time_slots WHERE day_of_week = ? ORDER BY start_time";
        List<TimeSlot> timeSlots = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, day.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    timeSlots.add(mapResultSetToTimeSlot(rs));
                }
            }
        }
        
        return timeSlots;
    }

    private TimeSlot mapResultSetToTimeSlot(ResultSet rs) throws SQLException {
        TimeSlot timeSlot = new TimeSlot();
        timeSlot.setId(rs.getInt("id"));
        timeSlot.setDayOfWeek(TimeSlot.DayOfWeek.valueOf(rs.getString("day_of_week")));
        timeSlot.setStartTime(rs.getTime("start_time"));
        timeSlot.setEndTime(rs.getTime("end_time"));
        return timeSlot;
    }
}
