package com.teamflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TeamRequest (
    @NotBlank(message = "Team name is required")
    String name,

    String description,

    @NotNull(message = "Manager id is required")
    @Positive
    Long managerId){
}
