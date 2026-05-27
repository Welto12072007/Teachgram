package com.teachgram.backend.api.user.dto;

import com.teachgram.backend.domain.user.User;

public record UserResponse(
    Long id,
    String name,
    String userName,
    String mail,
    String phone,
    String bio,
    String profileLink
) {
    public static UserResponse from(User u) {
        return new UserResponse(
            u.getId(), u.getName(), u.getUserName(),
            u.getMail(), u.getPhone(), u.getBio(), u.getProfileLink()
        );
    }
}
