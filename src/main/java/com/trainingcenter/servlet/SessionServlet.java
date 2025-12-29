package com.trainingcenter.servlet;

import com.trainingcenter.dao.SessionDAO;
import com.trainingcenter.model.TrainingSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet for Training Session CRUD operations and enrollment
 */
@WebServlet("/api/sessions/*")
public class SessionServlet extends BaseServlet {
    private static final Logger logger = LoggerFactory.getLogger(SessionServlet.class);
    private final SessionDAO sessionDAO;

    public SessionServlet() {
        this.sessionDAO = new SessionDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String pathInfo = req.getPathInfo();
            
            if (pathInfo == null || pathInfo.equals("/")) {
                List<TrainingSession> sessions = sessionDAO.getAll();
                sendSuccess(resp, "Sessions retrieved successfully", sessions);
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                TrainingSession session = sessionDAO.getById(id);
                
                if (session != null) {
                    sendSuccess(resp, "Session retrieved successfully", session);
                } else {
                    sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Session not found");
                }
            }
        } catch (SQLException e) {
            logger.error("Database error in doGet", e);
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID format");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String action = req.getParameter("action");
            
            if ("enroll".equals(action)) {
                // Enroll student in session
                int sessionId = Integer.parseInt(req.getParameter("sessionId"));
                int studentId = Integer.parseInt(req.getParameter("studentId"));
                
                sessionDAO.enrollStudent(sessionId, studentId);
                sendSuccess(resp, "Student enrolled successfully", null);
                
            } else if ("addMaterial".equals(action)) {
                // Add material to session
                int sessionId = Integer.parseInt(req.getParameter("sessionId"));
                int materialId = Integer.parseInt(req.getParameter("materialId"));
                int quantity = Integer.parseInt(req.getParameter("quantity"));
                
                sessionDAO.addMaterial(sessionId, materialId, quantity);
                sendSuccess(resp, "Material added successfully", null);
                
            } else {
                // Create new session
                TrainingSession session = gson.fromJson(req.getReader(), TrainingSession.class);
                int id = sessionDAO.create(session);
                session.setId(id);
                
                resp.setStatus(HttpServletResponse.SC_CREATED);
                sendSuccess(resp, "Session created successfully", session);
            }
        } catch (SQLException e) {
            logger.error("Database error in doPost", e);
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid parameter format");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String pathInfo = req.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Session ID required");
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            TrainingSession session = gson.fromJson(req.getReader(), TrainingSession.class);
            session.setId(id);
            
            boolean updated = sessionDAO.update(session);
            
            if (updated) {
                sendSuccess(resp, "Session updated successfully", session);
            } else {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Session not found");
            }
        } catch (SQLException e) {
            logger.error("Database error in doPut", e);
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID format");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String action = req.getParameter("action");
            
            if ("unenroll".equals(action)) {
                // Unenroll student from session
                int sessionId = Integer.parseInt(req.getParameter("sessionId"));
                int studentId = Integer.parseInt(req.getParameter("studentId"));
                
                sessionDAO.unenrollStudent(sessionId, studentId);
                sendSuccess(resp, "Student unenrolled successfully", null);
                
            } else if ("removeMaterial".equals(action)) {
                // Remove material from session
                int sessionId = Integer.parseInt(req.getParameter("sessionId"));
                int materialId = Integer.parseInt(req.getParameter("materialId"));
                
                sessionDAO.removeMaterial(sessionId, materialId);
                sendSuccess(resp, "Material removed successfully", null);
                
            } else {
                // Delete session
                String pathInfo = req.getPathInfo();
                if (pathInfo == null || pathInfo.equals("/")) {
                    sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Session ID required");
                    return;
                }

                int id = Integer.parseInt(pathInfo.substring(1));
                boolean deleted = sessionDAO.delete(id);
                
                if (deleted) {
                    sendSuccess(resp, "Session deleted successfully", null);
                } else {
                    sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Session not found");
                }
            }
        } catch (SQLException e) {
            logger.error("Database error in doDelete", e);
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid parameter format");
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) {
        enableCORS(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }
}
