package com.teamflow.dto;

public record DashboardResponse(

        long totalTeams,
        long totalProjects,
        long totalTasks,
        long todoTasks,
        long inProgressTasks,
        long completedTasks,
        long unassignedTasks

) {
}