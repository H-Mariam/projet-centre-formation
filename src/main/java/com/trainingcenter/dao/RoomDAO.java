package com.trainingcenter.dao;

import com.trainingcenter.db.DatabaseConnection;
import com.trainingcenter.model.Room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Room entity
 */
public class RoomDAO {
    private static final Logger logger = LoggerFactory.getLogger(RoomDAO.class);
    private final DatabaseConnection dbConnection;

    public RoomDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public int create(Room room) throws SQLException {
        String sql = "INSERT INTO rooms (name, capacity, location, equipment) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, room.getName());
            stmt.setInt(2, room.getCapacity());
            stmt.setString(3, room.getLocation());
            stmt.setString(4, room.getEquipment());
            
            stmt.executeUpdate();
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    room.setId(id);
                    logger.info("Created room with ID: {}", id);
                    return id;
                }
            }
        }
        throw new SQLException("Creating room failed, no ID obtained.");
    }

    public Room getById(int id) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRoom(rs);
                }
            }
        }
        return null;
    }

    public List<Room> getAll() throws SQLException {
        String sql = "SELECT * FROM rooms ORDER BY name";
        List<Room> rooms = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                rooms.add(mapResultSetToRoom(rs));
            }
        }
        
        logger.info("Retrieved {} rooms", rooms.size());
        return rooms;
    }

    public boolean update(Room room) throws SQLException {
        String sql = "UPDATE rooms SET name = ?, capacity = ?, location = ?, equipment = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, room.getName());
            stmt.setInt(2, room.getCapacity());
            stmt.setString(3, room.getLocation());
            stmt.setString(4, room.getEquipment());
            stmt.setInt(5, room.getId());
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Updated room ID: {}, rows affected: {}", room.getId(), affectedRows);
            return affectedRows > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM rooms WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted room ID: {}, rows affected: {}", id, affectedRows);
            return affectedRows > 0;
        }
    }

    public List<Room> getAvailableRooms(int minCapacity) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE capacity >= ? ORDER BY capacity";
        List<Room> rooms = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, minCapacity);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapResultSetToRoom(rs));
                }
            }
        }
        
        return rooms;
    }

    /* ---------- Unavailable slots management ---------- */

    public java.util.List<com.trainingcenter.model.UnavailableSlot> getUnavailableSlots(int roomId) throws SQLException {
        String sql = "SELECT * FROM unavailable_slots WHERE room_id = ? ORDER BY day_of_week, start_time";
        java.util.List<com.trainingcenter.model.UnavailableSlot> list = new java.util.ArrayList<>();

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, roomId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    com.trainingcenter.model.UnavailableSlot slot = new com.trainingcenter.model.UnavailableSlot();
                    slot.setId(rs.getInt("id"));
                    int r = rs.getInt("room_id");
                    if (!rs.wasNull()) slot.setRoomId(r);
                    slot.setDayOfWeek(com.trainingcenter.model.TimeSlot.DayOfWeek.valueOf(rs.getString("day_of_week")));
                    slot.setStartTime(rs.getTime("start_time"));
                    slot.setEndTime(rs.getTime("end_time"));
                    slot.setReason(rs.getString("reason"));
                    list.add(slot);
                }
            }
        }

        return list;
    }

    public int addUnavailableSlot(com.trainingcenter.model.UnavailableSlot slot) throws SQLException {
        String sql = "INSERT INTO unavailable_slots (room_id, day_of_week, start_time, end_time, reason) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (slot.getRoomId() != null) stmt.setInt(1, slot.getRoomId()); else stmt.setNull(1, Types.INTEGER);
            stmt.setString(2, slot.getDayOfWeek().name());
            stmt.setTime(3, slot.getStartTime());
            stmt.setTime(4, slot.getEndTime());
            stmt.setString(5, slot.getReason());

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    slot.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Creating unavailable slot failed, no ID obtained.");
    }

    public boolean updateUnavailableSlot(com.trainingcenter.model.UnavailableSlot slot) throws SQLException {
        String sql = "UPDATE unavailable_slots SET room_id = ?, day_of_week = ?, start_time = ?, end_time = ?, reason = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (slot.getRoomId() != null) stmt.setInt(1, slot.getRoomId()); else stmt.setNull(1, Types.INTEGER);
            stmt.setString(2, slot.getDayOfWeek().name());
            stmt.setTime(3, slot.getStartTime());
            stmt.setTime(4, slot.getEndTime());
            stmt.setString(5, slot.getReason());
            stmt.setInt(6, slot.getId());

            int affected = stmt.executeUpdate();
            return affected > 0;
        }
    }

    public boolean deleteUnavailableSlot(int id) throws SQLException {
        String sql = "DELETE FROM unavailable_slots WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affected = stmt.executeUpdate();
            return affected > 0;
        }
    }

    private Room mapResultSetToRoom(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setId(rs.getInt("id"));
        room.setName(rs.getString("name"));
        room.setCapacity(rs.getInt("capacity"));
        room.setLocation(rs.getString("location"));
        room.setEquipment(rs.getString("equipment"));
        room.setCreatedAt(rs.getTimestamp("created_at"));
        room.setUpdatedAt(rs.getTimestamp("updated_at"));
        return room;
    }
}
