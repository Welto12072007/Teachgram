package com.teachgram.backend.api.auth.dto;

public record AuthResponse(
    String token,
    Long userId,
    String userName,
    String name
) {}
