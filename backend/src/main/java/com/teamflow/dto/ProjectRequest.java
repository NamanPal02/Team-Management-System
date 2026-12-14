package com.teamflow.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ProjectRequest(

        @NotBlank(message = "Project name is required")
        String name,

        String description,

        LocalDate startDate,

        LocalDate endDate,

        @NotNull(message = "Team ID is required")
        @Positive
        Long teamId

) {
}
