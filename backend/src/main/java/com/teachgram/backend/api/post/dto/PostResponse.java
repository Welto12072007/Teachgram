package com.teachgram.backend.api.post.dto;

import com.teachgram.backend.domain.post.Post;

import java.time.LocalDateTime;

public record PostResponse(
    Long id,
    String title,
    String description,
    String photoLink,
    String videoLink,
    Boolean isPrivate,
    Long likes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    Long userId,
    String userName,
    String userProfileLink
) {
    public static PostResponse from(Post p) {
        return new PostResponse(
            p.getId(),
            p.getTitle(),
            p.getDescription(),
            p.getPhotoLink(),
            p.getVideoLink(),
            p.getIsPrivate(),
            p.getLikes(),
            p.getCreatedAt(),
            p.getUpdatedAt(),
            p.getUser().getId(),
            p.getUser().getUserName(),
            p.getUser().getProfileLink()
        );
    }
}
