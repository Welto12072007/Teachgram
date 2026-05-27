package com.teachgram.backend.domain.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUserNameAndDeletedFalse(String userName);
    Optional<User> findByIdAndDeletedFalse(Long id);
    boolean existsByUserName(String userName);
    boolean existsByMail(String mail);
    boolean existsByPhone(String phone);
    List<User> findAllByDeletedFalse();
}
