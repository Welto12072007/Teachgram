package com.teachgram.backend.api.post;

import com.teachgram.backend.api.post.dto.CreatePostRequest;
import com.teachgram.backend.api.post.dto.PostResponse;
import com.teachgram.backend.api.post.dto.UpdatePostRequest;
import com.teachgram.backend.common.ApiException;
import com.teachgram.backend.domain.post.Post;
import com.teachgram.backend.domain.post.PostRepository;
import com.teachgram.backend.domain.user.User;
import com.teachgram.backend.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Transactional
    public PostResponse create(User author, CreatePostRequest req) {
        Post post = Post.builder()
            .title(req.title())
            .description(req.description())
            .photoLink(req.photoLink())
            .videoLink(req.videoLink())
            .isPrivate(req.isPrivate())
            .user(author)
            .likes(0L)
            .deleted(false)
            .build();
        return PostResponse.from(postRepository.save(post));
    }

    @Transactional
    public PostResponse update(User current, Long postId, UpdatePostRequest req) {
        Post post = ownPostOrFail(current, postId);
        if (req.title() != null) post.setTitle(req.title());
        if (req.description() != null) post.setDescription(req.description());
        if (req.photoLink() != null) post.setPhotoLink(req.photoLink());
        if (req.videoLink() != null) post.setVideoLink(req.videoLink());
        if (req.isPrivate() != null) post.setIsPrivate(req.isPrivate());
        return PostResponse.from(postRepository.save(post));
    }

    @Transactional
    public PostResponse setPrivacy(User current, Long postId, Boolean isPrivate) {
        Post post = ownPostOrFail(current, postId);
        post.setIsPrivate(isPrivate);
        return PostResponse.from(postRepository.save(post));
    }

    @Transactional
    public void softDelete(User current, Long postId) {
        Post post = ownPostOrFail(current, postId);
        post.setDeleted(true);
        postRepository.save(post);
    }

    @Transactional
    public PostResponse like(Long postId) {
        Post post = postRepository.findByIdAndDeletedFalse(postId)
            .orElseThrow(() -> ApiException.notFound("Publicação não encontrada"));
        post.setLikes(post.getLikes() + 1);
        return PostResponse.from(postRepository.save(post));
    }

    public List<PostResponse> listByUser(User viewer, Long userId) {
        User owner = userRepository.findByIdAndDeletedFalse(userId)
            .orElseThrow(() -> ApiException.notFound("Usuário não encontrado"));
        boolean isOwner = viewer.getId().equals(owner.getId());
        return postRepository.findAllByUserAndDeletedFalseOrderByCreatedAtDesc(owner).stream()
            .filter(p -> isOwner || !Boolean.TRUE.equals(p.getIsPrivate()))
            .map(PostResponse::from)
            .toList();
    }

    public List<PostResponse> feed(User viewer) {
        List<User> sources = new ArrayList<>(viewer.getFriends());
        sources.add(viewer);
        return postRepository.findAllByUserInAndDeletedFalseOrderByCreatedAtDesc(sources).stream()
            .filter(p -> !Boolean.TRUE.equals(p.getIsPrivate()) || p.getUser().getId().equals(viewer.getId()))
            .map(PostResponse::from)
            .toList();
    }

    private Post ownPostOrFail(User current, Long postId) {
        Post post = postRepository.findByIdAndDeletedFalse(postId)
            .orElseThrow(() -> ApiException.notFound("Publicação não encontrada"));
        if (!post.getUser().getId().equals(current.getId())) {
            throw new ApiException(403, "Você não pode modificar essa publicação");
        }
        return post;
    }
}
