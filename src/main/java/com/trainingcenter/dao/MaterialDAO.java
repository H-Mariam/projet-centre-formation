package com.trainingcenter.dao;

import com.trainingcenter.db.DatabaseConnection;
import com.trainingcenter.model.Material;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Material entity
 */
public class MaterialDAO {
    private static final Logger logger = LoggerFactory.getLogger(MaterialDAO.class);
    private final DatabaseConnection dbConnection;

    public MaterialDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public int create(Material material) throws SQLException {
        String sql = "INSERT INTO materials (name, type, quantity, description) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, material.getName());
            stmt.setString(2, material.getType());
            stmt.setInt(3, material.getQuantity());
            stmt.setString(4, material.getDescription());
            
            stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    material.setId(id);
                    logger.info("Created material with ID: {}", id);
                    return id;
                }
            }
        }
        throw new SQLException("Creating material failed, no ID obtained.");
    }

    public Material getById(int id) throws SQLException {
        String sql = "SELECT * FROM materials WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMaterial(rs);
                }
            }
        }
        return null;
    }

    public List<Material> getAll() throws SQLException {
        String sql = "SELECT * FROM materials ORDER BY type, name";
        List<Material> materials = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                materials.add(mapResultSetToMaterial(rs));
            }
        }
        
        logger.info("Retrieved {} materials", materials.size());
        return materials;
    }

    public boolean update(Material material) throws SQLException {
        String sql = "UPDATE materials SET name = ?, type = ?, quantity = ?, description = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, material.getName());
            stmt.setString(2, material.getType());
            stmt.setInt(3, material.getQuantity());
            stmt.setString(4, material.getDescription());
            stmt.setInt(5, material.getId());
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Updated material ID: {}, rows affected: {}", material.getId(), affectedRows);
            return affectedRows > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM materials WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted material ID: {}, rows affected: {}", id, affectedRows);
            return affectedRows > 0;
        }
    }

    public List<Material> getByType(String type) throws SQLException {
        String sql = "SELECT * FROM materials WHERE type = ? ORDER BY name";
        List<Material> materials = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, type);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    materials.add(mapResultSetToMaterial(rs));
                }
            }
        }
        
        return materials;
    }

    public List<Material> getBySessionId(int sessionId) throws SQLException {
        String sql = "SELECT m.*, sm.quantity_needed FROM materials m " +
                    "INNER JOIN session_materials sm ON m.id = sm.material_id " +
                    "WHERE sm.session_id = ?";
        List<Material> materials = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sessionId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    materials.add(mapResultSetToMaterial(rs));
                }
            }
        }
        
        return materials;
    }

    private Material mapResultSetToMaterial(ResultSet rs) throws SQLException {
        Material material = new Material();
        material.setId(rs.getInt("id"));
        material.setName(rs.getString("name"));
        material.setType(rs.getString("type"));
        material.setQuantity(rs.getInt("quantity"));
        material.setDescription(rs.getString("description"));
        material.setCreatedAt(rs.getTimestamp("created_at"));
        material.setUpdatedAt(rs.getTimestamp("updated_at"));
        return material;
    }
}
