package com.teamflow.dto;

public record TeamResponse (
        Long id,
        String name,
        String description,
        Long managerId,
        String managerName
){
}
