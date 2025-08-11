package io.github.columnwise.ratelimiter.limiter.core;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;


import java.util.Optional;

@Component
public class RateLimitKeyResolver {
	public String resolve(String route) {
		String ip = Optional.ofNullable(RequestContextHolder.getRequestAttributes())
				.filter(attrs -> attrs instanceof ServletRequestAttributes)
				.map(attrs -> ((ServletRequestAttributes) attrs).getRequest())
				.map(this::getClientIp)
				.orElse("unknown");
        return "rl:" + route + ":ip:" + ip;
    }

    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank() && !"unknown".equalsIgnoreCase(xff)) {
            String first = xff.split(",")[0].trim();
            if (!first.isEmpty()) return normalizeIp(first);
        }
        String ip = request.getRemoteAddr();
        return normalizeIp(ip);
    }

    private String normalizeIp(String ip) {
        if (ip == null) return "unknown";
        if (ip.startsWith("[") && ip.endsWith("]")) { // IPv6 bracketed format
            ip = ip.substring(1, ip.length() - 1);
        }
        return ip;
    }
}
