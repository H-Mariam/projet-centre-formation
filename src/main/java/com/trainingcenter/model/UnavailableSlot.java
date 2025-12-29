package com.trainingcenter.model;

import java.sql.Time;

/**
 * Unavailable time slot for rooms or general unavailability
 */
public class UnavailableSlot {
    private int id;
    private Integer roomId;
    private TimeSlot.DayOfWeek dayOfWeek;
    private Time startTime;
    private Time endTime;
    private String reason;
    
    // Related object
    private Room room;

    // Constructors
    public UnavailableSlot() {}

    public UnavailableSlot(Integer roomId, TimeSlot.DayOfWeek dayOfWeek, 
                          Time startTime, Time endTime, String reason) {
        this.roomId = roomId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reason = reason;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getRoomId() {
        return roomId;
    }

    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public TimeSlot.DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(TimeSlot.DayOfWeek dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public Time getStartTime() {
        return startTime;
    }

    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }

    public Time getEndTime() {
        return endTime;
    }

    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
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

    /**
     * Check if this unavailable slot conflicts with a time slot
     */
    public boolean conflictsWith(TimeSlot timeSlot) {
        if (this.dayOfWeek != timeSlot.getDayOfWeek()) {
            return false;
        }
        
        // Check time overlap
        return this.startTime.before(timeSlot.getEndTime()) && 
               this.endTime.after(timeSlot.getStartTime());
    }

    @Override
    public String toString() {
        return "UnavailableSlot{" +
                "room=" + (room != null ? room.getName() : (roomId != null ? roomId : "ALL")) +
                ", day=" + dayOfWeek +
                ", time=" + startTime + "-" + endTime +
                ", reason='" + reason + '\'' +
                '}';
    }
}
