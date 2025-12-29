package com.trainingcenter.model;

/**
 * Student preference for scheduling
 */
public class StudentPreference {
    private int id;
    private int studentId;
    private TimeSlot.DayOfWeek dayOfWeek;
    private Integer timeSlotId;
    private int preferenceLevel; // 1-10, higher is more preferred
    
    // Related objects
    private Student student;
    private TimeSlot timeSlot;

    // Constructors
    public StudentPreference() {}

    public StudentPreference(int studentId, TimeSlot.DayOfWeek dayOfWeek, int preferenceLevel) {
        this.studentId = studentId;
        this.dayOfWeek = dayOfWeek;
        this.preferenceLevel = preferenceLevel;
    }

    public StudentPreference(int studentId, int timeSlotId, int preferenceLevel) {
        this.studentId = studentId;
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

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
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

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
        if (student != null) {
            this.studentId = student.getId();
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
        return "StudentPreference{" +
                "student=" + (student != null ? student.getFullName() : studentId) +
                ", day=" + dayOfWeek +
                ", timeSlot=" + (timeSlot != null ? timeSlot.toString() : timeSlotId) +
                ", level=" + preferenceLevel +
                '}';
    }
}
