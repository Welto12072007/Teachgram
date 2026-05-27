package com.teachgram.backend.api.user;

import com.teachgram.backend.api.auth.dto.AuthResponse;
import com.teachgram.backend.api.user.dto.SignupRequest;
import com.teachgram.backend.api.user.dto.UpdateUserRequest;
import com.teachgram.backend.api.user.dto.UserResponse;
import com.teachgram.backend.security.AuthUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest req) {
        return ResponseEntity.status(201).body(userService.signup(req));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me() {
        return ResponseEntity.ok(UserResponse.from(AuthUtils.currentUser()));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMe(@Valid @RequestBody UpdateUserRequest req) {
        return ResponseEntity.ok(userService.update(AuthUtils.currentUser(), req));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMe() {
        userService.softDelete(AuthUtils.currentUser());
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> listAll() {
        return ResponseEntity.ok(userService.listAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @GetMapping("/by-username/{userName}")
    public ResponseEntity<UserResponse> getByUserName(@PathVariable String userName) {
        return ResponseEntity.ok(userService.getByUserName(userName));
    }
}
