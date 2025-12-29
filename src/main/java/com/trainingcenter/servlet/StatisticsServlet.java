package com.trainingcenter.servlet;

import com.trainingcenter.dao.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Servlet for statistics and analytics
 */
@WebServlet("/api/statistics/*")
public class StatisticsServlet extends BaseServlet {
    private static final Logger logger = LoggerFactory.getLogger(StatisticsServlet.class);
    private final ScheduleDAO scheduleDAO;
    private final RoomDAO roomDAO;
    private final SessionDAO sessionDAO;

    public StatisticsServlet() {
        this.scheduleDAO = new ScheduleDAO();
        this.roomDAO = new RoomDAO();
        this.sessionDAO = new SessionDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String type = req.getParameter("type");
            
            if ("room-usage".equals(type)) {
                // Get room utilization statistics
                int week = Integer.parseInt(req.getParameter("week"));
                int year = Integer.parseInt(req.getParameter("year"));
                
                Map<String, Object> stats = calculateRoomUsage(week, year);
                sendSuccess(resp, "Room usage statistics retrieved", stats);
                
            } else if ("preference-satisfaction".equals(type)) {
                // Get preference satisfaction rate
                int week = Integer.parseInt(req.getParameter("week"));
                int year = Integer.parseInt(req.getParameter("year"));
                
                Map<String, Object> stats = calculatePreferenceSatisfaction(week, year);
                sendSuccess(resp, "Preference satisfaction statistics retrieved", stats);
                
            } else if ("conflicts".equals(type)) {
                // Get conflict statistics
                int week = Integer.parseInt(req.getParameter("week"));
                int year = Integer.parseInt(req.getParameter("year"));
                
                Map<String, Object> stats = calculateConflictStats(week, year);
                sendSuccess(resp, "Conflict statistics retrieved", stats);
                
            } else {
                // Get all statistics
                Map<String, Object> allStats = new HashMap<>();
                allStats.put("totalTrainers", new TrainerDAO().getAll().size());
                allStats.put("totalStudents", new StudentDAO().getAll().size());
                allStats.put("totalRooms", roomDAO.getAll().size());
                allStats.put("totalSessions", sessionDAO.getAll().size());
                allStats.put("totalMaterials", new MaterialDAO().getAll().size());
                
                sendSuccess(resp, "General statistics retrieved", allStats);
            }
        } catch (SQLException e) {
            logger.error("Database error in doGet", e);
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid parameter format");
        }
    }

    private Map<String, Object> calculateRoomUsage(int week, int year) throws SQLException {
        Map<String, Object> stats = new HashMap<>();
        
        // Get total available time slots
        int totalSlots = 20; // 5 days * 4 slots per day
        
        // Get scheduled slots per room
        Map<Integer, Integer> roomUsage = scheduleDAO.getRoomUsageByWeek(week, year);
        
        stats.put("totalSlots", totalSlots);
        stats.put("roomUsage", roomUsage);
        
        // Calculate average utilization
        double avgUtilization = roomUsage.values().stream()
            .mapToInt(Integer::intValue)
            .average()
            .orElse(0.0);
        
        stats.put("averageUtilization", avgUtilization / totalSlots * 100);
        
        return stats;
    }

    private Map<String, Object> calculatePreferenceSatisfaction(int week, int year) throws SQLException {
        Map<String, Object> stats = new HashMap<>();
        
        // Get total scheduled sessions
        int totalSessions = scheduleDAO.getScheduledSessionCount(week, year);
        
        // Get sessions matching trainer preferences
        int satisfiedSessions = scheduleDAO.getPreferenceSatisfiedCount(week, year);
        
        stats.put("totalSessions", totalSessions);
        stats.put("satisfiedSessions", satisfiedSessions);
        
        double satisfactionRate = totalSessions > 0 
            ? (double) satisfiedSessions / totalSessions * 100 
            : 0.0;
        
        stats.put("satisfactionRate", satisfactionRate);
        
        return stats;
    }

    private Map<String, Object> calculateConflictStats(int week, int year) throws SQLException {
        Map<String, Object> stats = new HashMap<>();
        
        // Get conflict counts by type
        Map<String, Integer> conflictsByType = scheduleDAO.getConflictCountsByType(week, year);
        
        stats.put("conflictsByType", conflictsByType);
        
        int totalConflicts = conflictsByType.values().stream()
            .mapToInt(Integer::intValue)
            .sum();
        
        stats.put("totalConflicts", totalConflicts);
        
        return stats;
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) {
        enableCORS(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }
}
