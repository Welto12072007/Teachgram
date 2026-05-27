package com.teachgram.backend.domain.post;

import com.teachgram.backend.domain.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findAllByUserAndDeletedFalseOrderByCreatedAtDesc(User user);
    List<Post> findAllByUserInAndDeletedFalseOrderByCreatedAtDesc(List<User> users);
    Optional<Post> findByIdAndDeletedFalse(Long id);
}
