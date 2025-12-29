package com.trainingcenter.scheduling;

import com.trainingcenter.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Validates scheduling constraints
 */
public class ConstraintValidator {
    private static final Logger logger = LoggerFactory.getLogger(ConstraintValidator.class);

    /**
     * Validate if a schedule entry satisfies all hard constraints
     */
    public boolean isValid(ScheduleEntry entry, List<ScheduleEntry> existingSchedule) {
        if (entry.getSession() == null || entry.getTimeSlot() == null) {
            return false;
        }
        
        return validateTrainerAvailability(entry, existingSchedule) &&
               validateRoomCapacity(entry) &&
               validateRoomAvailability(entry, existingSchedule) &&
               validateMaterialAvailability(entry, existingSchedule);
    }

    /**
     * Validate trainer is available at this time slot
     */
    private boolean validateTrainerAvailability(ScheduleEntry entry, List<ScheduleEntry> existingSchedule) {
        TrainingSession session = entry.getSession();
        if (session.getTrainer() == null) {
            return true; // No trainer assigned yet
        }
        
        // Check if trainer is already scheduled at this time
        for (ScheduleEntry existing : existingSchedule) {
            if (existing.getSession() != null && 
                existing.getSession().getTrainer() != null &&
                existing.getSession().getTrainerId().equals(session.getTrainerId()) &&
                existing.getTimeSlotId() == entry.getTimeSlotId()) {
                logger.debug("Trainer {} not available at {}", 
                           session.getTrainer().getFullName(), entry.getTimeSlot());
                return false;
            }
        }
        
        // TODO: Check against trainer_availability table in database
        // For now, assume trainer is available
        return true;
    }

    /**
     * Validate room has sufficient capacity
     */
    private boolean validateRoomCapacity(ScheduleEntry entry) {
        TrainingSession session = entry.getSession();
        if (session.getRoom() == null) {
            return true; // No room assigned yet
        }
        
        int studentsCount = session.getStudents().size();
        int roomCapacity = session.getRoom().getCapacity();
        
        if (studentsCount > roomCapacity) {
            logger.debug("Room {} capacity ({}) insufficient for {} students",
                       session.getRoom().getName(), roomCapacity, studentsCount);
            return false;
        }
        
        return true;
    }

    /**
     * Validate room is available at this time slot
     */
    private boolean validateRoomAvailability(ScheduleEntry entry, List<ScheduleEntry> existingSchedule) {
        TrainingSession session = entry.getSession();
        if (session.getRoom() == null) {
            return true; // No room assigned yet
        }
        
        // Check if room is already booked at this time
        for (ScheduleEntry existing : existingSchedule) {
            if (existing.getSession() != null && 
                existing.getSession().getRoom() != null &&
                existing.getSession().getRoomId().equals(session.getRoomId()) &&
                existing.getTimeSlotId() == entry.getTimeSlotId()) {
                logger.debug("Room {} not available at {}", 
                           session.getRoom().getName(), entry.getTimeSlot());
                return false;
            }
        }
        
        // TODO: Check against unavailable_slots table in database
        return true;
    }

    /**
     * Validate materials are available
     */
    private boolean validateMaterialAvailability(ScheduleEntry entry, List<ScheduleEntry> existingSchedule) {
        TrainingSession session = entry.getSession();
        if (session.getMaterials() == null || session.getMaterials().isEmpty()) {
            return true; // No materials needed
        }
        
        // For each material, check if enough quantity is available
        for (Material material : session.getMaterials()) {
            int totalUsed = 0;
            
            // Count how much of this material is used in other sessions at same time
            for (ScheduleEntry existing : existingSchedule) {
                if (existing.getTimeSlotId() == entry.getTimeSlotId() &&
                    existing.getSession() != null &&
                    existing.getSession().getMaterials() != null) {
                    
                    for (Material existingMaterial : existing.getSession().getMaterials()) {
                        if (existingMaterial.getId() == material.getId()) {
                            totalUsed += 1; // Simplified: assume 1 unit per session
                        }
                    }
                }
            }
            
            // Add current session's need
            totalUsed += 1;
            
            if (totalUsed > material.getQuantity()) {
                logger.debug("Insufficient material: {} (needed: {}, available: {})",
                           material.getName(), totalUsed, material.getQuantity());
                return false;
            }
        }
        
        return true;
    }

    /**
     * Validate student group compatibility
     */
    public boolean validateStudentGroups(ScheduleEntry entry, List<ScheduleEntry> existingSchedule) {
        TrainingSession session = entry.getSession();
        if (session.getStudents() == null || session.getStudents().isEmpty()) {
            return true;
        }
        
        // Check if any student is already scheduled at this time
        for (Student student : session.getStudents()) {
            for (ScheduleEntry existing : existingSchedule) {
                if (existing.getSession() != null && 
                    existing.getSession().getStudents() != null &&
                    existing.getTimeSlotId() == entry.getTimeSlotId()) {
                    
                    for (Student existingStudent : existing.getSession().getStudents()) {
                        if (existingStudent.getId() == student.getId()) {
                            logger.debug("Student {} already scheduled at {}",
                                       student.getFullName(), entry.getTimeSlot());
                            return false;
                        }
                    }
                }
            }
        }
        
        return true;
    }
}
