package com.trainingcenter.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Training Session entity
 */
public class TrainingSession {
    private int id;
    private String title;
    private String description;
    private BigDecimal durationHours;
    private Integer trainerId;
    private Integer roomId;
    private int maxStudents;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    // Related objects (not stored in DB directly)
    private Trainer trainer;
    private Room room;
    private List<Student> students;
    private List<Material> materials;

    // Constructors
    public TrainingSession() {
        this.students = new ArrayList<>();
        this.materials = new ArrayList<>();
    }

    public TrainingSession(int id, String title, BigDecimal durationHours) {
        this();
        this.id = id;
        this.title = title;
        this.durationHours = durationHours;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(BigDecimal durationHours) {
        this.durationHours = durationHours;
    }

    public Integer getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(Integer trainerId) {
        this.trainerId = trainerId;
    }

    public Integer getRoomId() {
        return roomId;
    }

    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public int getMaxStudents() {
        return maxStudents;
    }

    public void setMaxStudents(int maxStudents) {
        this.maxStudents = maxStudents;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    public void setTrainer(Trainer trainer) {
        this.trainer = trainer;
        if (trainer != null) {
            this.trainerId = trainer.getId();
        }
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
        if (room != null) {
            this.roomId = room.getId();
        }
    }

    public List<Student> getStudents() {
        return students;
    }

    public void setStudents(List<Student> students) {
        this.students = students;
    }

    public List<Material> getMaterials() {
        return materials;
    }

    public void setMaterials(List<Material> materials) {
        this.materials = materials;
    }

    public boolean canAccommodateStudents(int count) {
        return count <= maxStudents;
    }

    @Override
    public String toString() {
        return "TrainingSession{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", duration=" + durationHours + "h" +
                ", trainer=" + (trainer != null ? trainer.getFullName() : "N/A") +
                ", room=" + (room != null ? room.getName() : "N/A") +
                '}';
    }
}
