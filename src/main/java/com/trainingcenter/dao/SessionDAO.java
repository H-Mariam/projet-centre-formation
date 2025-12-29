package com.trainingcenter.dao;

import com.trainingcenter.db.DatabaseConnection;
import com.trainingcenter.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for TrainingSession entity
 */
public class SessionDAO {
    private static final Logger logger = LoggerFactory.getLogger(SessionDAO.class);
    private final DatabaseConnection dbConnection;
    private final TrainerDAO trainerDAO;
    private final RoomDAO roomDAO;
    private final StudentDAO studentDAO;
    private final MaterialDAO materialDAO;

    public SessionDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.trainerDAO = new TrainerDAO();
        this.roomDAO = new RoomDAO();
        this.studentDAO = new StudentDAO();
        this.materialDAO = new MaterialDAO();
    }

    public int create(TrainingSession session) throws SQLException {
        String sql = "INSERT INTO training_sessions (title, description, duration_hours, trainer_id, room_id, max_students) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, session.getTitle());
            stmt.setString(2, session.getDescription());
            stmt.setBigDecimal(3, session.getDurationHours());
            stmt.setObject(4, session.getTrainerId());
            stmt.setObject(5, session.getRoomId());
            stmt.setInt(6, session.getMaxStudents());
            
            stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    session.setId(id);
                    logger.info("Created session with ID: {}", id);
                    return id;
                }
            }
        }
        throw new SQLException("Creating session failed, no ID obtained.");
    }

    public TrainingSession getById(int id) throws SQLException {
        String sql = "SELECT * FROM training_sessions WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    TrainingSession session = mapResultSetToSession(rs);
                    loadRelatedData(session);
                    return session;
                }
            }
        }
        return null;
    }

    public List<TrainingSession> getAll() throws SQLException {
        String sql = "SELECT * FROM training_sessions ORDER BY title";
        List<TrainingSession> sessions = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                TrainingSession session = mapResultSetToSession(rs);
                loadRelatedData(session);
                sessions.add(session);
            }
        }
        
        logger.info("Retrieved {} sessions", sessions.size());
        return sessions;
    }

    public boolean update(TrainingSession session) throws SQLException {
        String sql = "UPDATE training_sessions SET title = ?, description = ?, duration_hours = ?, " +
                    "trainer_id = ?, room_id = ?, max_students = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, session.getTitle());
            stmt.setString(2, session.getDescription());
            stmt.setBigDecimal(3, session.getDurationHours());
            stmt.setObject(4, session.getTrainerId());
            stmt.setObject(5, session.getRoomId());
            stmt.setInt(6, session.getMaxStudents());
            stmt.setInt(7, session.getId());
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Updated session ID: {}, rows affected: {}", session.getId(), affectedRows);
            return affectedRows > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM training_sessions WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted session ID: {}, rows affected: {}", id, affectedRows);
            return affectedRows > 0;
        }
    }

    public void enrollStudent(int sessionId, int studentId) throws SQLException {
        String sql = "INSERT INTO session_students (session_id, student_id) VALUES (?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sessionId);
            stmt.setInt(2, studentId);
            stmt.executeUpdate();
            logger.info("Enrolled student {} in session {}", studentId, sessionId);
        }
    }

    public void unenrollStudent(int sessionId, int studentId) throws SQLException {
        String sql = "DELETE FROM session_students WHERE session_id = ? AND student_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sessionId);
            stmt.setInt(2, studentId);
            stmt.executeUpdate();
            logger.info("Unenrolled student {} from session {}", studentId, sessionId);
        }
    }

    public void addMaterial(int sessionId, int materialId, int quantity) throws SQLException {
        String sql = "INSERT INTO session_materials (session_id, material_id, quantity_needed) VALUES (?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sessionId);
            stmt.setInt(2, materialId);
            stmt.setInt(3, quantity);
            stmt.executeUpdate();
            logger.info("Added material {} to session {}", materialId, sessionId);
        }
    }

    public void removeMaterial(int sessionId, int materialId) throws SQLException {
        String sql = "DELETE FROM session_materials WHERE session_id = ? AND material_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sessionId);
            stmt.setInt(2, materialId);
            stmt.executeUpdate();
            logger.info("Removed material {} from session {}", materialId, sessionId);
        }
    }

    private void loadRelatedData(TrainingSession session) throws SQLException {
        // Load trainer
        if (session.getTrainerId() != null) {
            session.setTrainer(trainerDAO.getById(session.getTrainerId()));
        }
        
        // Load room
        if (session.getRoomId() != null) {
            session.setRoom(roomDAO.getById(session.getRoomId()));
        }
        
        // Load students
        session.setStudents(studentDAO.getBySessionId(session.getId()));
        
        // Load materials
        session.setMaterials(materialDAO.getBySessionId(session.getId()));
    }

    private TrainingSession mapResultSetToSession(ResultSet rs) throws SQLException {
        TrainingSession session = new TrainingSession();
        session.setId(rs.getInt("id"));
        session.setTitle(rs.getString("title"));
        session.setDescription(rs.getString("description"));
        session.setDurationHours(rs.getBigDecimal("duration_hours"));
        session.setTrainerId((Integer) rs.getObject("trainer_id"));
        session.setRoomId((Integer) rs.getObject("room_id"));
        session.setMaxStudents(rs.getInt("max_students"));
        session.setCreatedAt(rs.getTimestamp("created_at"));
        session.setUpdatedAt(rs.getTimestamp("updated_at"));
        return session;
    }
}
