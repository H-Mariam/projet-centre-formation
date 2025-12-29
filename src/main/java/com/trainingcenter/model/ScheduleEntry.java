package com.trainingcenter.model;

/**
 * Schedule entry representing a session scheduled in a specific time slot
 */
public class ScheduleEntry {
    private int id;
    private int sessionId;
    private int timeSlotId;
    private int weekNumber;
    private int year;
    private ScheduleStatus status;
    
    // Related objects
    private TrainingSession session;
    private TimeSlot timeSlot;

    public enum ScheduleStatus {
        SCHEDULED, CONFIRMED, CANCELLED, COMPLETED
    }

    // Constructors
    public ScheduleEntry() {}

    public ScheduleEntry(int sessionId, int timeSlotId, int weekNumber, int year) {
        this.sessionId = sessionId;
        this.timeSlotId = timeSlotId;
        this.weekNumber = weekNumber;
        this.year = year;
        this.status = ScheduleStatus.SCHEDULED;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public int getTimeSlotId() {
        return timeSlotId;
    }

    public void setTimeSlotId(int timeSlotId) {
        this.timeSlotId = timeSlotId;
    }

    public int getWeekNumber() {
        return weekNumber;
    }

    public void setWeekNumber(int weekNumber) {
        this.weekNumber = weekNumber;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public ScheduleStatus getStatus() {
        return status;
    }

    public void setStatus(ScheduleStatus status) {
        this.status = status;
    }

    public TrainingSession getSession() {
        return session;
    }

    public void setSession(TrainingSession session) {
        this.session = session;
        if (session != null) {
            this.sessionId = session.getId();
        }
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
        if (timeSlot != null) {
            this.timeSlotId = timeSlot.getId();
        }
    }

    @Override
    public String toString() {
        return "ScheduleEntry{" +
                "id=" + id +
                ", session=" + (session != null ? session.getTitle() : sessionId) +
                ", timeSlot=" + (timeSlot != null ? timeSlot.toString() : timeSlotId) +
                ", week=" + weekNumber + "/" + year +
                ", status=" + status +
                '}';
    }
}
