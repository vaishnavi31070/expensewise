
package com.expensewise.expensewise.service;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_MINUTES = 15;
    private static final long BLOCK_MINUTES = 15;

    private final ConcurrentHashMap<String, AttemptInfo> attempts =
            new ConcurrentHashMap<>();

    public synchronized boolean isBlocked(String key) {
        AttemptInfo info = attempts.get(key);

        if (info == null) {
            return false;
        }

        Instant now = Instant.now();

        if (info.blockedUntil != null) {
            if (now.isBefore(info.blockedUntil)) {
                return true;
            }

            attempts.remove(key);
            return false;
        }

        if (now.isAfter(info.windowStart.plusSeconds(
                WINDOW_MINUTES * 60))) {
            attempts.remove(key);
        }

        return false;
    }

    public synchronized void loginFailed(String key) {
        Instant now = Instant.now();

        AttemptInfo info = attempts.get(key);

        if (info == null || now.isAfter(
                info.windowStart.plusSeconds(WINDOW_MINUTES * 60))) {

            info = new AttemptInfo(now);
            attempts.put(key, info);
        }

        info.failedAttempts++;

        if (info.failedAttempts >= MAX_ATTEMPTS) {
            info.blockedUntil = now.plusSeconds(BLOCK_MINUTES * 60);
        }
    }

    public synchronized void loginSucceeded(String key) {
        attempts.remove(key);
    }

    private static class AttemptInfo {
        private final Instant windowStart;
        private int failedAttempts;
        private Instant blockedUntil;

        private AttemptInfo(Instant windowStart) {
            this.windowStart = windowStart;
            this.failedAttempts = 0;
        }
    }
}
