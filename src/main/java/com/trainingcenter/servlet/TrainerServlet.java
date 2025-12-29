package com.trainingcenter.servlet;

import com.trainingcenter.dao.TrainerDAO;
import com.trainingcenter.model.Trainer;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

/**
 * REST API for Trainer management
 */
@WebServlet("/api/trainers/*")
public class TrainerServlet extends BaseServlet {
    private final TrainerDAO trainerDAO = new TrainerDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        enableCORS(response);
        
        try {
            String pathInfo = request.getPathInfo();
            
            if (pathInfo == null || pathInfo.equals("/")) {
                // Get all trainers
                List<Trainer> trainers = trainerDAO.getAll();
                sendSuccess(response, "Trainers retrieved successfully", trainers);
            } else {
                // Get specific trainer
                int id = Integer.parseInt(pathInfo.substring(1));
                Trainer trainer = trainerDAO.getById(id);
                
                if (trainer != null) {
                    sendSuccess(response, "Trainer retrieved successfully", trainer);
                } else {
                    sendError(response, HttpServletResponse.SC_NOT_FOUND, "Trainer not found");
                }
            }
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        enableCORS(response);
        
        try {
            String body = readRequestBody(request);
            Trainer trainer = gson.fromJson(body, Trainer.class);
            
            int id = trainerDAO.create(trainer);
            trainer.setId(id);
            
            sendSuccess(response, "Trainer created successfully", trainer);
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        enableCORS(response);
        
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Trainer ID required");
                return;
            }
            
            int id = Integer.parseInt(pathInfo.substring(1));
            String body = readRequestBody(request);
            Trainer trainer = gson.fromJson(body, Trainer.class);
            trainer.setId(id);
            
            boolean updated = trainerDAO.update(trainer);
            
            if (updated) {
                sendSuccess(response, "Trainer updated successfully", trainer);
            } else {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "Trainer not found");
            }
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        enableCORS(response);
        
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.equals("/")) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Trainer ID required");
                return;
            }
            
            int id = Integer.parseInt(pathInfo.substring(1));
            boolean deleted = trainerDAO.delete(id);
            
            if (deleted) {
                sendSuccess(response, "Trainer deleted successfully", null);
            } else {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "Trainer not found");
            }
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response) {
        enableCORS(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }

    private String readRequestBody(HttpServletRequest request) throws IOException {
        StringBuilder buffer = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            buffer.append(line);
        }
        return buffer.toString();
    }
}
