package com.trainingcenter.model;

/**
 * Conflict detected in the schedule
 */
public class Conflict {
    private int id;
    private int scheduleId1;
    private Integer scheduleId2;
    private ConflictType conflictType;
    private String description;
    private ConflictSeverity severity;
    private boolean resolved;
    
    // Related objects
    private ScheduleEntry entry1;
    private ScheduleEntry entry2;

    public enum ConflictType {
        ROOM, TRAINER, STUDENT, MATERIAL, TIME
    }

    public enum ConflictSeverity {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    // Constructors
    public Conflict() {}

    public Conflict(int scheduleId1, ConflictType conflictType, String description) {
        this.scheduleId1 = scheduleId1;
        this.conflictType = conflictType;
        this.description = description;
        this.severity = ConflictSeverity.MEDIUM;
        this.resolved = false;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getScheduleId1() {
        return scheduleId1;
    }

    public void setScheduleId1(int scheduleId1) {
        this.scheduleId1 = scheduleId1;
    }

    public Integer getScheduleId2() {
        return scheduleId2;
    }

    public void setScheduleId2(Integer scheduleId2) {
        this.scheduleId2 = scheduleId2;
    }

    public ConflictType getConflictType() {
        return conflictType;
    }

    public void setConflictType(ConflictType conflictType) {
        this.conflictType = conflictType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ConflictSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(ConflictSeverity severity) {
        this.severity = severity;
    }

    public boolean isResolved() {
        return resolved;
    }

    public void setResolved(boolean resolved) {
        this.resolved = resolved;
    }

    public ScheduleEntry getEntry1() {
        return entry1;
    }

    public void setEntry1(ScheduleEntry entry1) {
        this.entry1 = entry1;
    }

    public ScheduleEntry getEntry2() {
        return entry2;
    }

    public void setEntry2(ScheduleEntry entry2) {
        this.entry2 = entry2;
    }

    @Override
    public String toString() {
        return "Conflict{" +
                "type=" + conflictType +
                ", severity=" + severity +
                ", description='" + description + '\'' +
                ", resolved=" + resolved +
                '}';
    }
}
