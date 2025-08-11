package io.github.columnwise.ratelimiter.limiter.aop;

import io.github.columnwise.ratelimiter.limiter.core.RateLimitAlgorithmType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimited {
	RateLimitAlgorithmType algorithm() default RateLimitAlgorithmType.SLIDING_WINDOW_LOG;
	int limit() default 5;
	long windowMs() default 60000;
	int burst() default 5;
	long refillTokens() default 5;
	long refillIntervalMs() default 60000;
	String route() default "";
}
