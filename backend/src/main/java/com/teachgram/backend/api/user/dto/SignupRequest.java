package com.teachgram.backend.api.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignupRequest(
    @NotBlank @Size(max = 120) String name,
    @NotBlank @Size(max = 60) String userName,
    @NotBlank @Pattern(regexp = ".+@.+", message = "E-mail deve conter @") @Size(max = 160) String mail,
    @NotBlank @Size(min = 6, max = 100) String password,
    @Size(max = 30) String phone,
    @Size(max = 500) String bio,
    @Size(max = 1000) String profileLink
) {}
