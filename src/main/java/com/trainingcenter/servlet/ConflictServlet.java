package com.trainingcenter.servlet;

import com.trainingcenter.scheduling.ConflictDetector;
import com.trainingcenter.model.Conflict;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet for conflict detection and management
 */
@WebServlet("/api/conflicts/*")
public class ConflictServlet extends BaseServlet {
    private static final Logger logger = LoggerFactory.getLogger(ConflictServlet.class);
    private final ConflictDetector conflictDetector;

    public ConflictServlet() {
        this.conflictDetector = new ConflictDetector();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String action = req.getParameter("action");
            
            if ("detect".equals(action)) {
                // Detect conflicts for a specific week
                int week = Integer.parseInt(req.getParameter("week"));
                int year = Integer.parseInt(req.getParameter("year"));
                
                List<Conflict> conflicts = conflictDetector.detectConflicts(week, year);
                sendSuccess(resp, "Conflicts detected", conflicts);
                
            } else if ("unresolved".equals(action)) {
                // Get all unresolved conflicts
                List<Conflict> conflicts = conflictDetector.getUnresolvedConflicts();
                sendSuccess(resp, "Unresolved conflicts retrieved", conflicts);
                
            } else {
                // Get all conflicts
                List<Conflict> conflicts = conflictDetector.getAllConflicts();
                sendSuccess(resp, "All conflicts retrieved", conflicts);
            }
        } catch (SQLException e) {
            logger.error("Database error in doGet", e);
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid parameter format");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String action = req.getParameter("action");
            
            if ("resolve".equals(action)) {
                // Mark conflict as resolved
                int conflictId = Integer.parseInt(req.getParameter("conflictId"));
                
                conflictDetector.resolveConflict(conflictId);
                sendSuccess(resp, "Conflict marked as resolved", null);
                
            } else {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid action");
            }
        } catch (SQLException e) {
            logger.error("Database error in doPost", e);
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid parameter format");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String pathInfo = req.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Conflict ID required");
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            boolean deleted = conflictDetector.deleteConflict(id);
            
            if (deleted) {
                sendSuccess(resp, "Conflict deleted successfully", null);
            } else {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Conflict not found");
            }
        } catch (SQLException e) {
            logger.error("Database error in doDelete", e);
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID format");
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) {
        enableCORS(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }
}
