package io.github.columnwise.ratelimiter.api.controller;

import io.github.columnwise.ratelimiter.api.dto.PingResponse;
import io.github.columnwise.ratelimiter.limiter.aop.RateLimited;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PingController {

	@GetMapping("/ping")
	@RateLimited
	public ResponseEntity<PingResponse> ping() {
		return ResponseEntity.ok(PingResponse.builder().message("pong").build());
	}
}
