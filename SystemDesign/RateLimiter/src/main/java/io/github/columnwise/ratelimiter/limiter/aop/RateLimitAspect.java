package io.github.columnwise.ratelimiter.limiter.aop;

import io.github.columnwise.ratelimiter.limiter.core.RateLimitKeyResolver;
import io.github.columnwise.ratelimiter.limiter.core.RateLimitPolicy;
import io.github.columnwise.ratelimiter.limiter.core.RateLimiterRegistry;
import io.github.columnwise.ratelimiter.limiter.exception.TooManyRequestException;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {
	private final RateLimiterRegistry rateLimiterRegistry;
	private final RateLimitKeyResolver rateLimitKeyResolver;

	@Around("@annotation(rateLimited)")
	public Object around(ProceedingJoinPoint joinPoint, RateLimited rateLimited) throws Throwable {
		var policy = new RateLimitPolicy(
				rateLimited.limit(),
				rateLimited.windowMs(),
				rateLimited.burst(),
				rateLimited.refillTokens(),
				rateLimited.refillIntervalMs());

		String route = rateLimited.route().isEmpty() ? joinPoint.getSignature().getName() : rateLimited.route();
		String key = rateLimitKeyResolver.resolve(route);

		boolean ok = rateLimiterRegistry.get(rateLimited.algorithm()).allow(key, policy);
		if(!ok) throw new TooManyRequestException("Rate limit exceeded");
		return joinPoint.proceed();
	}
}
