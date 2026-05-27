package com.teachgram.backend.api.user;

import com.teachgram.backend.api.auth.dto.AuthResponse;
import com.teachgram.backend.api.user.dto.SignupRequest;
import com.teachgram.backend.api.user.dto.UpdateUserRequest;
import com.teachgram.backend.api.user.dto.UserResponse;
import com.teachgram.backend.common.ApiException;
import com.teachgram.backend.domain.user.User;
import com.teachgram.backend.domain.user.UserRepository;
import com.teachgram.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse signup(SignupRequest req) {
        if (userRepository.existsByUserName(req.userName())) {
            throw ApiException.conflict("Nome de usuário já em uso");
        }
        if (userRepository.existsByMail(req.mail())) {
            throw ApiException.conflict("E-mail já cadastrado");
        }
        if (req.phone() != null && !req.phone().isBlank() && userRepository.existsByPhone(req.phone())) {
            throw ApiException.conflict("Telefone já cadastrado");
        }

        User user = User.builder()
            .name(req.name())
            .userName(req.userName())
            .mail(req.mail())
            .password(passwordEncoder.encode(req.password()))
            .phone(emptyToNull(req.phone()))
            .bio(emptyToNull(req.bio()))
            .profileLink(emptyToNull(req.profileLink()))
            .deleted(false)
            .build();

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved.getId(), saved.getUserName());
        return new AuthResponse(token, saved.getId(), saved.getUserName(), saved.getName());
    }

    public UserResponse getById(Long id) {
        User user = userRepository.findByIdAndDeletedFalse(id)
            .orElseThrow(() -> ApiException.notFound("Usuário não encontrado"));
        return UserResponse.from(user);
    }

    public UserResponse getByUserName(String userName) {
        User user = userRepository.findByUserNameAndDeletedFalse(userName)
            .orElseThrow(() -> ApiException.notFound("Usuário não encontrado"));
        return UserResponse.from(user);
    }

    public List<UserResponse> listAll() {
        return userRepository.findAllByDeletedFalse().stream()
            .map(UserResponse::from)
            .toList();
    }

    @Transactional
    public UserResponse update(User current, UpdateUserRequest req) {
        if (req.userName() != null && !req.userName().equals(current.getUserName())) {
            if (userRepository.existsByUserName(req.userName())) {
                throw ApiException.conflict("Nome de usuário já em uso");
            }
            current.setUserName(req.userName());
        }
        if (req.mail() != null && !req.mail().equals(current.getMail())) {
            if (userRepository.existsByMail(req.mail())) {
                throw ApiException.conflict("E-mail já cadastrado");
            }
            current.setMail(req.mail());
        }
        if (req.phone() != null && !req.phone().equals(current.getPhone())) {
            if (!req.phone().isBlank() && userRepository.existsByPhone(req.phone())) {
                throw ApiException.conflict("Telefone já cadastrado");
            }
            current.setPhone(emptyToNull(req.phone()));
        }
        if (req.name() != null) current.setName(req.name());
        if (req.bio() != null) current.setBio(emptyToNull(req.bio()));
        if (req.profileLink() != null) current.setProfileLink(emptyToNull(req.profileLink()));
        if (req.password() != null && !req.password().isBlank()) {
            current.setPassword(passwordEncoder.encode(req.password()));
        }
        return UserResponse.from(userRepository.save(current));
    }

    @Transactional
    public void softDelete(User current) {
        current.setDeleted(true);
        userRepository.save(current);
    }

    private String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
