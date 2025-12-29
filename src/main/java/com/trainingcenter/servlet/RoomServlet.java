package com.trainingcenter.servlet;

import com.trainingcenter.dao.RoomDAO;
import com.trainingcenter.model.Room;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet for Room CRUD operations
 */
@WebServlet("/api/rooms/*")
public class RoomServlet extends BaseServlet {
    private static final Logger logger = LoggerFactory.getLogger(RoomServlet.class);
    private final RoomDAO roomDAO;

    public RoomServlet() {
        this.roomDAO = new RoomDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String pathInfo = req.getPathInfo();
            
            if (pathInfo == null || pathInfo.equals("/")) {
                List<Room> rooms = roomDAO.getAll();
                sendSuccess(resp, "Rooms retrieved successfully", rooms);
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                Room room = roomDAO.getById(id);
                
                if (room != null) {
                    sendSuccess(resp, "Room retrieved successfully", room);
                } else {
                    sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Room not found");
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
            Room room = gson.fromJson(req.getReader(), Room.class);
            int id = roomDAO.create(room);
            room.setId(id);
            
            resp.setStatus(HttpServletResponse.SC_CREATED);
            sendSuccess(resp, "Room created successfully", room);
        } catch (SQLException e) {
            logger.error("Database error in doPost", e);
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database error: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String pathInfo = req.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Room ID required");
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            Room room = gson.fromJson(req.getReader(), Room.class);
            room.setId(id);
            
            boolean updated = roomDAO.update(room);
            
            if (updated) {
                sendSuccess(resp, "Room updated successfully", room);
            } else {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Room not found");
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
            String pathInfo = req.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Room ID required");
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            boolean deleted = roomDAO.delete(id);
            
            if (deleted) {
                sendSuccess(resp, "Room deleted successfully", null);
            } else {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Room not found");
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
