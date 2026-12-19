package com.Ragnor.genai_assistant;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class CompanyTools {

    @Tool(description = "Get today's current date and day of the week in IST.")
    public String getCurrentDateAndDay() {
        LocalDate today = LocalDate.now();
        return "Today is " + today.getDayOfWeek() + ", " + today;
    }

    @Tool(description = "Check the remaining paid leave balance for an employee by their employee ID.")
    public String getLeaveBalance(
            @ToolParam(description = "Employee ID such as EMP101 or EMP102") String employeeId) {
        // Simulated database lookup (later you can swap this for a real MySQL query!)
        return switch (employeeId.toUpperCase()) {
            case "EMP101" -> "Employee EMP101 (Ajay) has 18 paid leave days remaining out of 26.";
            case "EMP102" -> "Employee EMP102 (Priya) has 12 paid leave days remaining out of 26.";
            default -> "No employee found with ID: " + employeeId;
        };
    }

    @Tool(description = "Check if production deployments are currently allowed on a given day.")
    public String checkDeployWindow(
            @ToolParam(description = "Day of the week such as Monday or Friday") String dayOfWeek) {
        if ("FRIDAY".equalsIgnoreCase(dayOfWeek)) {
            return "Friday deployments are RESTRICTED and require VP approval.";
        }
        if ("SATURDAY".equalsIgnoreCase(dayOfWeek) || "SUNDAY".equalsIgnoreCase(dayOfWeek)) {
            return "Weekend deployments are NOT allowed.";
        }
        return dayOfWeek + " deployments are ALLOWED between 10:00 AM and 4:00 PM IST.";
    }
}