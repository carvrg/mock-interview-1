# Problem 1: Rate Limiter (Java)

Open `src/main/java/com/practice/RateLimiter.java` and implement the `allowRequest(String clientId)` method according to the contract described in the file.

## Requirements

- Sliding window: a client can make at most `maxRequests` within any rolling window of `windowMillis`.
- Must be thread-safe.
- Must not leak memory (don't let old timestamps accumulate forever).

## How to run

```bash
./run.sh
```

or manually:

```bash
mkdir -p out
javac -d out src/main/java/com/practice/*.java src/test/java/com/practice/*.java
java -cp out com.practice.RateLimiterTest
```

Requires Java 11+. All five tests must pass.
