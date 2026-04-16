package com.practice;

public class RateLimiterTest {

    public static void main(String[] args) throws Exception {
        testBasicAllowsUpToLimit();
        testBlocksOverLimit();
        testWindowSlides();
        testMultipleClientsIndependent();
        testConcurrentAccess();
        System.out.println("\nAll tests passed ✓");
    }

    static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError("FAILED: " + msg);
    }

    static void testBasicAllowsUpToLimit() {
        RateLimiter rl = new RateLimiter(3, 1000);
        assertTrue(rl.allowRequest("a"), "1st request should pass");
        assertTrue(rl.allowRequest("a"), "2nd request should pass");
        assertTrue(rl.allowRequest("a"), "3rd request should pass");
        System.out.println("✓ testBasicAllowsUpToLimit");
    }

    static void testBlocksOverLimit() {
        RateLimiter rl = new RateLimiter(2, 1000);
        rl.allowRequest("a");
        rl.allowRequest("a");
        assertTrue(!rl.allowRequest("a"), "3rd request should be blocked");
        System.out.println("✓ testBlocksOverLimit");
    }

    static void testWindowSlides() throws InterruptedException {
        RateLimiter rl = new RateLimiter(2, 300);
        assertTrue(rl.allowRequest("a"), "req 1");
        assertTrue(rl.allowRequest("a"), "req 2");
        assertTrue(!rl.allowRequest("a"), "req 3 blocked");
        Thread.sleep(400);
        assertTrue(rl.allowRequest("a"), "after window, allowed again");
        System.out.println("✓ testWindowSlides");
    }

    static void testMultipleClientsIndependent() {
        RateLimiter rl = new RateLimiter(1, 1000);
        assertTrue(rl.allowRequest("a"), "client a first");
        assertTrue(rl.allowRequest("b"), "client b first");
        assertTrue(!rl.allowRequest("a"), "client a blocked");
        assertTrue(!rl.allowRequest("b"), "client b blocked");
        System.out.println("✓ testMultipleClientsIndependent");
    }

    static void testConcurrentAccess() throws InterruptedException {
        final RateLimiter rl = new RateLimiter(100, 5000);
        final int threads = 20;
        final int perThread = 10;
        Thread[] ts = new Thread[threads];
        final int[] allowed = {0};

        for (int i = 0; i < threads; i++) {
            ts[i] = new Thread(() -> {
                for (int j = 0; j < perThread; j++) {
                    if (rl.allowRequest("shared")) {
                        synchronized (allowed) { allowed[0]++; }
                    }
                }
            });
        }
        for (Thread t : ts) t.start();
        for (Thread t : ts) t.join();

        assertTrue(allowed[0] == 100,
            "Expected exactly 100 allowed under concurrency, got " + allowed[0]);
        System.out.println("✓ testConcurrentAccess (exactly 100 allowed)");
    }
}
