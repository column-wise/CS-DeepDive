package io.github.columnwise.ratelimiter.limiter.algorithm;

import io.github.columnwise.ratelimiter.limiter.core.RateLimitPolicy;
import io.github.columnwise.ratelimiter.limiter.core.RateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MovingWindowLoggingLimiter implements RateLimiter {

	private final StringRedisTemplate redis; // ← 키/멤버는 문자열로 다루기 편함

	@Override
	public boolean allow(String key, RateLimitPolicy policy) {
		long now = System.currentTimeMillis();
		long windowMs = policy.windowMs();
		int  limit    = policy.limit();

		ZSetOperations<String, String> zset = redis.opsForZSet();

		// 1) 윈도 밖의 이벤트 제거: (now - window, now]만 유지
		zset.removeRangeByScore(key, 0, now - windowMs);

		// 2) 현재 카운트 확인
		Long count = zset.zCard(key);
		if (count != null && count < limit) {
			// 3) IP+route로 생성한 key 내에 하나의 고유한 요청을 나타낼 request (now:uuid)
			String request = now + ":" + java.util.UUID.randomUUID();
			zset.add(key, request, now); // score=현재시간(ms)

			// 4) TTL로 메모리 관리 (윈도 길이만큼)
			redis.expire(key, java.time.Duration.ofMillis(windowMs));
			return true;
		}
		return false; // 초과
	}
}