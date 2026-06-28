package com.society.societybackend.auth.repository;

import com.society.societybackend.auth.entity.BlacklistedToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public interface TokenBlacklistRepository
        extends JpaRepository<BlacklistedToken, Long> {

    boolean existsByToken(String token);

    // Housekeeping — purge expired tokens from the table
    @Modifying
    @Transactional
    @Query("DELETE FROM BlacklistedToken t WHERE t.expiresAt < :now")
    void deleteAllExpiredBefore(LocalDateTime now);
}
