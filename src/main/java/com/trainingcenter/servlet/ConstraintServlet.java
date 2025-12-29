package com.trainingcenter.servlet;

import com.trainingcenter.dao.TrainerDAO;
import com.trainingcenter.dao.RoomDAO;
import com.trainingcenter.model.TrainerAvailability;
import com.trainingcenter.model.UnavailableSlot;
import com.trainingcenter.model.TimeSlot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet for managing constraints (trainer availability, room unavailability)
 */
@WebServlet("/api/constraints/*")
public class ConstraintServlet extends BaseServlet {
    private static final Logger logger = LoggerFactory.getLogger(ConstraintServlet.class);
    private final TrainerDAO trainerDAO;
    private final RoomDAO roomDAO;

    public ConstraintServlet() {
        this.trainerDAO = new TrainerDAO();
        this.roomDAO = new RoomDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String type = req.getParameter("type");
            
            if ("trainer-availability".equals(type)) {
                // Get trainer availability
                int trainerId = Integer.parseInt(req.getParameter("trainerId"));
                List<TrainerAvailability> availability = trainerDAO.getAvailability(trainerId);
                sendSuccess(resp, "Trainer availability retrieved", availability);
                
            } else if ("room-unavailability".equals(type)) {
                // Get room unavailable slots
                int roomId = Integer.parseInt(req.getParameter("roomId"));
                List<UnavailableSlot> unavailable = roomDAO.getUnavailableSlots(roomId);
                sendSuccess(resp, "Room unavailability retrieved", unavailable);
                
            } else {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Constraint type required");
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
            String type = req.getParameter("type");
            
            if ("trainer-availability".equals(type)) {
                // Add trainer availability
                TrainerAvailability availability = gson.fromJson(req.getReader(), TrainerAvailability.class);
                int id = trainerDAO.addAvailability(availability);
                availability.setId(id);
                
                resp.setStatus(HttpServletResponse.SC_CREATED);
                sendSuccess(resp, "Trainer availability added", availability);
                
            } else if ("room-unavailability".equals(type)) {
                // Add room unavailable slot
                UnavailableSlot slot = gson.fromJson(req.getReader(), UnavailableSlot.class);
                int id = roomDAO.addUnavailableSlot(slot);
                slot.setId(id);
                
                resp.setStatus(HttpServletResponse.SC_CREATED);
                sendSuccess(resp, "Room unavailability added", slot);
                
            } else {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Constraint type required");
            }
        } catch (SQLException e) {
            logger.error("Database error in doPost", e);
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String type = req.getParameter("type");
            String pathInfo = req.getPathInfo();
            
            if (pathInfo == null || pathInfo.equals("/")) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Constraint ID required");
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            
            if ("trainer-availability".equals(type)) {
                TrainerAvailability availability = gson.fromJson(req.getReader(), TrainerAvailability.class);
                availability.setId(id);
                
                boolean updated = trainerDAO.updateAvailability(availability);
                
                if (updated) {
                    sendSuccess(resp, "Trainer availability updated", availability);
                } else {
                    sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Availability not found");
                }
                
            } else if ("room-unavailability".equals(type)) {
                UnavailableSlot slot = gson.fromJson(req.getReader(), UnavailableSlot.class);
                slot.setId(id);
                
                boolean updated = roomDAO.updateUnavailableSlot(slot);
                
                if (updated) {
                    sendSuccess(resp, "Room unavailability updated", slot);
                } else {
                    sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Unavailable slot not found");
                }
                
            } else {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Constraint type required");
            }
        } catch (SQLException e) {
            logger.error("Database error in doPut", e);
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        } catch (NumberFormatException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid parameter format");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String type = req.getParameter("type");
            String pathInfo = req.getPathInfo();
            
            if (pathInfo == null || pathInfo.equals("/")) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Constraint ID required");
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            boolean deleted = false;
            
            if ("trainer-availability".equals(type)) {
                deleted = trainerDAO.deleteAvailability(id);
            } else if ("room-unavailability".equals(type)) {
                deleted = roomDAO.deleteUnavailableSlot(id);
            } else {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Constraint type required");
                return;
            }
            
            if (deleted) {
                sendSuccess(resp, "Constraint deleted successfully", null);
            } else {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Constraint not found");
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
