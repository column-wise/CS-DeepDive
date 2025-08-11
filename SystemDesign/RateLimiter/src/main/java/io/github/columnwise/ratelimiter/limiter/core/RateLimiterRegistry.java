package io.github.columnwise.ratelimiter.limiter.core;

import io.github.columnwise.ratelimiter.limiter.algorithm.MovingWindowLoggingLimiter;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RateLimiterRegistry {
	private final Map<RateLimitAlgorithmType, RateLimiter> strategies;

	public RateLimiterRegistry(
			MovingWindowLoggingLimiter movingLog
	) {
		this.strategies = Map.of(
				RateLimitAlgorithmType.SLIDING_WINDOW_LOG, movingLog
		);
	}

	public RateLimiter get(RateLimitAlgorithmType algo) {
		return strategies.get(algo);
	}
}