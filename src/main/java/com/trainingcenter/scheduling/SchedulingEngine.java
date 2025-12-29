package com.trainingcenter.scheduling;

import com.trainingcenter.dao.*;
import com.trainingcenter.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core scheduling engine using greedy heuristic + local search optimization
 * Implements constraint satisfaction and preference optimization
 */
public class SchedulingEngine {
    private static final Logger logger = LoggerFactory.getLogger(SchedulingEngine.class);
    
    private final SessionDAO sessionDAO;
    private final TimeSlotDAO timeSlotDAO;
    private final ScheduleDAO scheduleDAO;
    private final ConflictDetector conflictDetector;
    private final ConstraintValidator constraintValidator;
    
    private static final int MAX_ITERATIONS = 1000;
    private static final int TABU_LIST_SIZE = 50;

    public SchedulingEngine() {
        this.sessionDAO = new SessionDAO();
        this.timeSlotDAO = new TimeSlotDAO();
        this.scheduleDAO = new ScheduleDAO();
        this.conflictDetector = new ConflictDetector();
        this.constraintValidator = new ConstraintValidator();
    }

    /**
     * Generate optimized schedule for a specific week
     */
    public ScheduleResult generateSchedule(int weekNumber, int year) throws SQLException {
        logger.info("Starting schedule generation for week {}/{}", weekNumber, year);
        
        // Clear existing schedule for this week
        scheduleDAO.clearWeek(weekNumber, year);
        
        // Get all sessions and time slots
        List<TrainingSession> sessions = sessionDAO.getAll();
        List<TimeSlot> timeSlots = timeSlotDAO.getAll();
        
        // Phase 1: Greedy initial assignment
        List<ScheduleEntry> initialSchedule = greedyInitialAssignment(sessions, timeSlots, weekNumber, year);
        
        // Phase 2: Local search optimization
        List<ScheduleEntry> optimizedSchedule = localSearchOptimization(initialSchedule, weekNumber, year);
        
        // Phase 3: Save schedule to database
        for (ScheduleEntry entry : optimizedSchedule) {
            scheduleDAO.create(entry);
        }
        
        // Detect and log conflicts
        List<Conflict> conflicts = conflictDetector.detectAllConflicts(optimizedSchedule);
        
        // Calculate statistics
        ScheduleResult result = new ScheduleResult();
        result.setScheduleEntries(optimizedSchedule);
        result.setConflicts(conflicts);
        result.setWeekNumber(weekNumber);
        result.setYear(year);
        result.setTotalSessions(sessions.size());
        result.setScheduledSessions(optimizedSchedule.size());
        result.setConflictCount(conflicts.size());
        
        logger.info("Schedule generation completed: {}/{} sessions scheduled, {} conflicts detected",
                   optimizedSchedule.size(), sessions.size(), conflicts.size());
        
        return result;
    }

    /**
     * Phase 1: Greedy constructive heuristic
     * Assigns sessions to time slots based on constraints
     */
    private List<ScheduleEntry> greedyInitialAssignment(List<TrainingSession> sessions, 
                                                        List<TimeSlot> timeSlots,
                                                        int weekNumber, int year) {
        List<ScheduleEntry> schedule = new ArrayList<>();
        Set<Integer> usedTimeSlots = new HashSet<>();
        
        // Sort sessions by priority (e.g., by number of students, duration)
        List<TrainingSession> sortedSessions = sessions.stream()
            .sorted(Comparator.comparingInt(s -> -s.getStudents().size()))
            .collect(Collectors.toList());
        
        for (TrainingSession session : sortedSessions) {
            TimeSlot bestSlot = findBestTimeSlot(session, timeSlots, schedule, usedTimeSlots);
            
            if (bestSlot != null) {
                ScheduleEntry entry = new ScheduleEntry(session.getId(), bestSlot.getId(), weekNumber, year);
                entry.setSession(session);
                entry.setTimeSlot(bestSlot);
                schedule.add(entry);
                usedTimeSlots.add(bestSlot.getId());
                
                logger.debug("Assigned session '{}' to {}", session.getTitle(), bestSlot);
            } else {
                logger.warn("Could not find suitable time slot for session '{}'", session.getTitle());
            }
        }
        
        return schedule;
    }

    /**
     * Find the best time slot for a session based on constraints
     */
    private TimeSlot findBestTimeSlot(TrainingSession session, List<TimeSlot> timeSlots,
                                     List<ScheduleEntry> currentSchedule, Set<Integer> usedTimeSlots) {
        TimeSlot bestSlot = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        
        for (TimeSlot slot : timeSlots) {
            // Skip already used slots (for simplicity in greedy phase)
            if (usedTimeSlots.contains(slot.getId())) {
                continue;
            }
            
            // Create temporary entry for validation
            ScheduleEntry tempEntry = new ScheduleEntry(session.getId(), slot.getId(), 0, 0);
            tempEntry.setSession(session);
            tempEntry.setTimeSlot(slot);
            
            // Check hard constraints
            if (!constraintValidator.isValid(tempEntry, currentSchedule)) {
                continue;
            }
            
            // Calculate score based on preferences and soft constraints
            double score = calculateSlotScore(session, slot);
            
            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }
        
        return bestSlot;
    }

    /**
     * Calculate score for a session-slot assignment
     * Higher score = better match with preferences
     */
    private double calculateSlotScore(TrainingSession session, TimeSlot slot) {
        double score = 0.0;
        
        // Base score: prefer earlier time slots
        score += (20 - slot.getId()) * 0.1;
        
        // Trainer preference (would need to load from DB in real implementation)
        // For now, simple heuristic: morning slots preferred
        if (slot.getStartTime().toString().startsWith("08") || 
            slot.getStartTime().toString().startsWith("10")) {
            score += 5.0;
        }
        
        // Room capacity match
        if (session.getRoom() != null) {
            int studentsCount = session.getStudents().size();
            int roomCapacity = session.getRoom().getCapacity();
            if (studentsCount <= roomCapacity) {
                // Prefer rooms that are not too oversized
                double utilizationRatio = (double) studentsCount / roomCapacity;
                score += utilizationRatio * 3.0;
            }
        }
        
        return score;
    }

    /**
     * Phase 2: Local search with tabu search elements
     * Improves initial solution by swapping assignments
     */
    private List<ScheduleEntry> localSearchOptimization(List<ScheduleEntry> initialSchedule,
                                                        int weekNumber, int year) {
        List<ScheduleEntry> currentSchedule = new ArrayList<>(initialSchedule);
        List<ScheduleEntry> bestSchedule = new ArrayList<>(initialSchedule);
        
        double currentScore = evaluateSchedule(currentSchedule);
        double bestScore = currentScore;
        
        Queue<String> tabuList = new LinkedList<>();
        Random random = new Random();
        
        for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
            // Try random swap
            if (currentSchedule.size() < 2) break;
            
            int idx1 = random.nextInt(currentSchedule.size());
            int idx2 = random.nextInt(currentSchedule.size());
            
            if (idx1 == idx2) continue;
            
            // Create swap move identifier
            String move = idx1 + "-" + idx2;
            
            // Skip if move is tabu
            if (tabuList.contains(move)) continue;
            
            // Perform swap
            ScheduleEntry entry1 = currentSchedule.get(idx1);
            ScheduleEntry entry2 = currentSchedule.get(idx2);
            
            int tempSlot = entry1.getTimeSlotId();
            entry1.setTimeSlotId(entry2.getTimeSlotId());
            entry2.setTimeSlotId(tempSlot);
            
            // Evaluate new solution
            double newScore = evaluateSchedule(currentSchedule);
            
            // Accept if better or with probability (simulated annealing element)
            if (newScore > currentScore || random.nextDouble() < 0.1) {
                currentScore = newScore;
                
                // Update best if improved
                if (newScore > bestScore) {
                    bestScore = newScore;
                    bestSchedule = new ArrayList<>(currentSchedule);
                    logger.debug("Iteration {}: New best score = {}", iteration, bestScore);
                }
                
                // Add to tabu list
                tabuList.offer(move);
                if (tabuList.size() > TABU_LIST_SIZE) {
                    tabuList.poll();
                }
            } else {
                // Revert swap
                tempSlot = entry1.getTimeSlotId();
                entry1.setTimeSlotId(entry2.getTimeSlotId());
                entry2.setTimeSlotId(tempSlot);
            }
        }
        
        logger.info("Optimization completed: initial score = {}, final score = {}", 
                   evaluateSchedule(initialSchedule), bestScore);
        
        return bestSchedule;
    }

    /**
     * Evaluate overall schedule quality
     * Higher score = better schedule
     */
    private double evaluateSchedule(List<ScheduleEntry> schedule) {
        double score = 0.0;
        
        // Penalty for conflicts
        List<Conflict> conflicts = conflictDetector.detectAllConflicts(schedule);
        score -= conflicts.size() * 100.0;
        
        // Reward for constraint satisfaction
        long validEntries = schedule.stream()
            .filter(entry -> constraintValidator.isValid(entry, schedule))
            .count();
        score += validEntries * 10.0;
        
        // Reward for preference satisfaction
        for (ScheduleEntry entry : schedule) {
            if (entry.getSession() != null && entry.getTimeSlot() != null) {
                score += calculateSlotScore(entry.getSession(), entry.getTimeSlot());
            }
        }
        
        return score;
    }

    /**
     * Result object for schedule generation
     */
    public static class ScheduleResult {
        private List<ScheduleEntry> scheduleEntries;
        private List<Conflict> conflicts;
        private int weekNumber;
        private int year;
        private int totalSessions;
        private int scheduledSessions;
        private int conflictCount;

        // Getters and setters
        public List<ScheduleEntry> getScheduleEntries() { return scheduleEntries; }
        public void setScheduleEntries(List<ScheduleEntry> scheduleEntries) { this.scheduleEntries = scheduleEntries; }
        
        public List<Conflict> getConflicts() { return conflicts; }
        public void setConflicts(List<Conflict> conflicts) { this.conflicts = conflicts; }
        
        public int getWeekNumber() { return weekNumber; }
        public void setWeekNumber(int weekNumber) { this.weekNumber = weekNumber; }
        
        public int getYear() { return year; }
        public void setYear(int year) { this.year = year; }
        
        public int getTotalSessions() { return totalSessions; }
        public void setTotalSessions(int totalSessions) { this.totalSessions = totalSessions; }
        
        public int getScheduledSessions() { return scheduledSessions; }
        public void setScheduledSessions(int scheduledSessions) { this.scheduledSessions = scheduledSessions; }
        
        public int getConflictCount() { return conflictCount; }
        public void setConflictCount(int conflictCount) { this.conflictCount = conflictCount; }
    }
}
