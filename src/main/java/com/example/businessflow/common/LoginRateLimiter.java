package com.example.businessflow.common;



import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration LOCK = Duration.ofMinutes(15);

    private record Entry(int count, Instant firstFail) {
    }

    private final Map<String, Entry> attempts = new ConcurrentHashMap<>();

    public void checkAllowed(String key) {
        Entry e = attempts.get(key);
        if (e == null) {
            return;
        }
        if (Instant.now().isAfter(e.firstFail().plus(LOCK))) {
            attempts.remove(key);
            return;
        }
        if (e.count() >= MAX_ATTEMPTS) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "Too many failed attempts. Try again after 15 minutes");
        }
    }

    public void recordFailure(String key) {
        attempts.merge(key, new Entry(1, Instant.now()),
                (old, fresh) -> new Entry(old.count() + 1, old.firstFail()));
    }

    public void reset(String key) {
        attempts.remove(key);
    }
}
