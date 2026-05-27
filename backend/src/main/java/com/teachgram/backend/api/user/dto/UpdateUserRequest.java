package com.teachgram.backend.api.user.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
    @Size(max = 120) String name,
    @Size(max = 60) String userName,
    @Pattern(regexp = ".+@.+", message = "E-mail deve conter @") @Size(max = 160) String mail,
    @Size(max = 30) String phone,
    @Size(max = 500) String bio,
    @Size(max = 1000) String profileLink,
    @Size(min = 6, max = 100) String password
) {}
