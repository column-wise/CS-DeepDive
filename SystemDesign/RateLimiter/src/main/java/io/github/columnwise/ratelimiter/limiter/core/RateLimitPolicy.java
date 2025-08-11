package io.github.columnwise.ratelimiter.limiter.core;

import lombok.Builder;

@Builder
public record RateLimitPolicy(
		int limit,
		long windowMs,
		int burst,
		long refillTokens,
		long refillIntervalMs
) {
}
