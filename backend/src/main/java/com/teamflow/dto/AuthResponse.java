package com.teamflow.dto;

public record AuthResponse (
        String token,
        UserResponse user
)
{
}
