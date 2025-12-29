package com.trainingcenter.servlet;

import com.trainingcenter.dao.StudentDAO;
import com.trainingcenter.model.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet for Student CRUD operations
 */
@WebServlet("/api/students/*")
public class StudentServlet extends BaseServlet {
    private static final Logger logger = LoggerFactory.getLogger(StudentServlet.class);
    private final StudentDAO studentDAO;

    public StudentServlet() {
        this.studentDAO = new StudentDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        enableCORS(resp);
        
        try {
            String pathInfo = req.getPathInfo();
            
            if (pathInfo == null || pathInfo.equals("/")) {
                // Get all students
                List<Student> students = studentDAO.getAll();
                sendSuccess(resp, "Students retrieved successfully", students);
            } else {
                // Get student by ID
                int id = Integer.parseInt(pathInfo.substring(1));
                Student student = studentDAO.getById(id);
                
                if (student != null) {
                    sendSuccess(resp, "Student retrieved successfully", student);
                } else {
                    sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Student not found");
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
            Student student = gson.fromJson(req.getReader(), Student.class);
            int id = studentDAO.create(student);
            student.setId(id);
            
            resp.setStatus(HttpServletResponse.SC_CREATED);
            sendSuccess(resp, "Student created successfully", student);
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
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Student ID required");
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            Student student = gson.fromJson(req.getReader(), Student.class);
            student.setId(id);
            
            boolean updated = studentDAO.update(student);
            
            if (updated) {
                sendSuccess(resp, "Student updated successfully", student);
            } else {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Student not found");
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
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Student ID required");
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            boolean deleted = studentDAO.delete(id);
            
            if (deleted) {
                sendSuccess(resp, "Student deleted successfully", null);
            } else {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Student not found");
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
