package com.trainingcenter.model;

/**
 * Trainer preference for scheduling
 */
public class TrainerPreference {
    private int id;
    private int trainerId;
    private TimeSlot.DayOfWeek dayOfWeek;
    private Integer timeSlotId;
    private int preferenceLevel; // 1-10, higher is more preferred
    
    // Related objects
    private Trainer trainer;
    private TimeSlot timeSlot;

    // Constructors
    public TrainerPreference() {}

    public TrainerPreference(int trainerId, TimeSlot.DayOfWeek dayOfWeek, int preferenceLevel) {
        this.trainerId = trainerId;
        this.dayOfWeek = dayOfWeek;
        this.preferenceLevel = preferenceLevel;
    }

    public TrainerPreference(int trainerId, int timeSlotId, int preferenceLevel) {
        this.trainerId = trainerId;
        this.timeSlotId = timeSlotId;
        this.preferenceLevel = preferenceLevel;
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

    public Integer getTimeSlotId() {
        return timeSlotId;
    }

    public void setTimeSlotId(Integer timeSlotId) {
        this.timeSlotId = timeSlotId;
    }

    public int getPreferenceLevel() {
        return preferenceLevel;
    }

    public void setPreferenceLevel(int preferenceLevel) {
        if (preferenceLevel < 1 || preferenceLevel > 10) {
            throw new IllegalArgumentException("Preference level must be between 1 and 10");
        }
        this.preferenceLevel = preferenceLevel;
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

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
        if (timeSlot != null) {
            this.timeSlotId = timeSlot.getId();
            this.dayOfWeek = timeSlot.getDayOfWeek();
        }
    }

    @Override
    public String toString() {
        return "TrainerPreference{" +
                "trainer=" + (trainer != null ? trainer.getFullName() : trainerId) +
                ", day=" + dayOfWeek +
                ", timeSlot=" + (timeSlot != null ? timeSlot.toString() : timeSlotId) +
                ", level=" + preferenceLevel +
                '}';
    }
}
