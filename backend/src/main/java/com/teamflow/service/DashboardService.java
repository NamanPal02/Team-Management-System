package com.teamflow.service;

import com.teamflow.dto.DashboardResponse;
import com.teamflow.dto.TaskResponse;
import com.teamflow.enums.TaskStatus;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final TeamService teamService;
    private final ProjectService projectService;
    private final TaskService taskService;

    public DashboardService(
            TeamService teamService,
            ProjectService projectService,
            TaskService taskService) {

        this.teamService = teamService;
        this.projectService = projectService;
        this.taskService = taskService;
    }

    public DashboardResponse getDashboard() {

        List<TaskResponse> tasks = taskService.getAllTasks();

        long todo = tasks.stream()
                .filter(task -> task.status() == TaskStatus.TODO)
                .count();

        long inProgress = tasks.stream()
                .filter(task -> task.status() == TaskStatus.IN_PROGRESS)
                .count();

        long completed = tasks.stream()
                .filter(task -> task.status() == TaskStatus.COMPLETED)
                .count();

        long unassigned = tasks.stream()
                .filter(task -> task.assignedToId() == null)
                .count();

        return new DashboardResponse(
                teamService.getAllTeams().size(),
                projectService.getAllProjects().size(),
                tasks.size(),
                todo,
                inProgress,
                completed,
                unassigned
        );
    }
}