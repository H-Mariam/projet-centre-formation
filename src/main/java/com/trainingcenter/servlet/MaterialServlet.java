package com.trainingcenter.servlet;

import com.trainingcenter.dao.MaterialDAO;
import com.trainingcenter.model.Material;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet for Material CRUD operations
 */
@WebServlet("/api/materials/*")
public class MaterialServlet extends BaseServlet {
    private static final Logger logger = LoggerFactory.getLogger(MaterialServlet.class);
    private final MaterialDAO materialDAO;

    public MaterialServlet() {
        this.materialDAO = new MaterialDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String pathInfo = req.getPathInfo();
            
            if (pathInfo == null || pathInfo.equals("/")) {
                List<Material> materials = materialDAO.getAll();
                sendSuccess(resp, "Materials retrieved successfully", materials);
            } else {
                int id = Integer.parseInt(pathInfo.substring(1));
                Material material = materialDAO.getById(id);
                
                if (material != null) {
                    sendSuccess(resp, "Material retrieved successfully", material);
                } else {
                    sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Material not found");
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
            Material material = gson.fromJson(req.getReader(), Material.class);
            int id = materialDAO.create(material);
            material.setId(id);
            
            resp.setStatus(HttpServletResponse.SC_CREATED);
            sendSuccess(resp, "Material created successfully", material);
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
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Material ID required");
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            Material material = gson.fromJson(req.getReader(), Material.class);
            material.setId(id);
            
            boolean updated = materialDAO.update(material);
            
            if (updated) {
                sendSuccess(resp, "Material updated successfully", material);
            } else {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Material not found");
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
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Material ID required");
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            boolean deleted = materialDAO.delete(id);
            
            if (deleted) {
                sendSuccess(resp, "Material deleted successfully", null);
            } else {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Material not found");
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
