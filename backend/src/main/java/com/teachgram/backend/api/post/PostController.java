package com.teachgram.backend.api.post;

import com.teachgram.backend.api.post.dto.CreatePostRequest;
import com.teachgram.backend.api.post.dto.PostResponse;
import com.teachgram.backend.api.post.dto.PrivacyRequest;
import com.teachgram.backend.api.post.dto.UpdatePostRequest;
import com.teachgram.backend.security.AuthUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<PostResponse> create(@Valid @RequestBody CreatePostRequest req) {
        return ResponseEntity.status(201).body(postService.create(AuthUtils.currentUser(), req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> update(@PathVariable Long id,
                                                @Valid @RequestBody UpdatePostRequest req) {
        return ResponseEntity.ok(postService.update(AuthUtils.currentUser(), id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        postService.softDelete(AuthUtils.currentUser(), id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/privacy")
    public ResponseEntity<PostResponse> privacy(@PathVariable Long id,
                                                 @Valid @RequestBody PrivacyRequest req) {
        return ResponseEntity.ok(postService.setPrivacy(AuthUtils.currentUser(), id, req.isPrivate()));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<PostResponse> like(@PathVariable Long id) {
        return ResponseEntity.ok(postService.like(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PostResponse>> listByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(postService.listByUser(AuthUtils.currentUser(), userId));
    }

    @GetMapping("/feed")
    public ResponseEntity<List<PostResponse>> feed() {
        return ResponseEntity.ok(postService.feed(AuthUtils.currentUser()));
    }
}
