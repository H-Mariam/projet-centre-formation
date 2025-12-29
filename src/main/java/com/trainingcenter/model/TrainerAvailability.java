package com.trainingcenter.model;

import java.sql.Time;

/**
 * Trainer availability constraint
 */
public class TrainerAvailability {
    private int id;
    private int trainerId;
    private TimeSlot.DayOfWeek dayOfWeek;
    private Time startTime;
    private Time endTime;
    private boolean isAvailable;
    
    // Related object
    private Trainer trainer;

    // Constructors
    public TrainerAvailability() {}

    public TrainerAvailability(int trainerId, TimeSlot.DayOfWeek dayOfWeek, 
                              Time startTime, Time endTime, boolean isAvailable) {
        this.trainerId = trainerId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.isAvailable = isAvailable;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(int trainerId) {
        this.trainerId = trainerId;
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

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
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

    /**
     * Check if trainer is available during a specific time slot
     */
    public boolean coversTimeSlot(TimeSlot timeSlot) {
        if (this.dayOfWeek != timeSlot.getDayOfWeek()) {
            return false;
        }
        
        // Check if the availability window covers the time slot
        return !this.startTime.after(timeSlot.getStartTime()) && 
               !this.endTime.before(timeSlot.getEndTime());
    }

    @Override
    public String toString() {
        return "TrainerAvailability{" +
                "trainer=" + (trainer != null ? trainer.getFullName() : trainerId) +
                ", day=" + dayOfWeek +
                ", time=" + startTime + "-" + endTime +
                ", available=" + isAvailable +
                '}';
    }
}
