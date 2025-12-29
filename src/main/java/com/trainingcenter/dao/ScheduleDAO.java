package com.trainingcenter.dao;

import com.trainingcenter.db.DatabaseConnection;
import com.trainingcenter.model.ScheduleEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Schedule entries
 */
public class ScheduleDAO {
    private static final Logger logger = LoggerFactory.getLogger(ScheduleDAO.class);
    private final DatabaseConnection dbConnection;
    private final SessionDAO sessionDAO;
    private final TimeSlotDAO timeSlotDAO;

    public ScheduleDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.sessionDAO = new SessionDAO();
        this.timeSlotDAO = new TimeSlotDAO();
    }

    public int create(ScheduleEntry entry) throws SQLException {
        String sql = "INSERT INTO weekly_schedule (session_id, time_slot_id, week_number, year, status) " +
                    "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, entry.getSessionId());
            stmt.setInt(2, entry.getTimeSlotId());
            stmt.setInt(3, entry.getWeekNumber());
            stmt.setInt(4, entry.getYear());
            stmt.setString(5, entry.getStatus().name());
            
            stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    entry.setId(id);
                    logger.info("Created schedule entry with ID: {}", id);
                    return id;
                }
            }
        }
        throw new SQLException("Creating schedule entry failed, no ID obtained.");
    }

    public List<ScheduleEntry> getByWeek(int weekNumber, int year) throws SQLException {
        String sql = "SELECT * FROM weekly_schedule WHERE week_number = ? AND year = ?";
        List<ScheduleEntry> entries = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, weekNumber);
            stmt.setInt(2, year);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ScheduleEntry entry = mapResultSetToScheduleEntry(rs);
                    loadRelatedData(entry);
                    entries.add(entry);
                }
            }
        }
        
        logger.info("Retrieved {} schedule entries for week {}/{}", entries.size(), weekNumber, year);
        return entries;
    }

    public boolean update(ScheduleEntry entry) throws SQLException {
        String sql = "UPDATE weekly_schedule SET session_id = ?, time_slot_id = ?, " +
                    "week_number = ?, year = ?, status = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, entry.getSessionId());
            stmt.setInt(2, entry.getTimeSlotId());
            stmt.setInt(3, entry.getWeekNumber());
            stmt.setInt(4, entry.getYear());
            stmt.setString(5, entry.getStatus().name());
            stmt.setInt(6, entry.getId());
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM weekly_schedule WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted schedule entry ID: {}", id);
            return affectedRows > 0;
        }
    }

    public void clearWeek(int weekNumber, int year) throws SQLException {
        String sql = "DELETE FROM weekly_schedule WHERE week_number = ? AND year = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, weekNumber);
            stmt.setInt(2, year);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Cleared {} entries from week {}/{}", affectedRows, weekNumber, year);
        }
    }

    /**
     * Get room usage counts for the given week/year. Returns map roomId -> usedSlotsCount
     */
    public java.util.Map<Integer, Integer> getRoomUsageByWeek(int weekNumber, int year) throws SQLException {
        String sql = "SELECT s.room_id, COUNT(*) AS cnt FROM weekly_schedule ws " +
                     "JOIN training_sessions s ON ws.session_id = s.id " +
                     "WHERE ws.week_number = ? AND ws.year = ? GROUP BY s.room_id";
        java.util.Map<Integer, Integer> result = new java.util.HashMap<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, weekNumber);
            stmt.setInt(2, year);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int roomId = rs.getInt("room_id");
                    int cnt = rs.getInt("cnt");
                    result.put(roomId, cnt);
                }
            }
        }

        return result;
    }

    public int getScheduledSessionCount(int weekNumber, int year) throws SQLException {
        String sql = "SELECT COUNT(*) FROM weekly_schedule WHERE week_number = ? AND year = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, weekNumber);
            stmt.setInt(2, year);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }

        return 0;
    }

    public int getPreferenceSatisfiedCount(int weekNumber, int year) throws SQLException {
        String sql = "SELECT COUNT(*) FROM weekly_schedule ws " +
                     "JOIN training_sessions s ON ws.session_id = s.id " +
                     "JOIN trainer_preferences tp ON tp.trainer_id = s.trainer_id AND tp.time_slot_id = ws.time_slot_id " +
                     "WHERE ws.week_number = ? AND ws.year = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, weekNumber);
            stmt.setInt(2, year);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }

        return 0;
    }

    public java.util.Map<String, Integer> getConflictCountsByType(int weekNumber, int year) throws SQLException {
        String sql = "SELECT sc.conflict_type, COUNT(*) AS cnt FROM schedule_conflicts sc " +
                     "JOIN weekly_schedule ws ON sc.schedule_id_1 = ws.id " +
                     "WHERE ws.week_number = ? AND ws.year = ? GROUP BY sc.conflict_type";
        java.util.Map<String, Integer> result = new java.util.HashMap<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, weekNumber);
            stmt.setInt(2, year);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String type = rs.getString("conflict_type");
                    int cnt = rs.getInt("cnt");
                    result.put(type, cnt);
                }
            }
        }

        return result;
    }

    private void loadRelatedData(ScheduleEntry entry) throws SQLException {
        entry.setSession(sessionDAO.getById(entry.getSessionId()));
        entry.setTimeSlot(timeSlotDAO.getById(entry.getTimeSlotId()));
    }

    private ScheduleEntry mapResultSetToScheduleEntry(ResultSet rs) throws SQLException {
        ScheduleEntry entry = new ScheduleEntry();
        entry.setId(rs.getInt("id"));
        entry.setSessionId(rs.getInt("session_id"));
        entry.setTimeSlotId(rs.getInt("time_slot_id"));
        entry.setWeekNumber(rs.getInt("week_number"));
        entry.setYear(rs.getInt("year"));
        entry.setStatus(ScheduleEntry.ScheduleStatus.valueOf(rs.getString("status")));
        return entry;
    }
}
