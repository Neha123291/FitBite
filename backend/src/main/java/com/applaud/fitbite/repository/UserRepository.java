package com.applaud.fitbite.repository;

import com.applaud.fitbite.model.User;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<User, Long> {
    Optional<User> findByEmail(String email);

    Optional<User> findByEnabled(boolean enabled);

    Optional<User> findByVerificationLink(String verificationCode);

    Optional<User> findUserByUsername(String username);
}
