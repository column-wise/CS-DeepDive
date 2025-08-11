package io.github.columnwise.ratelimiter.limiter.core;

public enum RateLimitAlgorithmType {
	TOKEN_BUCKET,
	LEAKY_BUCKET,
	FIXED_WINDOW_COUNTER,
	SLIDING_WINDOW_LOG,
	SLIDING_WINDOW_COUNTER
}
