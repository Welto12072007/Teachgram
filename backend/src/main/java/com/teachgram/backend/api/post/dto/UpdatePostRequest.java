package com.teachgram.backend.api.post.dto;

import jakarta.validation.constraints.Size;

public record UpdatePostRequest(
    @Size(max = 50) String title,
    @Size(max = 200) String description,
    @Size(max = 1000) String photoLink,
    @Size(max = 1000) String videoLink,
    Boolean isPrivate
) {}
