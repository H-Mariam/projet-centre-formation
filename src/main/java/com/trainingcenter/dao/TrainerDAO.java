package com.trainingcenter.dao;

import com.trainingcenter.db.DatabaseConnection;
import com.trainingcenter.model.Trainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Trainer entity
 */
public class TrainerDAO {
    private static final Logger logger = LoggerFactory.getLogger(TrainerDAO.class);
    private final DatabaseConnection dbConnection;

    public TrainerDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Create a new trainer
     */
    public int create(Trainer trainer) throws SQLException {
        String sql = "INSERT INTO trainers (first_name, last_name, email, phone, specialization) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, trainer.getFirstName());
            stmt.setString(2, trainer.getLastName());
            stmt.setString(3, trainer.getEmail());
            stmt.setString(4, trainer.getPhone());
            stmt.setString(5, trainer.getSpecialization());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating trainer failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    trainer.setId(id);
                    logger.info("Created trainer with ID: {}", id);
                    return id;
                } else {
                    throw new SQLException("Creating trainer failed, no ID obtained.");
                }
            }
        }
    }

    /**
     * Get trainer by ID
     */
    public Trainer getById(int id) throws SQLException {
        String sql = "SELECT * FROM trainers WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTrainer(rs);
                }
            }
        }
        return null;
    }

    /**
     * Get all trainers
     */
    public List<Trainer> getAll() throws SQLException {
        String sql = "SELECT * FROM trainers ORDER BY last_name, first_name";
        List<Trainer> trainers = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                trainers.add(mapResultSetToTrainer(rs));
            }
        }
        
        logger.info("Retrieved {} trainers", trainers.size());
        return trainers;
    }

    /**
     * Update trainer
     */
    public boolean update(Trainer trainer) throws SQLException {
        String sql = "UPDATE trainers SET first_name = ?, last_name = ?, email = ?, phone = ?, specialization = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, trainer.getFirstName());
            stmt.setString(2, trainer.getLastName());
            stmt.setString(3, trainer.getEmail());
            stmt.setString(4, trainer.getPhone());
            stmt.setString(5, trainer.getSpecialization());
            stmt.setInt(6, trainer.getId());
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Updated trainer ID: {}, rows affected: {}", trainer.getId(), affectedRows);
            return affectedRows > 0;
        }
    }

    /* ---------- Trainer availability management ---------- */

    public java.util.List<com.trainingcenter.model.TrainerAvailability> getAvailability(int trainerId) throws SQLException {
        String sql = "SELECT * FROM trainer_availability WHERE trainer_id = ? ORDER BY day_of_week, start_time";
        java.util.List<com.trainingcenter.model.TrainerAvailability> list = new java.util.ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, trainerId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    com.trainingcenter.model.TrainerAvailability a = new com.trainingcenter.model.TrainerAvailability();
                    a.setId(rs.getInt("id"));
                    a.setTrainerId(rs.getInt("trainer_id"));
                    a.setDayOfWeek(com.trainingcenter.model.TimeSlot.DayOfWeek.valueOf(rs.getString("day_of_week")));
                    a.setStartTime(rs.getTime("start_time"));
                    a.setEndTime(rs.getTime("end_time"));
                    a.setAvailable(rs.getBoolean("is_available"));
                    list.add(a);
                }
            }
        }

        return list;
    }

    public int addAvailability(com.trainingcenter.model.TrainerAvailability availability) throws SQLException {
        String sql = "INSERT INTO trainer_availability (trainer_id, day_of_week, start_time, end_time, is_available) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, availability.getTrainerId());
            stmt.setString(2, availability.getDayOfWeek().name());
            stmt.setTime(3, availability.getStartTime());
            stmt.setTime(4, availability.getEndTime());
            stmt.setBoolean(5, availability.isAvailable());

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    availability.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Creating trainer availability failed, no ID obtained.");
    }

    public boolean updateAvailability(com.trainingcenter.model.TrainerAvailability availability) throws SQLException {
        String sql = "UPDATE trainer_availability SET day_of_week = ?, start_time = ?, end_time = ?, is_available = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, availability.getDayOfWeek().name());
            stmt.setTime(2, availability.getStartTime());
            stmt.setTime(3, availability.getEndTime());
            stmt.setBoolean(4, availability.isAvailable());
            stmt.setInt(5, availability.getId());

            int affected = stmt.executeUpdate();
            return affected > 0;
        }
    }

    public boolean deleteAvailability(int id) throws SQLException {
        String sql = "DELETE FROM trainer_availability WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affected = stmt.executeUpdate();
            return affected > 0;
        }
    }

    /**
     * Delete trainer
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM trainers WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted trainer ID: {}, rows affected: {}", id, affectedRows);
            return affectedRows > 0;
        }
    }

    /**
     * Search trainers by name or email
     */
    public List<Trainer> search(String query) throws SQLException {
        String sql = "SELECT * FROM trainers WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ? ORDER BY last_name, first_name";
        List<Trainer> trainers = new ArrayList<>();
        String searchPattern = "%" + query + "%";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    trainers.add(mapResultSetToTrainer(rs));
                }
            }
        }
        
        return trainers;
    }

    /**
     * Map ResultSet to Trainer object
     */
    private Trainer mapResultSetToTrainer(ResultSet rs) throws SQLException {
        Trainer trainer = new Trainer();
        trainer.setId(rs.getInt("id"));
        trainer.setFirstName(rs.getString("first_name"));
        trainer.setLastName(rs.getString("last_name"));
        trainer.setEmail(rs.getString("email"));
        trainer.setPhone(rs.getString("phone"));
        trainer.setSpecialization(rs.getString("specialization"));
        trainer.setCreatedAt(rs.getTimestamp("created_at"));
        trainer.setUpdatedAt(rs.getTimestamp("updated_at"));
        return trainer;
    }
}
