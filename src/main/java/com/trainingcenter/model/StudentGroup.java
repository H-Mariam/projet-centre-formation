package com.trainingcenter.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Student group for managing student compatibility
 */
public class StudentGroup {
    private int id;
    private String name;
    private String description;
    private Timestamp createdAt;
    
    // Related objects
    private List<Student> members;

    // Constructors
    public StudentGroup() {
        this.members = new ArrayList<>();
    }

    public StudentGroup(int id, String name) {
        this();
        this.id = id;
        this.name = name;
    }

    public StudentGroup(String name, String description) {
        this();
        this.name = name;
        this.description = description;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public List<Student> getMembers() {
        return members;
    }

    public void setMembers(List<Student> members) {
        this.members = members;
    }

    public void addMember(Student student) {
        if (!this.members.contains(student)) {
            this.members.add(student);
        }
    }

    public void removeMember(Student student) {
        this.members.remove(student);
    }

    public boolean hasMember(Student student) {
        return this.members.contains(student);
    }

    public int getMemberCount() {
        return this.members.size();
    }

    @Override
    public String toString() {
        return "StudentGroup{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", members=" + getMemberCount() +
                '}';
    }
}
