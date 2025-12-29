package com.trainingcenter.model;

import java.sql.Time;

/**
 * Time slot for scheduling
 */
public class TimeSlot {
    private int id;
    private DayOfWeek dayOfWeek;
    private Time startTime;
    private Time endTime;

    public enum DayOfWeek {
        MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
    }

    // Constructors
    public TimeSlot() {}

    public TimeSlot(int id, DayOfWeek dayOfWeek, Time startTime, Time endTime) {
        this.id = id;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(DayOfWeek dayOfWeek) {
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

    /**
     * Check if this time slot overlaps with another
     */
    public boolean overlapsWith(TimeSlot other) {
        if (this.dayOfWeek != other.dayOfWeek) {
            return false;
        }
        
        // Check time overlap
        return this.startTime.before(other.endTime) && this.endTime.after(other.startTime);
    }

    /**
     * Get duration in hours
     */
    public double getDurationHours() {
        long diff = endTime.getTime() - startTime.getTime();
        return diff / (1000.0 * 60 * 60);
    }

    @Override
    public String toString() {
        return "TimeSlot{" +
                "id=" + id +
                ", day=" + dayOfWeek +
                ", time=" + startTime + "-" + endTime +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimeSlot timeSlot = (TimeSlot) o;
        return id == timeSlot.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
