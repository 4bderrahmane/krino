package com.krino.backend.security;

import java.time.Duration;

public interface RateLimiter {

    RateLimitResult tryConsume(String key);

    record RateLimitResult(boolean allowed, long limit, long remaining, Duration retryAfter) {}
}
