package com.trainingcenter.scheduling;

import com.trainingcenter.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.trainingcenter.dao.ConflictDAO;
import com.trainingcenter.dao.ScheduleDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Detects conflicts in the schedule
 */
public class ConflictDetector {
    private static final Logger logger = LoggerFactory.getLogger(ConflictDetector.class);
    private final ConflictDAO conflictDAO;

    public ConflictDetector() {
        this.conflictDAO = new ConflictDAO();
    }

    /**
     * Detect all conflicts in a schedule
     */
    public List<Conflict> detectAllConflicts(List<ScheduleEntry> schedule) {
        List<Conflict> conflicts = new ArrayList<>();
        
        conflicts.addAll(detectRoomConflicts(schedule));
        conflicts.addAll(detectTrainerConflicts(schedule));
        conflicts.addAll(detectStudentConflicts(schedule));
        conflicts.addAll(detectMaterialConflicts(schedule));
        
        logger.info("Detected {} total conflicts", conflicts.size());
        return conflicts;
    }

    /**
     * Detect room conflicts (same room, same time slot)
     */
    public List<Conflict> detectRoomConflicts(List<ScheduleEntry> schedule) {
        List<Conflict> conflicts = new ArrayList<>();
        Map<String, List<ScheduleEntry>> roomTimeMap = new HashMap<>();
        
        for (ScheduleEntry entry : schedule) {
            if (entry.getSession() == null || entry.getSession().getRoom() == null) continue;
            
            String key = entry.getSession().getRoomId() + "-" + entry.getTimeSlotId();
            roomTimeMap.computeIfAbsent(key, k -> new ArrayList<>()).add(entry);
        }
        
        for (Map.Entry<String, List<ScheduleEntry>> mapEntry : roomTimeMap.entrySet()) {
            List<ScheduleEntry> entries = mapEntry.getValue();
            if (entries.size() > 1) {
                for (int i = 0; i < entries.size() - 1; i++) {
                    Conflict conflict = new Conflict(
                        entries.get(i).getId(),
                        Conflict.ConflictType.ROOM,
                        "Room conflict: " + entries.get(i).getSession().getRoom().getName() +
                        " is double-booked at " + entries.get(i).getTimeSlot()
                    );
                    conflict.setScheduleId2(entries.get(i + 1).getId());
                    conflict.setSeverity(Conflict.ConflictSeverity.HIGH);
                    conflicts.add(conflict);
                }
            }
        }
        
        return conflicts;
    }

    /**
     * Detect trainer conflicts (same trainer, same time slot)
     */
    public List<Conflict> detectTrainerConflicts(List<ScheduleEntry> schedule) {
        List<Conflict> conflicts = new ArrayList<>();
        Map<String, List<ScheduleEntry>> trainerTimeMap = new HashMap<>();
        
        for (ScheduleEntry entry : schedule) {
            if (entry.getSession() == null || entry.getSession().getTrainer() == null) continue;
            
            String key = entry.getSession().getTrainerId() + "-" + entry.getTimeSlotId();
            trainerTimeMap.computeIfAbsent(key, k -> new ArrayList<>()).add(entry);
        }
        
        for (Map.Entry<String, List<ScheduleEntry>> mapEntry : trainerTimeMap.entrySet()) {
            List<ScheduleEntry> entries = mapEntry.getValue();
            if (entries.size() > 1) {
                for (int i = 0; i < entries.size() - 1; i++) {
                    Conflict conflict = new Conflict(
                        entries.get(i).getId(),
                        Conflict.ConflictType.TRAINER,
                        "Trainer conflict: " + entries.get(i).getSession().getTrainer().getFullName() +
                        " is assigned to multiple sessions at " + entries.get(i).getTimeSlot()
                    );
                    conflict.setScheduleId2(entries.get(i + 1).getId());
                    conflict.setSeverity(Conflict.ConflictSeverity.CRITICAL);
                    conflicts.add(conflict);
                }
            }
        }
        
        return conflicts;
    }

    /**
     * Detect student conflicts (same student in multiple sessions at same time)
     */
    public List<Conflict> detectStudentConflicts(List<ScheduleEntry> schedule) {
        List<Conflict> conflicts = new ArrayList<>();
        Map<String, List<ScheduleEntry>> studentTimeMap = new HashMap<>();
        
        for (ScheduleEntry entry : schedule) {
            if (entry.getSession() == null || entry.getSession().getStudents() == null) continue;
            
            for (Student student : entry.getSession().getStudents()) {
                String key = student.getId() + "-" + entry.getTimeSlotId();
                studentTimeMap.computeIfAbsent(key, k -> new ArrayList<>()).add(entry);
            }
        }
        
        for (Map.Entry<String, List<ScheduleEntry>> mapEntry : studentTimeMap.entrySet()) {
            List<ScheduleEntry> entries = mapEntry.getValue();
            if (entries.size() > 1) {
                Conflict conflict = new Conflict(
                    entries.get(0).getId(),
                    Conflict.ConflictType.STUDENT,
                    "Student enrolled in multiple sessions at same time"
                );
                conflict.setScheduleId2(entries.get(1).getId());
                conflict.setSeverity(Conflict.ConflictSeverity.HIGH);
                conflicts.add(conflict);
            }
        }
        
        return conflicts;
    }

    /**
     * Detect material conflicts (insufficient materials)
     */
    public List<Conflict> detectMaterialConflicts(List<ScheduleEntry> schedule) {
        List<Conflict> conflicts = new ArrayList<>();
        Map<String, List<ScheduleEntry>> materialTimeMap = new HashMap<>();
        
        for (ScheduleEntry entry : schedule) {
            if (entry.getSession() == null || entry.getSession().getMaterials() == null) continue;
            
            for (Material material : entry.getSession().getMaterials()) {
                String key = material.getId() + "-" + entry.getTimeSlotId();
                materialTimeMap.computeIfAbsent(key, k -> new ArrayList<>()).add(entry);
            }
        }
        
        for (Map.Entry<String, List<ScheduleEntry>> mapEntry : materialTimeMap.entrySet()) {
            List<ScheduleEntry> entries = mapEntry.getValue();
            if (entries.size() > 1) {
                // Check if total quantity needed exceeds available
                int totalNeeded = entries.stream()
                    .mapToInt(e -> e.getSession().getMaterials().stream().mapToInt(m -> m.getQuantity()).sum())
                    .sum();
                
                Material material = entries.get(0).getSession().getMaterials().get(0);
                if (totalNeeded > material.getQuantity()) {
                    Conflict conflict = new Conflict(
                        entries.get(0).getId(),
                        Conflict.ConflictType.MATERIAL,
                        "Insufficient material: " + material.getName() +
                        " (needed: " + totalNeeded + ", available: " + material.getQuantity() + ")"
                    );
                    conflict.setSeverity(Conflict.ConflictSeverity.MEDIUM);
                    conflicts.add(conflict);
                }
            }
        }
        
        return conflicts;
    }

    /* ---------- New higher-level operations (DB-backed) ---------- */

    public List<Conflict> detectConflicts(int week, int year) throws SQLException {
        ScheduleDAO scheduleDAO = new ScheduleDAO();
        List<ScheduleEntry> schedule = scheduleDAO.getByWeek(week, year);
        List<Conflict> detected = detectAllConflicts(schedule);

        // Persist detected conflicts if they don't already exist
        for (Conflict c : detected) {
            try {
                conflictDAO.insertConflict(c);
            } catch (SQLException e) {
                logger.warn("Could not persist conflict: {}", e.getMessage());
            }
        }

        return detected;
    }

    public List<Conflict> getUnresolvedConflicts() throws SQLException {
        return conflictDAO.getUnresolvedConflicts();
    }

    public List<Conflict> getAllConflicts() throws SQLException {
        return conflictDAO.getAllConflicts();
    }

    public void resolveConflict(int id) throws SQLException {
        conflictDAO.resolveConflict(id);
    }

    public boolean deleteConflict(int id) throws SQLException {
        return conflictDAO.deleteConflict(id);
    }
}
