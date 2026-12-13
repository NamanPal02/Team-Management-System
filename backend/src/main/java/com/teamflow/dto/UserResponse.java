package com.teamflow.dto;

import com.teamflow.enums.Role;
public record UserResponse(
        Long id,
        String name,
        String email,
        Role role
) {
}
