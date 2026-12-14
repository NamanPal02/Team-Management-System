package com.teamflow.dto;

import com.teamflow.enums.Priority;
import com.teamflow.enums.TaskStatus;
import java.time.LocalDate;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Priority priority,
        LocalDate dueDate,
        Long projectId,
        String projectName,
        Long assignedToId,
        String assignedToName
) {
}