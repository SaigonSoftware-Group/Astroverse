package com.content.content_service.services;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisService {
    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final Duration REDIS_SPAM_GAP = Duration.ofSeconds(60);

    public boolean recordAccountReadChapter(String accountId, String novelId, String chapterId) {
        String key = "novel:read:" + accountId + ":" + novelId + ":" + chapterId;

        // Check if the account has already read the novel

        if (redisTemplate.hasKey(key)) {
            return false; // Already read
        }

        // Record the read event with a TTL of REDIS_SPAM_GAP seconds
        redisTemplate.opsForValue().set(key, "1", REDIS_SPAM_GAP);
        return true;
    }

}
