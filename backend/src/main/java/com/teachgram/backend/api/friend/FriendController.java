package com.teachgram.backend.api.friend;

import com.teachgram.backend.api.user.dto.UserResponse;
import com.teachgram.backend.common.ApiException;
import com.teachgram.backend.domain.user.User;
import com.teachgram.backend.domain.user.UserRepository;
import com.teachgram.backend.security.AuthUtils;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/users/me/friends")
@RequiredArgsConstructor
public class FriendController {

    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<UserResponse>> listMyFriends() {
        User me = userRepository.findByIdAndDeletedFalse(AuthUtils.currentUser().getId())
            .orElseThrow(() -> ApiException.notFound("Usuário não encontrado"));
        return ResponseEntity.ok(me.getFriends().stream()
            .filter(u -> !Boolean.TRUE.equals(u.getDeleted()))
            .map(UserResponse::from)
            .toList());
    }

    @PostMapping("/{friendId}")
    @Transactional
    public ResponseEntity<Void> addFriend(@PathVariable Long friendId) {
        User me = userRepository.findByIdAndDeletedFalse(AuthUtils.currentUser().getId())
            .orElseThrow(() -> ApiException.notFound("Usuário não encontrado"));
        if (me.getId().equals(friendId)) {
            throw ApiException.badRequest("Não é possível adicionar a si mesmo");
        }
        User friend = userRepository.findByIdAndDeletedFalse(friendId)
            .orElseThrow(() -> ApiException.notFound("Amigo não encontrado"));

        me.getFriends().add(friend);
        friend.getFriends().add(me);
        userRepository.save(me);
        userRepository.save(friend);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{friendId}")
    @Transactional
    public ResponseEntity<Void> removeFriend(@PathVariable Long friendId) {
        User me = userRepository.findByIdAndDeletedFalse(AuthUtils.currentUser().getId())
            .orElseThrow(() -> ApiException.notFound("Usuário não encontrado"));
        User friend = userRepository.findByIdAndDeletedFalse(friendId)
            .orElseThrow(() -> ApiException.notFound("Amigo não encontrado"));

        me.getFriends().remove(friend);
        friend.getFriends().remove(me);
        userRepository.save(me);
        userRepository.save(friend);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/batch")
    @Transactional
    public ResponseEntity<Void> addManyFriends(@RequestBody @NotEmpty List<Long> friendIds) {
        User me = userRepository.findByIdAndDeletedFalse(AuthUtils.currentUser().getId())
            .orElseThrow(() -> ApiException.notFound("Usuário não encontrado"));
        Set<User> toAdd = new HashSet<>(userRepository.findAllById(friendIds));
        toAdd.removeIf(u -> Boolean.TRUE.equals(u.getDeleted()) || u.getId().equals(me.getId()));
        if (toAdd.isEmpty()) {
            throw ApiException.badRequest("Nenhum usuário válido para adicionar");
        }
        me.getFriends().addAll(toAdd);
        for (User u : toAdd) {
            u.getFriends().add(me);
            userRepository.save(u);
        }
        userRepository.save(me);
        return ResponseEntity.noContent().build();
    }
}
