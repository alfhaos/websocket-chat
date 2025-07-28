package com.member.chat.member_chat.common.util;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final RedisTemplate<String, String> redisTemplate;
    private static final String DELIMITER = "|";

    // 값 저장
    public void saveToRedis(String key, String value) {
        try {
            System.out.println("키: " + key);
            System.out.println("값: " + value);
            redisTemplate.opsForValue().set(key, value, Duration.ofMinutes(30));
        } catch (Exception e) {
            System.err.println("Redis 저장 실패: " + e.getMessage());
        }
    }

    // 값 조회
    public String getFromRedis(String key) {
        return redisTemplate.opsForValue().get(key);
    }
    public String getKey(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip + DELIMITER + request.getHeader("User-Agent");
    }

}
