package com.elshan.usermanagement.repository;

import com.elshan.usermanagement.entity.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> getByUsername(String username);

    @Modifying
    @Transactional
    @Query("update User u set u.loginAttempts = u.loginAttempts+1 where u.username =:username")
    void increaseLoginAttempt(String username);

    @Modifying
    @Transactional
    @Query("update User u set u.loginAttempts = 0 where u.username =:username")
    void resetLoginAttempt(String username);

    @Modifying
    @Transactional
    @Query("update User u set u.locked =true where u.username =:username")
    void lockUser(String username);

    @Modifying
    @Transactional
    @Query("update User u set u.locked =false where u.username = :username")
    void unLockUser(String username);


    @Query("select loginAttempts from User where username=:username")
    int findLogin_attemptsByUsername(String username);
}