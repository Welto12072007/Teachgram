package com.teachgram.backend.security;

import com.teachgram.backend.common.ApiException;
import com.teachgram.backend.domain.user.User;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AuthUtils {
    private AuthUtils() {}

    public static User currentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication() == null
            ? null
            : SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof User user)) {
            throw ApiException.unauthorized("Não autenticado");
        }
        return user;
    }
}
