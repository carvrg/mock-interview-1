package com.practice;

import java.time.Instant;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

/**
 * A sliding-window rate limiter.
 *
 * Requirements:
 *  - allowRequest(clientId) returns true if the client is allowed to make
 *    a request RIGHT NOW, and false otherwise.
 *  - Each client is allowed at most `maxRequests` requests within any
 *    rolling window of `windowMillis` milliseconds.
 *  - The limiter MUST be safe to call from multiple threads concurrently.
 *  - Old timestamps outside the window should not grow unbounded in memory.
 *
 * Do NOT change the constructor signature or the method signature below.
 * You may add private helpers if you need them.
 */
public class RateLimiter {

    private final int maxRequests;
    private final long windowMillis;
    private final Map<String, Deque<Long>> requestsByClient;

    public RateLimiter(int maxRequests, long windowMillis) {
        if (maxRequests <= 0) {
            throw new IllegalArgumentException("maxRequests must be positive");
        }
        if (windowMillis <= 0) {
            throw new IllegalArgumentException("windowMillis must be positive");
        }
        this.maxRequests = maxRequests;
        this.windowMillis = windowMillis;
        this.requestsByClient = new HashMap<>();
    }

    public synchronized boolean allowRequest(String clientId) {
        long now = Instant.now().toEpochMilli();
        long cutoff = now - windowMillis;
        Deque<Long> ts = requestsByClient.computeIfAbsent(clientId, k -> new LinkedList<>());

        // Evict timestamps outside the window (prevents memory leak)
        while (!ts.isEmpty() && ts.peekFirst() <= cutoff) {
            ts.pollFirst();
        }

        if (ts.size() >= maxRequests) return false;
        ts.offerLast(now);
        return true;
    }

    // Helper for tests - returns how many requests this client has made
    // within the current window. Already implemented; do not modify.
    public int currentCount(String clientId) {
        synchronized (this) {
            Deque<Long> timestamps = requestsByClient.get(clientId);
            if (timestamps == null) return 0;
            long cutoff = Instant.now().toEpochMilli() - windowMillis;
            int count = 0;
            for (Long t : timestamps) {
                if (t > cutoff) count++;
            }
            return count;
        }
    }
}
