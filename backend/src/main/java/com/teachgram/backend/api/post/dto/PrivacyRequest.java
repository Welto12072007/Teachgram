package com.teachgram.backend.api.post.dto;

import jakarta.validation.constraints.NotNull;

public record PrivacyRequest(@NotNull Boolean isPrivate) {}
