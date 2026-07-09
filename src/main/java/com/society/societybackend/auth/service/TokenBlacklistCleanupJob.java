package com.society.societybackend.auth.service;

import com.society.societybackend.auth.repository.TokenBlacklistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class TokenBlacklistCleanupJob {

    private final TokenBlacklistRepository tokenBlacklistRepository;

    @Scheduled(fixedRate = 60 * 60 * 1000)
    public void purgeExpiredTokens() {
        tokenBlacklistRepository.deleteAllExpiredBefore(LocalDateTime.now());
    }
}
