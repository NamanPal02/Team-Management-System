package com.teamflow.dto;

import com.teamflow.enums.Priority;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record TaskRequest(

        @NotBlank(message = "Task title is required")
        String title,

        String description,

        @NotNull(message = "Priority is required")
        Priority priority,

        LocalDate dueDate,

        @NotNull(message = "Project ID is required")
        @Positive
        Long projectId

) {
}