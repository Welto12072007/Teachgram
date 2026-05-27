package com.teachgram.backend.api.auth;

import com.teachgram.backend.api.auth.dto.AuthResponse;
import com.teachgram.backend.api.auth.dto.LoginRequest;
import com.teachgram.backend.common.ApiException;
import com.teachgram.backend.domain.user.User;
import com.teachgram.backend.domain.user.UserRepository;
import com.teachgram.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByUserNameAndDeletedFalse(req.userName())
            .orElseThrow(() -> ApiException.unauthorized("Usuário ou senha inválidos"));

        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw ApiException.unauthorized("Usuário ou senha inválidos");
        }

        String token = jwtService.generateToken(user.getId(), user.getUserName());
        return new AuthResponse(token, user.getId(), user.getUserName(), user.getName());
    }
}
