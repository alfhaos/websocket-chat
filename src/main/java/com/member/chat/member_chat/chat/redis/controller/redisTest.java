package com.member.chat.member_chat.chat.redis.controller;

import com.member.chat.member_chat.common.util.RedisUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class redisTest {
    private final RedisTemplate<String, String> redisTemplate;
    private final RedisUtil redisUtil;

    @GetMapping("/test-redis")
    public String testRedisConnection(HttpServletRequest request) {
        try {
            // Redis에 키-값 저장
            redisUtil.saveToRedis(redisUtil.getKey(request), "helloWorld");

            // Redis에서 값 조회
            String userName = redisUtil.getFromRedis(redisUtil.getKey(request));

            return "Redis 연결 성공! 저장된 값: " + userName;
        } catch (Exception e) {
            return "Redis 연결 실패: " + e.getMessage();
        }
    }
}
