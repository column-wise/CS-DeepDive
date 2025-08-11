package io.github.columnwise.ratelimiter.api.dto;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class PingResponse {
	private String message;
}
