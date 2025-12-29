package com.trainingcenter.servlet;

import com.trainingcenter.scheduling.SchedulingEngine;
import com.trainingcenter.dao.ScheduleDAO;
import com.trainingcenter.model.ScheduleEntry;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Calendar;
import java.util.List;

/**
 * REST API for Schedule management and generation
 */
@WebServlet("/api/schedule/*")
public class ScheduleServlet extends BaseServlet {
    private final ScheduleDAO scheduleDAO = new ScheduleDAO();
    private final SchedulingEngine schedulingEngine = new SchedulingEngine();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        enableCORS(response);
        
        try {
            String weekParam = request.getParameter("week");
            String yearParam = request.getParameter("year");
            
            int weekNumber = weekParam != null ? Integer.parseInt(weekParam) : getCurrentWeek();
            int year = yearParam != null ? Integer.parseInt(yearParam) : getCurrentYear();
            
            List<ScheduleEntry> schedule = scheduleDAO.getByWeek(weekNumber, year);
            sendSuccess(response, "Schedule retrieved successfully", schedule);
            
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        enableCORS(response);
        
        try {
            String action = request.getParameter("action");
            
            if ("generate".equals(action)) {
                // Generate new schedule
                String weekParam = request.getParameter("week");
                String yearParam = request.getParameter("year");
                
                int weekNumber = weekParam != null ? Integer.parseInt(weekParam) : getCurrentWeek();
                int year = yearParam != null ? Integer.parseInt(yearParam) : getCurrentYear();
                
                SchedulingEngine.ScheduleResult result = schedulingEngine.generateSchedule(weekNumber, year);
                sendSuccess(response, "Schedule generated successfully", result);
                
            } else {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid action");
            }
            
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        enableCORS(response);
        
        try {
            String weekParam = request.getParameter("week");
            String yearParam = request.getParameter("year");
            
            if (weekParam == null || yearParam == null) {
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Week and year required");
                return;
            }
            
            int weekNumber = Integer.parseInt(weekParam);
            int year = Integer.parseInt(yearParam);
            
            scheduleDAO.clearWeek(weekNumber, year);
            sendSuccess(response, "Schedule cleared successfully", null);
            
        } catch (Exception e) {
            sendError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response) {
        enableCORS(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }

    private int getCurrentWeek() {
        Calendar calendar = Calendar.getInstance();
        return calendar.get(Calendar.WEEK_OF_YEAR);
    }

    private int getCurrentYear() {
        Calendar calendar = Calendar.getInstance();
        return calendar.get(Calendar.YEAR);
    }
}
