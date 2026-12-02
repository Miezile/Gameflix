package com.gameflix.gameflix.dto;

public record AuthResponse(
        String token,
        String username,
        String message
) {}

