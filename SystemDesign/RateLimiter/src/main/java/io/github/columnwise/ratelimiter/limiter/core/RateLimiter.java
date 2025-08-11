package io.github.columnwise.ratelimiter.limiter.core;

public interface RateLimiter {
	boolean allow(String key, RateLimitPolicy policy);
}
