package com.trainingcenter.dao;

import com.trainingcenter.db.DatabaseConnection;
import com.trainingcenter.model.Conflict;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for persisting and retrieving detected conflicts
 */
public class ConflictDAO {
    private static final Logger logger = LoggerFactory.getLogger(ConflictDAO.class);
    private final DatabaseConnection dbConnection;

    public ConflictDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public int insertConflict(Conflict conflict) throws SQLException {
        String sql = "INSERT INTO schedule_conflicts (schedule_id_1, schedule_id_2, conflict_type, description, severity, resolved) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, conflict.getScheduleId1());
            if (conflict.getScheduleId2() != null) {
                stmt.setInt(2, conflict.getScheduleId2());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setString(3, conflict.getConflictType().name());
            stmt.setString(4, conflict.getDescription());
            stmt.setString(5, conflict.getSeverity().name());
            stmt.setBoolean(6, conflict.isResolved());

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    conflict.setId(id);
                    logger.info("Inserted conflict id={}", id);
                    return id;
                }
            }
        }
        throw new SQLException("Inserting conflict failed, no ID obtained");
    }

    public List<Conflict> getUnresolvedConflicts() throws SQLException {
        String sql = "SELECT * FROM schedule_conflicts WHERE resolved = FALSE ORDER BY detected_at DESC";
        List<Conflict> list = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToConflict(rs));
            }
        }

        return list;
    }

    public List<Conflict> getAllConflicts() throws SQLException {
        String sql = "SELECT * FROM schedule_conflicts ORDER BY detected_at DESC";
        List<Conflict> list = new ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRowToConflict(rs));
            }
        }

        return list;
    }

    public void resolveConflict(int id) throws SQLException {
        String sql = "UPDATE schedule_conflicts SET resolved = TRUE WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            logger.info("Marked conflict {} as resolved", id);
        }
    }

    public boolean deleteConflict(int id) throws SQLException {
        String sql = "DELETE FROM schedule_conflicts WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int affected = stmt.executeUpdate();
            logger.info("Deleted conflict {} (rows={})", id, affected);
            return affected > 0;
        }
    }

    private Conflict mapRowToConflict(ResultSet rs) throws SQLException {
        Conflict conflict = new Conflict();
        conflict.setId(rs.getInt("id"));
        conflict.setScheduleId1(rs.getInt("schedule_id_1"));
        int s2 = rs.getInt("schedule_id_2");
        if (!rs.wasNull()) conflict.setScheduleId2(s2);
        conflict.setConflictType(Conflict.ConflictType.valueOf(rs.getString("conflict_type")));
        conflict.setDescription(rs.getString("description"));
        conflict.setSeverity(Conflict.ConflictSeverity.valueOf(rs.getString("severity")));
        conflict.setResolved(rs.getBoolean("resolved"));
        return conflict;
    }
}
